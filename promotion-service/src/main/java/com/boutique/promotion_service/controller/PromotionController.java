package com.boutique.promotion_service.controller;
import com.boutique.promotion_service.dto.*;
import com.boutique.promotion_service.entity.Promotion;
import com.boutique.promotion_service.service.PromotionService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/promotions")
public class PromotionController {
    private final PromotionService service;
    public PromotionController(PromotionService service) { this.service = service; }
    @GetMapping public List<Promotion> getAll() { return service.getAll(); }
    @GetMapping("/{id}") public Promotion getById(@PathVariable("id") Long id) { return service.getById(id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Promotion create(@RequestBody PromotionRequest request) { return service.create(request); }
    @PutMapping("/{id}/active")
    public Promotion setActive(@PathVariable("id") Long id, @RequestBody ActiveRequest request) { return service.setActive(id, request.active()); }
    @PostMapping("/quote")
    public PromotionQuote quote(@RequestBody QuoteRequest request) { return service.quote(request); }
}