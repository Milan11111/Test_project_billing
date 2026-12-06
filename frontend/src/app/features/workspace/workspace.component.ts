import {Component, OnInit} from '@angular/core';
import {CommonModule} from '@angular/common';
import {ActivatedRoute} from '@angular/router';
import {HttpClient} from '@angular/common/http';
import {AuthService} from '../../core/auth.service';
import {FormsModule} from '@angular/forms';
import {MatCardModule} from '@angular/material/card';
import {MatTableModule} from '@angular/material/table';
import {MatButtonModule} from '@angular/material/button';
import {MatFormFieldModule} from '@angular/material/form-field';
import {MatInputModule} from '@angular/material/input';
import {MatSelectModule} from '@angular/material/select';
import {MatChipsModule} from '@angular/material/chips';

/** Reusable branch operations workspace for menu, orders, kitchen, tables, customers, stock and billing. */
@Component({
    standalone: true,
    selector: 'app-workspace',
    imports: [CommonModule, FormsModule, MatCardModule, MatTableModule, MatButtonModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatChipsModule],
    template: `
        <section class="page">
            <header>
                <div><h1>{{ title }}</h1>
                    <p>Branch operations · Live data from the restaurant API</p></div>
                <div class="header-actions">
                    <button mat-stroked-button *ngIf="section === 'menu' && canManageCategories"
                            (click)="showCategoryForm=!showCategoryForm; categoryError=''; categorySuccess=''">
                        {{ showCategoryForm ? 'Close category form' : '＋ Add category' }}
                    </button>
                    <button mat-flat-button color="primary" *ngIf="canCreate"
                            (click)="toggleForm()">{{ showForm ? 'Close' : '＋ Add new' }}
                    </button>
                </div>
            </header>
            <mat-card *ngIf="section === 'menu' && showCategoryForm" class="form-card">
                <h2>Create menu category</h2>
                <p>Categories are saved for the branch assigned to your signed-in account.</p>
                <div class="category-form">
                    <mat-form-field appearance="outline">
                        <mat-label>Category name</mat-label>
                        <input matInput [(ngModel)]="categoryName" name="categoryName"
                               placeholder="e.g. Starters" maxlength="100" required>
                    </mat-form-field>
                    <mat-form-field appearance="outline">
                        <mat-label>Display order (optional)</mat-label>
                        <input matInput [(ngModel)]="categorySortOrder" name="categorySortOrder" type="number">
                    </mat-form-field>
                    <button mat-flat-button color="primary" (click)="saveCategory()"
                            [disabled]="!categoryName.trim()">Save category</button>
                </div>
                <p class="error" *ngIf="categoryError">{{ categoryError }}</p>
                <p class="success" *ngIf="categorySuccess">{{ categorySuccess }}</p>
            </mat-card>
            <mat-card *ngIf="showForm && section === 'orders'" class="form-card order-form-card">
                <h2>Create order</h2>
                <div class="form-grid">
                    <mat-form-field appearance="outline">
                        <mat-label>Customer (optional)</mat-label>
                        <mat-select [(ngModel)]="orderDraft.customerId" name="orderCustomer">
                            <mat-option [value]="null">Walk-in customer</mat-option>
                            <mat-option *ngFor="let customer of orderCustomers" [value]="customer.id">
                                {{ customer.name }}<span *ngIf="customer.phone"> · {{ customer.phone }}</span>
                            </mat-option>
                        </mat-select>
                    </mat-form-field>
                    <mat-form-field appearance="outline">
                        <mat-label>Table (optional)</mat-label>
                        <mat-select [(ngModel)]="orderDraft.tableId" name="orderTable">
                            <mat-option [value]="null">Takeaway / no table</mat-option>
                            <mat-option *ngFor="let table of availableTables" [value]="table.id">
                                {{ table.table_code }} · {{ table.capacity }} seats
                            </mat-option>
                        </mat-select>
                    </mat-form-field>
                    <mat-form-field appearance="outline">
                        <mat-label>Order type</mat-label>
                        <mat-select [(ngModel)]="orderDraft.orderType" name="orderType">
                            <mat-option value="DINE_IN">Dine in</mat-option>
                            <mat-option value="TAKEAWAY">Takeaway</mat-option>
                        </mat-select>
                    </mat-form-field>
                </div>
                <h3>Items</h3>
                <p class="hint" *ngIf="!orderMenuItems.length">No menu items are available for this branch. Create an item in Menu, then click Refresh here.</p>
                <p class="error" *ngIf="orderOptionsError">{{ orderOptionsError }}</p>
                <div class="order-line" *ngFor="let line of orderLines; let i = index">
                    <mat-form-field appearance="outline" class="order-item-select">
                        <mat-label>Menu item</mat-label>
                        <mat-select [(ngModel)]="line.menuItemId" [name]="'orderItem' + i">
                            <mat-option *ngFor="let item of orderMenuItems" [value]="item.id">
                                {{ item.name }} · ₹{{ item.price }}
                            </mat-option>
                        </mat-select>
                    </mat-form-field>
                    <mat-form-field appearance="outline" class="quantity-field">
                        <mat-label>Qty</mat-label>
                        <input matInput type="number" min="1" step="1" [(ngModel)]="line.quantity" [name]="'orderQty' + i">
                    </mat-form-field>
                    <mat-form-field appearance="outline" class="notes-field">
                        <mat-label>Preparation note</mat-label>
                        <input matInput [(ngModel)]="line.nodtes" [name]="'orderNote' + i" placeholder="Less spicy, no onion">
                    </mat-form-field>
                    <button mat-button color="warn" type="button" (click)="removeOrderLine(i)" [disabled]="orderLines.length === 1">Remove</button>
                </div>
                <button mat-stroked-button type="button" (click)="addOrderLine()">＋ Add another item</button>
                <mat-form-field appearance="outline" class="order-notes-field">
                    <mat-label>Order notes</mat-label>
                    <textarea matInput [(ngModel)]="orderDraft.notes" name="orderNotes" rows="2"></textarea>
                </mat-form-field>
                <div><button mat-flat-button color="primary" (click)="saveOrder()">Save order</button></div>
                <p class="error">{{ error }}</p>
            </mat-card>
            <mat-card *ngIf="showForm && section !== 'orders'" class="form-card"><h2>{{ formTitle }}</h2>
                <div class="form-grid">
                    <mat-form-field appearance="outline" *ngFor="let field of fields">

                        <mat-label>{{ field.label }}</mat-label>

                        <!-- Category dropdown for Menu -->
                        <mat-select
                                *ngIf="section === 'menu' && field.key === 'categoryId'; else normalInput"
                                [(ngModel)]="draft.categoryId"
                                name="categoryId"
                                required>

                            <mat-option *ngFor="let category of categories"
                                        [value]="category.id">
                                {{ category.name }}
                            </mat-option>

                        </mat-select>

                        <!-- Normal input for all other fields -->
                        <ng-template #normalInput>
                            <input matInput
                                   [(ngModel)]="draft[field.key]"
                                   [type]="field.type || 'text'"
                                   [placeholder]="field.placeholder || ''">
                        </ng-template>

                    </mat-form-field>
                </div>

                <!-- Show a message if no categories exist -->
                <p *ngIf="section === 'menu' && categories.length === 0"
                   class="error">
                    No menu categories found for this branch. Please create a category first.
                </p>
                <button mat-flat-button color="primary" (click)="save()">Save</button>
                <span class="error">{{ error }}</span></mat-card>
            <mat-card *ngIf="summary">
                <div class="metrics">
                    <div *ngFor="let m of metrics"><small>{{ m.label }}</small><strong>{{ m.value }}</strong></div>
                </div>
            </mat-card>
            <mat-card class="table-card">
                <div class="table-tools"><input [(ngModel)]="filter" placeholder="Search this list…">
                    <button mat-button (click)="load()">Refresh</button>
                </div>
                <div class="table-scroll">
                    <table>
                        <thead>
                        <tr>
                            <th *ngFor="let col of columns">{{ col.label }}</th>
                            <th *ngIf="section==='kitchen'">Action</th>
                        </tr>
                        </thead>
                        <tbody>
                        <tr *ngFor="let row of filtered">
                            <td *ngFor="let col of columns">{{ format(row[col.key]) }}</td>
                            <td *ngIf="section==='kitchen' && canAdvance(row)">
                                <button mat-button color="primary" (click)="advance(row)">{{ nextAction(row.status) }}
                                </button>
                            </td>
                        </tr>
                        <tr *ngIf="!filtered.length">
                            <td [attr.colspan]="columns.length+1" class="empty">No records found. Add a record or
                                refresh the list.
                            </td>
                        </tr>
                        </tbody>
                    </table>
                </div>
            </mat-card>
            <p class="error">{{ error }}</p></section>`,
    styles: [`.page{padding:28px;max-width:1500px;margin:auto}header{display:flex;justify-content:space-between;align-items:center;margin-bottom:22px}.header-actions{display:flex;gap:10px;flex-wrap:wrap}h1{margin:0;font-size:28px}header p{color:#64748b;margin:6px 0}.table-card,.form-card{padding:18px;margin:16px 0}.form-grid{display:grid;grid-template-columns:repeat(auto-fit,minmax(200px,1fr));gap:12px}.form-grid mat-form-field{width:100%}.category-form{display:flex;align-items:center;gap:12px;flex-wrap:wrap}.category-form mat-form-field{flex:1;min-width:200px}.order-line{display:flex;align-items:center;gap:10px;flex-wrap:wrap;margin-bottom:10px}.order-item-select{flex:2;min-width:240px}.quantity-field{width:90px}.notes-field{flex:2;min-width:220px}.order-notes-field{width:100%;margin-top:14px}.table-tools{display:flex;justify-content:space-between;margin-bottom:12px}.table-tools input{border:1px solid #cbd5e1;border-radius:8px;padding:10px;min-width:220px}.table-scroll{overflow:auto}table{width:100%;border-collapse:collapse;white-space:nowrap}th,td{text-align:left;padding:13px;border-bottom:1px solid #edf0f5}th{color:#64748b;font-size:12px;text-transform:uppercase}.empty{padding:30px;text-align:center;color:#64748b}.metrics{display:grid;grid-template-columns:repeat(auto-fit,minmax(140px,1fr));gap:12px}.metrics div{padding:12px;background:#f7f8fb;border-radius:10px}.metrics small,.metrics strong{display:block}.metrics small{color:#64748b}.metrics strong{font-size:23px;margin-top:5px}.error{color:#b42318}.success{color:#067647}@media(max-width:600px){.page{padding:16px}header{align-items:flex-start;gap:12px}h1{font-size:22px}}`]
})
export class WorkspaceComponent implements OnInit {
    section = '';
    title = '';
    rows: any[] = [];
    columns: any[] = [];
    fields: any[] = [];
    draft: any = {};
    filter = '';
    error = '';
    showForm = false;
    summary: any = null;
    metrics: any[] = [];
    // Stores menu categories fetched from backend
    categories: any[] = [];
    showCategoryForm = false;
    categoryName = '';
    categorySortOrder = 0;
    categoryError = '';
    categorySuccess = '';
    orderCustomers: any[] = [];
    availableTables: any[] = [];
    orderMenuItems: any[] = [];
    orderOptionsError = '';
    orderDraft: any = {orderType: 'DINE_IN', customerId: null, tableId: null, notes: ''};
    orderLines: any[] = [{menuItemId: null, quantity: 1, notes: ''}];

