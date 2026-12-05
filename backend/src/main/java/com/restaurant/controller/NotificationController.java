package com.restaurant.controller;
import com.restaurant.service.BranchContext;import org.springframework.jdbc.core.JdbcTemplate;import org.springframework.web.bind.annotation.*;import java.util.*;
/** Exposes branch- and recipient-scoped notification inbox APIs for REST polling. */
@RestController @RequestMapping("/api/notifications") public class NotificationController{private final JdbcTemplate db;private final BranchContext ctx;public NotificationController(JdbcTemplate db,BranchContext ctx){this.db=db;this.ctx=ctx;}
 /** Lists notifications addressed to the current user or broadcast to the branch. */ @GetMapping public List<Map<String,Object>> inbox(){return db.queryForList("SELECT * FROM notifications WHERE branch_id=? AND (recipient_user_id=? OR recipient_user_id IS NULL) ORDER BY created_at DESC LIMIT 100",ctx.branchId(),ctx.userId());}
 /** Marks a notification as read only for its intended recipient/branch. */ @PatchMapping("/{id}/read") public Map<String,Object> read(@PathVariable long id){int n=db.update("UPDATE notifications SET read_at=CURRENT_TIMESTAMP WHERE id=? AND branch_id=? AND (recipient_user_id=? OR recipient_user_id IS NULL)",id,ctx.branchId(),ctx.userId());if(n==0)throw new IllegalArgumentException("Notification not found");return Map.of("updated",true);}
}
