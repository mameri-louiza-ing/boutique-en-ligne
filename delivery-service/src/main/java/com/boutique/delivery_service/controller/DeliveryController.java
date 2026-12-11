package com.boutique.delivery_service.controller;

import com.boutique.delivery_service.dto.*;
import com.boutique.delivery_service.entity.Delivery;
import com.boutique.delivery_service.service.DeliveryService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/deliveries")
public class DeliveryController {
    private final DeliveryService service;
    public DeliveryController(DeliveryService service) { this.service = service; }
    @GetMapping
    public List<Delivery> getAll() { return service.getAll(); }
    @GetMapping("/{id}")
    public Delivery getById(@PathVariable Long id) { return service.getById(id); }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Delivery create(@RequestBody DeliveryRequest request) { return service.create(request); }
    @PutMapping("/{id}/status")
    public Delivery updateStatus(@PathVariable Long id, @RequestBody StatusRequest request) {
        return service.updateStatus(id, request.status());
    }
}