    constructor(private route: ActivatedRoute, private http: HttpClient, private auth: AuthService) {
    }

    /** Resolves the selected feature and loads its branch-scoped data. */ ngOnInit() {
        this.route.data.subscribe(d => {
            this.section = d['section'];
            this.configure();
            this.load();
        });
    }

    get canCreate() {
        return ['menu', 'tables', 'reservations', 'customers', 'inventory', 'orders', 'billing', 'payments', 'staff', 'branches'].includes(this.section);
    }

    get canManageCategories() {
        return (this.auth.user()?.roles || []).includes('ROLE_ADMIN');
    }

    get formTitle() {
        return `Create ${this.section}`;
    }

    toggleForm() {
        this.showForm = !this.showForm;
        if (this.showForm && this.section === 'orders') this.loadOrderOptions();
    }

    get filtered() {
        return this.rows.filter(r => JSON.stringify(r).toLowerCase().includes(this.filter.toLowerCase()));
    }

    configure() {
        const cfg: any = {
            dashboard: {title: 'Operations overview', url: '/api/dashboard/summary', cols: []},
            menu: {
                title: 'Menu management',
                url: '/api/menu/items',
                cols: [['name', 'Item'], ['category_name', 'Category'], ['price', 'Price (₹)'], ['tax_rate', 'GST %'], ['available', 'Available']],
                fields: [['categoryId', 'Category ID', 'number'], ['name', 'Item name'], ['description', 'Description'], ['price', 'Price ₹', 'number'], ['taxRate', 'GST %', 'number']]
            },
            orders: {
                title: 'Orders & POS',
                url: '/api/orders',
                cols: [['order_number', 'Order'], ['status', 'Status'], ['order_type', 'Type'], ['subtotal', 'Subtotal'], ['created_at', 'Created']]
            },
            kitchen: {
                title: 'Kitchen queue',
                url: '/api/orders',
                cols: [['order_number', 'Order'], ['status', 'Status'], ['notes', 'Order notes'], ['created_at', 'Received']]
            },
            tables: {
                title: 'Table management',
                url: '/api/tables',
                cols: [['table_code', 'Table'], ['capacity', 'Seats'], ['status', 'Status']],
                fields: [['tableCode', 'Table code'], ['capacity', 'Capacity', 'number']]
            },
            reservations: {
                title: 'Table reservations',
                url: '/api/reservations',
                cols: [['table_code', 'Table'], ['customer_name', 'Customer'], ['customer_phone', 'Phone'], ['reserved_for', 'Reserved for'], ['party_size', 'Guests'], ['status', 'Status']],
                fields: [['tableId', 'Table ID', 'number'], ['customerId', 'Customer ID (optional)', 'number'], ['customerName', 'Customer name'], ['customerPhone', 'Phone'], ['reservedFor', 'YYYY-MM-DDTHH:mm'], ['partySize', 'Party size', 'number'], ['notes', 'Notes']]
            },
            customers: {
                title: 'Customers',
                url: '/api/customers',
                cols: [['name', 'Name'], ['phone', 'Phone'], ['email', 'Email'], ['notes', 'Notes']],
                fields: [['name', 'Customer name'], ['phone', 'Phone'], ['email', 'Email'], ['notes', 'Notes']]
            },
            inventory: {
                title: 'Ingredient inventory',
                url: '/api/inventory/ingredients',
                cols: [['name', 'Ingredient'], ['unit', 'Unit'], ['quantity_on_hand', 'On hand'], ['reorder_level', 'Reorder at'], ['low_stock', 'Low stock']],
                fields: [['name', 'Ingredient'], ['unit', 'Unit'], ['quantity', 'Opening quantity', 'number'], ['reorderLevel', 'Reorder level', 'number']]
            },
            payments: {
                title: 'Payments & split tenders',
                url: '/api/billing/payments',
                cols: [['order_number', 'Order'], ['payment_method', 'Method'], ['amount', 'Amount'], ['reference_number', 'Reference'], ['status', 'Status'], ['payment_date', 'Paid at']],
                fields: [['orderId', 'Order ID', 'number'], ['paymentsJson', 'Payment lines JSON']]
            },
            billing: {
                title: 'Invoices & billing',
                url: '/api/billing/invoices',
                cols: [['order_number', 'Order'], ['status', 'Status'], ['invoice_number', 'Invoice'], ['order_id', 'Order ID'], ['subtotal', 'Subtotal'], ['cgst_amount', 'CGST'], ['sgst_amount', 'SGST'], ['igst_amount', 'IGST'], ['grand_total', 'Total'], ['invoice_date', 'Date']],
                fields: [['orderId', 'Delivered/Billable order ID', 'number']]
            },
            reports: {title: 'Reports', url: '/api/dashboard/summary', cols: []},
            staff: {
                title: 'Staff & role management',
                url: '/api/admin/users',
                cols: [['username', 'Username'], ['email', 'Email'], ['display_name', 'Name'], ['role', 'Role'], ['active', 'Active']],
                fields: [['username', 'Username'], ['email', 'Email'], ['displayName', 'Display name'], ['password', 'Temporary password'], ['role', 'ROLE_ADMIN / ROLE_WAITER / ROLE_COOK']]
            },
            branches: {
                title: 'Business branches',
                url: '/api/admin/branches',
                cols: [['code', 'Code'], ['name', 'Branch'], ['city', 'City'], ['state', 'State'], ['active', 'Active']],
                fields: [['code', 'Branch code'], ['name', 'Branch name'], ['addressLine', 'Address'], ['city', 'City'], ['state', 'State'], ['postalCode', 'Postal code']]
            },
            admin: {title: 'Administration', url: '/api/billing/settings', cols: []}
        };
        const c = cfg[this.section] || cfg.dashboard;
        this.title = c.title;
        this.endpoint = c.url;
        this.summary = null;
        this.columns = (c.cols || []).map((x: any) => ({key: x[0], label: x[1]}));
        this.fields = (c.fields || []).map((x: any) => ({key: x[0], label: x[1], type: x[2]}));
    }

