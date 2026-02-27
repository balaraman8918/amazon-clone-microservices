package com.amazonclone.notification.controller;

import com.amazonclone.notification.model.Notification;
import com.amazonclone.notification.service.NotificationService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    // GET /api/notifications — get my notifications
    @GetMapping
    public ResponseEntity<?> getMyNotifications(HttpServletRequest req) {
        String userId = req.getHeader("X-User-Id");
        if (userId == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "Unauthorized"));
        List<Notification> notifications = notificationService.getNotificationsForUser(userId);
        return ResponseEntity.ok(Map.of(
                "notifications", notifications,
                "unreadCount", notificationService.getUnreadCount(userId)));
    }

    // PUT /api/notifications/{id}/read — mark one as read
    @PutMapping("/{id}/read")
    public ResponseEntity<?> markRead(@PathVariable String id, HttpServletRequest req) {
        String userId = req.getHeader("X-User-Id");
        if (userId == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "Unauthorized"));
        notificationService.markRead(id);
        return ResponseEntity.ok(Map.of("message", "Notification marked as read"));
    }

    // PUT /api/notifications/read-all — mark all as read
    @PutMapping("/read-all")
    public ResponseEntity<?> markAllRead(HttpServletRequest req) {
        String userId = req.getHeader("X-User-Id");
        if (userId == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "Unauthorized"));
        notificationService.markAllRead(userId);
        return ResponseEntity.ok(Map.of("message", "All notifications marked as read"));
    }
}
