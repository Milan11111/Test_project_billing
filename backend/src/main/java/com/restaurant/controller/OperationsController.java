package com.restaurant.controller;

import com.restaurant.audit.Audited;
import com.restaurant.service.BranchContext;
import com.restaurant.service.JdbcIdGenerator;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Branch-scoped operational endpoints for POS, kitchen, menu, customer and stock workflows.
 */
@RestController
@RequestMapping("/api")
public class OperationsController {
    private final JdbcTemplate db;
    private final BranchContext ctx;
    private final JdbcIdGenerator ids;

    public OperationsController(JdbcTemplate db, BranchContext ctx, JdbcIdGenerator ids) {
        this.db = db;
        this.ctx = ctx;
        this.ids = ids;
    }

    public record CategoryRequest(@NotBlank String name, Integer sortOrder) {
    }

    public record ItemRequest(@NotNull Long categoryId, @NotBlank String name, String description, String imageUrl,
                              @NotNull @DecimalMin("0.00") BigDecimal price, @DecimalMin("0.00") BigDecimal taxRate,
                              Boolean available) {
    }

    public record TableRequest(@NotBlank String tableCode, @Min(1) int capacity, String status) {
    }

    public record ReservationRequest(@NotNull Long tableId, Long customerId, String customerName, String customerPhone,
                                     @NotNull LocalDateTime reservedFor, @Min(1) int partySize, String notes) {
    }

    public record ReservationStatusRequest(@NotBlank String status) {
    }

    public record CustomerRequest(@NotBlank String name, String phone, String email, String notes) {
    }

    public record OrderLine(@NotNull Long menuItemId, @NotNull @DecimalMin("0.001") BigDecimal quantity, String notes) {
    }

    public record OrderRequest(Long customerId, Long tableId, String orderType, String notes,
                               @NotEmpty List<@Valid OrderLine> items) {
    }

    public record StatusRequest(@NotBlank String status, String note) {
    }

    public record PaymentLine(@NotBlank String method, @NotNull @DecimalMin("0.01") BigDecimal amount,
                              String reference) {
    }

    public record PaymentRequest(@NotNull Long orderId, @NotEmpty List<@Valid PaymentLine> payments) {
    }

    public record IngredientRequest(@NotBlank String name, @NotBlank String unit,
                                    @NotNull @DecimalMin("0.000") BigDecimal quantity,
                                    @NotNull @DecimalMin("0.000") BigDecimal reorderLevel) {
    }

    public record StockAdjustment(@NotNull @DecimalMin("0.001") BigDecimal quantity, String movementType) {
    }

    private long branch() {
        return ctx.branchId();
    }

    /**
     * Returns menu categories for the selected branch.
     */
    @GetMapping("/menu/categories")
    @Cacheable(cacheNames = "menuCategories", key = "@branchContext.branchId()")
    public List<Map<String, Object>> categories() {
        return db.queryForList("SELECT * FROM menu_categories WHERE branch_id=? ORDER BY sort_order,name", branch());
    }

    /**
     * Creates a menu category.
     */
    @Audited
    @PostMapping("/admin/menu/categories")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @CacheEvict(cacheNames = "menuCategories", allEntries = true)
    public Map<String, Object> category(@Valid @RequestBody CategoryRequest x) {
        long id = ids.insert("INSERT INTO menu_categories(branch_id,name,sort_order) VALUES(?,?,?)", branch(), x.name(), x.sortOrder() == null ? 0 : x.sortOrder());
        return Map.of("id", id, "name", x.name());
    }

    /**
     * Lists active menu items.
     */
    @GetMapping("/menu/items")
    @Cacheable(cacheNames = "menuItems", key = "@branchContext.branchId()")
    public List<Map<String, Object>> items() {
        return db.queryForList("SELECT i.*,c.name category_name FROM menu_items i JOIN menu_categories c ON c.id=i.category_id AND c.branch_id=i.branch_id WHERE i.branch_id=? ORDER BY c.sort_order,i.name", branch());
    }