    endpoint = '';

    load() {
        this.error = '';
        if (this.section === 'menu') this.loadCategories();
        if (this.section === 'orders') this.loadOrderOptions();
        this.http.get<any>(this.endpoint).subscribe({
            next: r => {
                if (this.section === 'dashboard' || this.section === 'reports' || this.section === 'admin') {
                    this.summary = r;
                    this.metrics = this.section === 'admin' ? Object.entries(r).map(([k, v]) => ({
                        label: k,
                        value: String(v)
                    })) : this.section === 'dashboard' ? [{
                        label: 'Orders today',
                        value: r.orders?.totalOrders || 0
                    }, {label: 'Pending', value: r.orders?.pending || 0}, {
                        label: 'Cooking',
                        value: r.orders?.cooking || 0
                    }, {label: 'Ready', value: r.orders?.ready || 0}, {
                        label: 'Delivered',
                        value: r.orders?.delivered || 0
                    }, {label: 'Today payments', value: `₹${r.todayPayments || 0}`}, {
                        label: 'Low stock items',
                        value: r.lowStockCount || 0
                    }] : Object.entries(r.orders || {}).map(([k, v]) => ({label: k, value: String(v)}));
                    this.rows = [];
                } else {
                    this.rows = Array.isArray(r) ? r : [];
                }
            }, error: e => {
                this.error = e.status === 401 ? 'Session expired. Please sign in again.' : (e.error?.error || 'Unable to load data. Check API and database.');
            }
        });
    }

