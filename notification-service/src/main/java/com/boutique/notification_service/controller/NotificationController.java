package com.boutique.notification_service.controller;
import com.boutique.notification_service.entity.Notification;
import com.boutique.notification_service.service.NotificationService;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationService service;
    public NotificationController(NotificationService service) { this.service = service; }
    @GetMapping public List<Notification> getAll() { return service.getAll(); }
    @GetMapping("/customer/{id}") public List<Notification> getByCustomer(@PathVariable("id") Long id) { return service.getByCustomer(id); }
    @PostMapping("/sync/{orderId}") public List<Notification> sync(@PathVariable("orderId") Long orderId) { return service.sync(orderId); }
    @PutMapping("/{id}/read") public Notification markRead(@PathVariable("id") Long id) { return service.markRead(id); }
}