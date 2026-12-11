package com.boutique.payment_service.controller;

import com.boutique.payment_service.dto.*;
import com.boutique.payment_service.entity.Payment;
import com.boutique.payment_service.service.PaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final PaymentService service;
    public PaymentController(PaymentService service) { this.service = service; }
    @GetMapping
    public List<Payment> getAll() { return service.getAll(); }
    @GetMapping("/{id}")
    public Payment getById(@PathVariable("id") Long id) { return service.getById(id); }
    @GetMapping("/order/{orderId}")
    public Payment getByOrder(@PathVariable("orderId") Long orderId) { return service.getByOrder(orderId); }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Payment create(@RequestBody PaymentRequest request) { return service.create(request); }
    @PutMapping("/{id}/simulate")
    public Payment simulate(@PathVariable("id") Long id, @RequestBody SimulationRequest request) {
        return service.simulate(id, request);
    }
}