    /** Loads waiter-friendly choices used by the order form. */
    loadOrderOptions() {
        this.orderOptionsError = '';
        this.http.get<any[]>('/api/menu/items').subscribe({
            next: items => this.orderMenuItems = Array.isArray(items) ? items : [],
            error: e => {
                this.orderMenuItems = [];
                this.orderOptionsError = e.error?.error || 'Unable to load menu items. Refresh the page or restart the backend.';
            }
        });
        this.http.get<any[]>('/api/customers').subscribe({next: customers => this.orderCustomers = Array.isArray(customers) ? customers : []});
        this.http.get<any[]>('/api/tables').subscribe({next: tables => this.availableTables = (Array.isArray(tables) ? tables : []).filter(t => t.status === 'AVAILABLE')});
    }

    addOrderLine() {
        this.orderLines.push({menuItemId: null, quantity: 1, notes: ''});
    }

    removeOrderLine(index: number) {
        if (this.orderLines.length > 1) this.orderLines.splice(index, 1);
    }

    saveOrder() {
        const items = this.orderLines
            .filter(line => line.menuItemId && Number(line.quantity) > 0)
            .map(line => ({menuItemId: Number(line.menuItemId), quantity: Number(line.quantity), notes: line.notes || ''}));
        if (!items.length) {
            this.error = 'Select at least one menu item.';
            return;
        }
        this.error = '';
        this.http.post('/api/orders', {...this.orderDraft, items}).subscribe({
            next: () => {
                this.orderDraft = {orderType: 'DINE_IN', customerId: null, tableId: null, notes: ''};
                this.orderLines = [{menuItemId: null, quantity: 1, notes: ''}];
                this.showForm = false;
                this.load();
            },
            error: e => this.error = e.error?.error || 'Unable to create order.'
        });
    }

