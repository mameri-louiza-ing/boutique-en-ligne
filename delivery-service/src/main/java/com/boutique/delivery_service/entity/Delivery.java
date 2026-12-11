package com.boutique.delivery_service.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "deliveries")
public class Delivery {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private Long orderId;
    @Column(nullable = false)
    private String address;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeliveryStatus status;
    private LocalDateTime createdAt;
    @Version
    private Long version;

    public Delivery() {}
    public Delivery(Long orderId, String address) {
        this.orderId = orderId;
        this.address = address;
        this.status = DeliveryStatus.PREPARING;
        this.createdAt = LocalDateTime.now();
    }
    public Long getId() { return id; }
    public Long getOrderId() { return orderId; }
    public String getAddress() { return address; }
    public DeliveryStatus getStatus() { return status; }
    public void setStatus(DeliveryStatus status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}