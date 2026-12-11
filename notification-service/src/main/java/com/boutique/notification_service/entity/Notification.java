package com.boutique.notification_service.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity
@Table(name = "notifications", uniqueConstraints = @UniqueConstraint(columnNames = {"order_id", "event_type"}))
public class Notification {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "order_id", nullable = false)
    private Long orderId;
    @Column(nullable = false)
    private Long customerId;
    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false)
    private NotificationType type;
    @Column(nullable = false, length = 255)
    private String message;
    @Column(name = "is_read", nullable = false)
    private boolean read;
    @Column(nullable = false)
    private LocalDateTime createdAt;
    protected Notification() {}
    public Notification(Long orderId, Long customerId, NotificationType type, String message) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.type = type;
        this.message = message;
        this.createdAt = LocalDateTime.now();
    }
    public Long getId() { return id; }
    public Long getOrderId() { return orderId; }
    public Long getCustomerId() { return customerId; }
    public NotificationType getType() { return type; }
    public String getMessage() { return message; }
    public boolean isRead() { return read; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void markRead() { this.read = true; }
}