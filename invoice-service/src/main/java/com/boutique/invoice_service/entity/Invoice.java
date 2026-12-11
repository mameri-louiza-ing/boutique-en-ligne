package com.boutique.invoice_service.entity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Entity
@Table(name = "invoices")
public class Invoice {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true) private Long orderId;
    @Column(nullable = false, unique = true, length = 60) private String number;
    @Column(nullable = false) private Long customerId;
    @Column(nullable = false, length = 512) private String customerName;
    @Column(nullable = false) private Long productId;
    @Column(nullable = false, length = 512) private String productName;
    @Column(nullable = false) private int quantity;
    @Column(nullable = false, precision = 19, scale = 2) private BigDecimal amount;
    @Column(nullable = false, length = 3) private String currency;
    @Column(nullable = false) private LocalDateTime createdAt;
    protected Invoice() {}
    public Invoice(Long orderId, Long customerId, String customerName, Long productId,
                   String productName, int quantity, BigDecimal amount) {
        this.orderId = orderId; this.number = "NOVA-" + orderId;
        this.customerId = customerId; this.customerName = customerName;
        this.productId = productId; this.productName = productName;
        this.quantity = quantity; this.amount = amount;
        this.currency = "DZD"; this.createdAt = LocalDateTime.now();
    }
    public Long getId() { return id; }
    public Long getOrderId() { return orderId; }
    public String getNumber() { return number; }
    public Long getCustomerId() { return customerId; }
    public String getCustomerName() { return customerName; }
    public Long getProductId() { return productId; }
    public String getProductName() { return productName; }
    public int getQuantity() { return quantity; }
    public BigDecimal getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}