    /** Loads categories for the branch embedded in the current user's access token. */
    loadCategories() {
        this.http.get<any[]>('/api/menu/categories').subscribe({
            next: categories => this.categories = Array.isArray(categories) ? categories : [],
            error: e => {
                this.categories = [];
                this.categoryError = e.status === 401
                    ? 'Session expired. Please sign in again.'
                    : (e.error?.error || 'Unable to load menu categories.');
            }
        });
    }

    /** Creates a category for the authenticated branch and refreshes the item selector. */
    saveCategory() {
        const name = this.categoryName.trim();
        if (!name) {
            this.categoryError = 'Enter a category name.';
            return;
        }
        this.categoryError = '';
        this.categorySuccess = '';
        this.http.post('/api/admin/menu/categories', {name, sortOrder: Number(this.categorySortOrder) || 0})
            .subscribe({
                next: () => {
                    this.categoryName = '';
                    this.categorySortOrder = 0;
                    this.categorySuccess = 'Category created. You can now select it when adding a menu item.';
                    this.loadCategories();
                },
                error: e => this.categoryError = e.error?.error || 'Unable to create category.'
            });
    }

    save() {
        const endpoints: any = {
            menu: '/api/admin/menu/items',
            tables: '/api/admin/tables',
            customers: '/api/customers',
            inventory: '/api/admin/inventory/ingredients',
            orders: '/api/orders',
            reservations: '/api/reservations',
            staff: '/api/admin/users',
            branches: '/api/admin/branches'
        };
        let payload: any = {...this.draft};
        let url = endpoints[this.section];
        if (this.section === 'orders') {
            this.saveOrder();
            return;
        }
        if (this.section === 'billing') {
            url = `/api/billing/orders/${payload.orderId}/invoice`;
            payload = {};
        }
        if (this.section === 'payments') {
            url = '/api/billing/payments';
            try {
                payload.payments = JSON.parse(payload.paymentsJson || '[]');
                delete payload.paymentsJson;
            } catch {
                this.error = 'Payment JSON is invalid';
                return;
            }
        }
        this.http.post(url, payload).subscribe({
            next: () => {
                this.draft = {};
                this.showForm = false;
                this.load();
            }, error: e => this.error = e.error?.error || 'Save failed'
        });
    }