    /**
     * Creates a menu item with server-side branch/category validation.
     */
    @Audited
    @PostMapping("/admin/menu/items")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @CacheEvict(cacheNames = "menuItems", allEntries = true)
    public Map<String, Object> item(@Valid @RequestBody ItemRequest x) {
        Integer n = db.queryForObject("SELECT COUNT(*) FROM menu_categories WHERE id=? AND branch_id=?", Integer.class, x.categoryId(), branch());
        if (n == 0) throw new IllegalArgumentException("Category does not belong to selected branch");
        long id = ids.insert("INSERT INTO menu_items(branch_id,category_id,name,description,image_url,price,tax_rate,available) VALUES(?,?,?,?,?,?,?,?)", branch(), x.categoryId(), x.name(), x.description(), x.imageUrl(), x.price(), x.taxRate() == null ? BigDecimal.ZERO : x.taxRate(), x.available() == null || x.available());
        return Map.of("id", id, "name", x.name());
    }

    /**
     * Updates menu details and price for an item owned by the selected branch.
     */
    @Audited
    @PutMapping("/admin/menu/items/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @CacheEvict(cacheNames = "menuItems", allEntries = true)
    public Map<String, Object> updateItem(@PathVariable long id, @Valid @RequestBody ItemRequest x) {
        Integer n = db.queryForObject("SELECT COUNT(*) FROM menu_categories WHERE id=? AND branch_id=?", Integer.class, x.categoryId(), branch());
        if (n == 0) throw new IllegalArgumentException("Category does not belong to selected branch");
        int updated = db.update("UPDATE menu_items SET category_id=?,name=?,description=?,image_url=?,price=?,tax_rate=?,available=? WHERE id=? AND branch_id=?", x.categoryId(), x.name(), x.description(), x.imageUrl(), x.price(), x.taxRate() == null ? BigDecimal.ZERO : x.taxRate(), x.available() == null || x.available(), id, branch());
        if (updated == 0) throw new IllegalArgumentException("Menu item not found");
        return Map.of("updated", true, "id", id);
    }

    /**
     * Updates item availability.
     */
    @Audited
    @PatchMapping("/admin/menu/items/{id}/availability")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @CacheEvict(cacheNames = "menuItems", allEntries = true)
    public Map<String, Object> availability(@PathVariable long id, @RequestParam boolean available) {
        db.update("UPDATE menu_items SET available=? WHERE id=? AND branch_id=?", available, id, branch());
        return Map.of("updated", true);
    }

    /**
     * Lists dining tables.
     */
    @GetMapping("/tables")
    public List<Map<String, Object>> tables() {
        return db.queryForList("SELECT * FROM dining_tables WHERE branch_id=? ORDER BY table_code", branch());
    }

    /**
     * Creates a dining table.
     */
    @Audited
    @PostMapping("/admin/tables")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public Map<String, Object> table(@Valid @RequestBody TableRequest x) {
        long id = ids.insert("INSERT INTO dining_tables(branch_id,table_code,capacity,status) VALUES(?,?,?,?)", branch(), x.tableCode(), x.capacity(), x.status() == null ? "AVAILABLE" : x.status());
        return Map.of("id", id);
    }

    /**
     * Changes a table status within the current branch.
     */
    @Audited
    @PatchMapping("/tables/{id}/status")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_WAITER')")
    public Map<String, Object> tableStatus(@PathVariable long id, @RequestParam String status) {
        if ("AVAILABLE".equals(status)) {
            Integer active = db.queryForObject("SELECT COUNT(*) FROM orders WHERE dining_table_id=? AND branch_id=? AND status NOT IN ('CLOSED','CANCELLED')", Integer.class, id, branch());
            if (active > 0) throw new IllegalArgumentException("Table has an active order");
        }
        if (!List.of("AVAILABLE", "OCCUPIED", "RESERVED", "OUT_OF_SERVICE").contains(status))
            throw new IllegalArgumentException("Invalid table status");
        int n = db.update("UPDATE dining_tables SET status=? WHERE id=? AND branch_id=?", status, id, branch());
        if (n == 0) throw new IllegalArgumentException("Table not found");
        return Map.of("updated", true, "status", status);
    }

    /**
     * Lists upcoming and recent table reservations for the current branch.
     */
    @GetMapping("/reservations")
    public List<Map<String, Object>> reservations() {
        return db.queryForList("SELECT r.*,t.table_code FROM table_reservations r JOIN dining_tables t ON t.id=r.dining_table_id AND t.branch_id=r.branch_id WHERE r.branch_id=? ORDER BY r.reserved_for DESC LIMIT 300", branch());
    }

    /**
     * Books a table after checking for a nearby conflicting reservation.
     */
    @Audited
    @PostMapping("/reservations")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_WAITER')")
    @Transactional
    public Map<String, Object> reserve(@Valid @RequestBody ReservationRequest x) {
        Integer table = db.queryForObject("SELECT COUNT(*) FROM dining_tables WHERE id=? AND branch_id=? AND status IN ('AVAILABLE','RESERVED')", Integer.class, x.tableId(), branch());
        if (table == 0) throw new IllegalArgumentException("Table is not available for reservation");
        Integer conflict = db.queryForObject("SELECT COUNT(*) FROM table_reservations WHERE branch_id=? AND dining_table_id=? AND status IN ('BOOKED','SEATED') AND reserved_for BETWEEN DATE_SUB(?,INTERVAL 2 HOUR) AND DATE_ADD(?,INTERVAL 2 HOUR)", Integer.class, branch(), x.tableId(), x.reservedFor(), x.reservedFor());
        if (conflict > 0) throw new IllegalArgumentException("Table already has a nearby reservation");
        long id = ids.insert("INSERT INTO table_reservations(branch_id,dining_table_id,customer_id,customer_name,customer_phone,reserved_for,party_size,notes) VALUES(?,?,?,?,?,?,?,?)", branch(), x.tableId(), x.customerId(), x.customerName(), x.customerPhone(), x.reservedFor(), x.partySize(), x.notes());
        db.update("UPDATE dining_tables SET status='RESERVED' WHERE id=? AND branch_id=? AND status='AVAILABLE'", x.tableId(), branch());
        return Map.of("id", id, "status", "BOOKED");
    }

    /**
     * Updates a reservation and synchronizes table occupancy where safe.
     */
    @Audited
    @PatchMapping("/reservations/{id}/status")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_WAITER')")
    @Transactional
    public Map<String, Object> reservationStatus(@PathVariable long id, @Valid @RequestBody ReservationStatusRequest x) {
        String status = x.status().toUpperCase(Locale.ROOT);
        if (!List.of("SEATED", "CANCELLED", "NO_SHOW").contains(status))
            throw new IllegalArgumentException("Invalid reservation status");
        var rows = db.queryForList("SELECT dining_table_id FROM table_reservations WHERE id=? AND branch_id=? AND status='BOOKED'", id, branch());
        if (rows.isEmpty()) throw new IllegalArgumentException("Booked reservation not found");
        Object tableId = rows.get(0).get("dining_table_id");
        db.update("UPDATE table_reservations SET status=? WHERE id=? AND branch_id=?", status, id, branch());
        if (status.equals("SEATED"))
            db.update("UPDATE dining_tables SET status='OCCUPIED' WHERE id=? AND branch_id=?", tableId, branch());
        else {
            Integer active = db.queryForObject("SELECT COUNT(*) FROM orders WHERE dining_table_id=? AND branch_id=? AND status NOT IN ('CLOSED','CANCELLED')", Integer.class, tableId, branch());
            Integer bookings = db.queryForObject("SELECT COUNT(*) FROM table_reservations WHERE dining_table_id=? AND branch_id=? AND status='BOOKED'", Integer.class, tableId, branch());
            if (active == 0 && bookings == 0)
                db.update("UPDATE dining_tables SET status='AVAILABLE' WHERE id=? AND branch_id=?", tableId, branch());
        }
        return Map.of("id", id, "status", status);
    }

    /**
     * Lists branch customers.
     */
    @GetMapping("/customers")
    public List<Map<String, Object>> customers() {
        return db.queryForList("SELECT * FROM customers WHERE branch_id=? ORDER BY created_at DESC LIMIT 500", branch());
    }

    /**
     * Returns recent orders for a customer in the current branch.
     */
    @GetMapping("/customers/{id}/history")
    public List<Map<String, Object>> customerHistory(@PathVariable long id) {
        return db.queryForList("SELECT id,order_number,status,grand_total,created_at FROM orders WHERE customer_id=? AND branch_id=? ORDER BY created_at DESC LIMIT 200", id, branch());
    }

    /**
     * Creates a customer profile.
     */
    @Audited
    @PostMapping("/customers")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_WAITER')")
    public Map<String, Object> customer(@Valid @RequestBody CustomerRequest x) {
        long id = ids.insert("INSERT INTO customers(branch_id,name,phone,email,notes) VALUES(?,?,?,?,?)", branch(), x.name(), x.phone(), x.email(), x.notes());
        return Map.of("id", id);
    }

    /**
     * Creates an order using authoritative menu prices and persists item snapshots.
     */
    @Audited
    @PostMapping("/orders")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_WAITER')")
    @Transactional
    public Map<String, Object> createOrder(@Valid @RequestBody OrderRequest x) {
        String orderType = x.orderType() == null ? "DINE_IN" : x.orderType().toUpperCase(Locale.ROOT);
        if (!List.of("DINE_IN", "TAKEAWAY", "DELIVERY").contains(orderType))
            throw new IllegalArgumentException("Invalid order type");
        if (x.tableId() != null) {
            var tableRows = db.queryForList("SELECT status FROM dining_tables WHERE id=? AND branch_id=?", x.tableId(), branch());
            if (tableRows.isEmpty()) throw new IllegalArgumentException("Table not found in branch");
            String tableStatus = (String) tableRows.get(0).get("status");
            if (!List.of("AVAILABLE", "RESERVED", "OCCUPIED").contains(tableStatus))
                throw new IllegalArgumentException("Table is not available");
            if ("OCCUPIED".equals(tableStatus)) {
                Integer active = db.queryForObject("SELECT COUNT(*) FROM orders WHERE dining_table_id=? AND branch_id=? AND status NOT IN ('CLOSED','CANCELLED')", Integer.class, x.tableId(), branch());
                if (active > 0) throw new IllegalArgumentException("Table already has an active order");
            }
        }
        BigDecimal subtotal = BigDecimal.ZERO;
        List<Map<String, Object>> lines = new ArrayList<>();
        for (OrderLine l : x.items()) {
            var rows = db.queryForList("SELECT id,name,price,tax_rate FROM menu_items WHERE id=? AND branch_id=? AND available=1", l.menuItemId(), branch());
            if (rows.isEmpty()) throw new IllegalArgumentException("Unavailable menu item: " + l.menuItemId());
            var m = rows.get(0);
            BigDecimal amount = ((BigDecimal) m.get("price")).multiply(l.quantity());
            subtotal = subtotal.add(amount);
            lines.add(Map.of("menuItemId", l.menuItemId(), "name", m.get("name"), "price", m.get("price"), "taxRate", m.get("tax_rate"), "quantity", l.quantity(), "amount", amount, "notes", l.notes() == null ? "" : l.notes()));
        }
        String orderNo = "O" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase(Locale.ROOT);
        long oid = ids.insert("INSERT INTO orders(branch_id,order_number,customer_id,dining_table_id,created_by,order_type,notes,status,subtotal,grand_total) VALUES(?,?,?,?,?,?,?,?,?,?)", branch(), orderNo, x.customerId(), x.tableId(), ctx.userId(), orderType, x.notes(), "ORDER_RECEIVED", subtotal, subtotal);
        for (Map<String, Object> l : lines)
            db.update("INSERT INTO order_items(order_id,branch_id,menu_item_id,item_name_snapshot,unit_price,quantity,tax_rate_snapshot,line_total,customization_notes) VALUES(?,?,?,?,?,?,?,?,?)", oid, branch(), l.get("menuItemId"), l.get("name"), l.get("price"), l.get("quantity"), l.get("taxRate"), l.get("amount"), l.get("notes"));
        db.update("INSERT INTO order_status_history(order_id,new_status,changed_by,note) VALUES(?,?,?,?)", oid, "ORDER_RECEIVED", ctx.userId(), "Order created");
        db.update("INSERT INTO notifications(branch_id,recipient_user_id,event_type,payload) SELECT ?,a.user_id,'ORDER_RECEIVED',JSON_OBJECT('orderId',?,'orderNumber',?) FROM user_branch_roles a JOIN roles r ON r.id=a.role_id WHERE a.branch_id=? AND r.code='ROLE_COOK'", branch(), oid, orderNo, branch());
        if (x.tableId() != null)
            db.update("UPDATE dining_tables SET status='OCCUPIED' WHERE id=? AND branch_id=?", x.tableId(), branch());
        return Map.of("id", oid, "orderNumber", orderNo, "status", "ORDER_RECEIVED", "subtotal", subtotal, "items", lines);
    }

    /**
     * Lists recent orders and line item details for the branch.
     */
    @GetMapping("/orders")
    public List<Map<String, Object>> orders(@RequestParam(defaultValue = "100") int limit) {
        return db.queryForList("SELECT o.*,c.name customer_name,t.table_code FROM orders o LEFT JOIN customers c ON c.id=o.customer_id AND c.branch_id=o.branch_id LEFT JOIN dining_tables t ON t.id=o.dining_table_id AND t.branch_id=o.branch_id WHERE o.branch_id=? ORDER BY o.created_at DESC LIMIT ?", branch(), Math.min(Math.max(limit, 1), 500));
    }

    /**
     * Returns an order with its immutable item snapshots.
     */
    @GetMapping("/orders/{id}")
    public Map<String, Object> order(@PathVariable long id) {
        var o = db.queryForList("SELECT * FROM orders WHERE id=? AND branch_id=?", id, branch());
        if (o.isEmpty()) throw new IllegalArgumentException("Order not found");
        return Map.of("order", o.get(0), "items", db.queryForList("SELECT * FROM order_items WHERE order_id=? AND branch_id=?", id, branch()), "history", db.queryForList("SELECT * FROM order_status_history WHERE order_id=? ORDER BY changed_at", id));
    }

    /**
     * Advances an order only through permitted workflow transitions.
     */
    @Audited
    @PatchMapping("/kitchen/orders/{id}/status")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_COOK','ROLE_WAITER')")
    @Transactional
    public Map<String, Object> status(@PathVariable long id, @Valid @RequestBody StatusRequest x) {
        var rows = db.queryForList("SELECT status,dining_table_id FROM orders WHERE id=? AND branch_id=?", id, branch());
        if (rows.isEmpty()) throw new IllegalArgumentException("Order not found");
        String old = (String) rows.get(0).get("status"), next = x.status().toUpperCase(Locale.ROOT);
        var authorities = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream().map(a -> a.getAuthority()).toList();
        if (List.of("IN_KITCHEN", "COOKING", "READY").contains(next) && !authorities.contains("ROLE_ADMIN") && !authorities.contains("ROLE_COOK"))
            throw new org.springframework.security.access.AccessDeniedException("Cook role required for kitchen transitions");
        if (List.of("DELIVERED", "BILLABLE").contains(next) && !authorities.contains("ROLE_ADMIN") && !authorities.contains("ROLE_WAITER"))
            throw new org.springframework.security.access.AccessDeniedException("Waiter role required for service transitions");
        if (next.equals("CANCELLED") && !authorities.contains("ROLE_ADMIN"))
            throw new org.springframework.security.access.AccessDeniedException("Admin role required to cancel orders");
        Map<String, List<String>> allowed = Map.of("ORDER_RECEIVED", List.of("IN_KITCHEN", "CANCELLED"), "IN_KITCHEN", List.of("COOKING", "CANCELLED"), "COOKING", List.of("READY"), "READY", List.of("DELIVERED"), "DELIVERED", List.of("BILLABLE"), "BILLABLE", List.of(), "PAID", List.of("CLOSED"));
        if (!allowed.getOrDefault(old, List.of()).contains(next))
            throw new IllegalArgumentException("Invalid transition: " + old + " -> " + next);
        db.update("UPDATE orders SET status=? WHERE id=? AND branch_id=?", next, id, branch());
        db.update("INSERT INTO order_status_history(order_id,old_status,new_status,changed_by,note) VALUES(?,?,?,?,?)", id, old, next, ctx.userId(), x.note());
        if (next.equals("READY")) {
            db.update("INSERT INTO notifications(branch_id,recipient_user_id,event_type,payload) SELECT ?,a.user_id,'ORDER_READY',JSON_OBJECT('orderId',?) FROM user_branch_roles a JOIN roles r ON r.id=a.role_id WHERE a.branch_id=? AND r.code='ROLE_WAITER'", branch(), id, branch());
        }
        if ((next.equals("CLOSED") || next.equals("CANCELLED")) && rows.get(0).get("dining_table_id") != null)
            db.update("UPDATE dining_tables SET status='AVAILABLE' WHERE id=? AND branch_id=?", rows.get(0).get("dining_table_id"), branch());
        return Map.of("id", id, "status", next);
    }

    /**
     * Records one or more tender lines and marks the order paid only when total tenders cover it.
     */
    @Audited
    @PostMapping("/billing/payments")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_WAITER')")
    @Transactional
    public Map<String, Object> payment(@Valid @RequestBody PaymentRequest x) {
        for (PaymentLine p : x.payments())
            if (!List.of("CASH", "CARD", "UPI", "WALLET", "OTHER").contains(p.method().toUpperCase(Locale.ROOT)))
                throw new IllegalArgumentException("Unsupported payment method");
        var rows = db.queryForList("SELECT grand_total,status FROM orders WHERE id=? AND branch_id=?", x.orderId(), branch());
        if (rows.isEmpty()) throw new IllegalArgumentException("Order not found");
        if (!"BILLABLE".equals(rows.get(0).get("status")))
            throw new IllegalArgumentException("Generate the invoice before recording payment");
        BigDecimal due = (BigDecimal) rows.get(0).get("grand_total"), paid = db.queryForObject("SELECT COALESCE(SUM(amount),0) FROM payments WHERE order_id=? AND branch_id=? AND status='SUCCESS'", BigDecimal.class, x.orderId(), branch());
        BigDecimal incoming = BigDecimal.ZERO;
        for (PaymentLine p : x.payments()) incoming = incoming.add(p.amount());
        if (paid.add(incoming).compareTo(due) > 0) throw new IllegalArgumentException("Payment exceeds amount due");
        for (PaymentLine p : x.payments())
            db.update("INSERT INTO payments(branch_id,order_id,payment_method,amount,reference_number,status,payment_date) VALUES(?,?,?,?,?,'SUCCESS',CURRENT_TIMESTAMP)", branch(), x.orderId(), p.method().toUpperCase(Locale.ROOT), p.amount(), p.reference());
        BigDecimal total = paid.add(incoming);
        if (total.compareTo(due) == 0) {
            db.update("UPDATE orders SET status='PAID' WHERE id=? AND branch_id=? AND status='BILLABLE'", x.orderId(), branch());
            db.update("INSERT INTO order_status_history(order_id,new_status,changed_by,note) VALUES(?,?,?,?)", x.orderId(), "PAID", ctx.userId(), "Payment completed");
        }
        return Map.of("orderId", x.orderId(), "amountDue", due.subtract(total), "paid", total, "paymentCount", x.payments().size());
    }

    /**
     * Lists successful and unsuccessful payment records for the current branch.
     */
    @GetMapping("/billing/payments")
    public List<Map<String, Object>> payments() {
        return db.queryForList("SELECT p.*,o.order_number FROM payments p JOIN orders o ON o.id=p.order_id AND o.branch_id=p.branch_id WHERE p.branch_id=? ORDER BY p.created_at DESC LIMIT 500", branch());
    }

    /**
     * Creates a stock ingredient record.
     */
    @Audited
    @PostMapping("/admin/inventory/ingredients")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public Map<String, Object> ingredient(@Valid @RequestBody IngredientRequest x) {
        long id = ids.insert("INSERT INTO ingredients(branch_id,name,unit,quantity_on_hand,reorder_level) VALUES(?,?,?,?,?)", branch(), x.name(), x.unit(), x.quantity(), x.reorderLevel());
        return Map.of("id", id);
    }

    /**
     * Lists ingredients and flags items below reorder level.
     */
    @GetMapping("/inventory/ingredients")
    public List<Map<String, Object>> ingredients() {
        return db.queryForList("SELECT *,quantity_on_hand<=reorder_level low_stock FROM ingredients WHERE branch_id=? ORDER BY name", branch());
    }

    /**
     * Records stock purchase or adjustment and updates on-hand quantity.
     */
    @Audited
    @PostMapping("/admin/inventory/ingredients/{id}/movements")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @Transactional
    public Map<String, Object> stock(@PathVariable long id, @Valid @RequestBody StockAdjustment x) {
        String type = x.movementType() == null ? "PURCHASE" : x.movementType().toUpperCase(Locale.ROOT);
        if (!List.of("PURCHASE", "ADJUSTMENT").contains(type))
            throw new IllegalArgumentException("Only PURCHASE or ADJUSTMENT is supported here");
        int n = db.update("UPDATE ingredients SET quantity_on_hand=quantity_on_hand+? WHERE id=? AND branch_id=?", x.quantity(), id, branch());
        if (n == 0) throw new IllegalArgumentException("Ingredient not found");
        db.update("INSERT INTO stock_movements(branch_id,ingredient_id,movement_type,quantity,created_by) VALUES(?,?,?,?,?)", branch(), id, type, x.quantity(), ctx.userId());
        return Map.of("updated", true);
    }

    /**
     * Returns operational counters and today's paid sales for the dashboard.
     */
    @GetMapping("/dashboard/summary")
    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_WAITER')")
    public Map<String, Object> dashboard() {
        var c = db.queryForMap("SELECT COUNT(*) totalOrders,SUM(status IN ('ORDER_RECEIVED','IN_KITCHEN')) pending,SUM(status='COOKING') cooking,SUM(status='READY') ready,SUM(status='DELIVERED') delivered,COALESCE(SUM(CASE WHEN status='PAID' THEN grand_total ELSE 0 END),0) paidOrderValue FROM orders WHERE branch_id=? AND DATE(created_at)=CURRENT_DATE()", branch());
        var sales = db.queryForObject("SELECT COALESCE(SUM(amount),0) FROM payments WHERE branch_id=? AND status='SUCCESS' AND DATE(payment_date)=CURRENT_DATE()", BigDecimal.class, branch());
        return Map.of("orders", c, "todayPayments", sales == null ? BigDecimal.ZERO : sales, "lowStockCount", db.queryForObject("SELECT COUNT(*) FROM ingredients WHERE branch_id=? AND quantity_on_hand<=reorder_level", Integer.class, branch()));
    }
}
