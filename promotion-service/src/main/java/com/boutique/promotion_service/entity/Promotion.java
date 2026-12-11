package com.boutique.promotion_service.entity;
import jakarta.persistence.*;
import java.time.LocalDate;
@Entity
@Table(name = "promotions")
public class Promotion {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 40)
    private String code;
    @Column(nullable = false)
    private Long productId;
    @Column(nullable = false)
    private int discountPercent;
    @Column(nullable = false)
    private LocalDate startDate;
    @Column(nullable = false)
    private LocalDate endDate;
    @Column(nullable = false)
    private boolean active;
    protected Promotion() {}
    public Promotion(String code, Long productId, int discountPercent, LocalDate startDate, LocalDate endDate) {
        this.code = code; this.productId = productId; this.discountPercent = discountPercent;
        this.startDate = startDate; this.endDate = endDate; this.active = true;
    }
    public Long getId() { return id; }
    public String getCode() { return code; }
    public Long getProductId() { return productId; }
    public int getDiscountPercent() { return discountPercent; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}