    canAdvance(row: any) {
        const roles = this.auth.user()?.roles || [];
        if (roles.includes('ROLE_ADMIN')) return ['ORDER_RECEIVED', 'IN_KITCHEN', 'COOKING', 'READY', 'DELIVERED'].includes(row.status);
        if (roles.includes('ROLE_COOK')) return ['ORDER_RECEIVED', 'IN_KITCHEN', 'COOKING'].includes(row.status);
        return ['READY', 'DELIVERED'].includes(row.status);
    }

    advance(row: any) {
        const next: any = {
            ORDER_RECEIVED: 'IN_KITCHEN',
            IN_KITCHEN: 'COOKING',
            COOKING: 'READY',
            READY: 'DELIVERED',
            DELIVERED: 'BILLABLE'
        };
        const status = next[row.status];
        if (!status) return;
        this.http.patch(`/api/kitchen/orders/${row.id}/status`, {
            status,
            note: 'Updated from kitchen workspace'
        }).subscribe({next: () => this.load(), error: e => this.error = e.error?.error || 'Status update failed'});
    }

    nextAction(s: string) {
        return ({
            ORDER_RECEIVED: 'Start kitchen',
            IN_KITCHEN: 'Start cooking',
            COOKING: 'Mark ready',
            READY: 'Mark delivered',
            DELIVERED: 'Make billable'
        } as any)[s] || '—';
    }

    format(v: any) {
        if (v === true) return 'Yes';
        if (v === false) return 'No';
        if (v === null || v === undefined) return '—';
        return typeof v === 'object' ? JSON.stringify(v) : String(v);
    }
}
