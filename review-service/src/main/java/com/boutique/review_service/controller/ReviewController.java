package com.boutique.review_service.controller;

import com.boutique.review_service.dto.*;
import com.boutique.review_service.entity.Review;
import com.boutique.review_service.service.ReviewService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {
    private final ReviewService service;
    public ReviewController(ReviewService service) { this.service = service; }
    @GetMapping
    public List<Review> getAll() { return service.getAll(); }
    @GetMapping("/product/{productId}")
    public List<Review> getByProduct(@PathVariable("productId") Long productId) { return service.getByProduct(productId); }
    @GetMapping("/product/{productId}/summary")
    public ReviewSummary summary(@PathVariable("productId") Long productId) { return service.summary(productId); }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Review create(@RequestBody ReviewRequest request) { return service.create(request); }
}