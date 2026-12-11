package com.boutique.review_service.service;

import com.boutique.review_service.client.*;
import com.boutique.review_service.dto.*;
import com.boutique.review_service.entity.Review;
import com.boutique.review_service.repository.ReviewRepository;
import feign.FeignException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.function.Supplier;

@Service
public class ReviewService {
    private final ReviewRepository repository;
    private final CustomerClient customerClient;
    private final ProductClient productClient;

    public ReviewService(ReviewRepository repository, CustomerClient customerClient, ProductClient productClient) {
        this.repository = repository;
        this.customerClient = customerClient;
        this.productClient = productClient;
    }

    public List<Review> getAll() { return repository.findAll(); }
    public List<Review> getByProduct(Long productId) { return repository.findByProductId(productId); }
    public ReviewSummary summary(Long productId) {
        List<Review> reviews = getByProduct(productId);
        double average = reviews.stream().mapToInt(Review::getRating).average().orElse(0.0);
        return new ReviewSummary(productId, reviews.size(), Math.round(average * 100.0) / 100.0);
    }

    private void checkReference(Supplier<ReferenceDto> call, Long id, String label) {
        ReferenceDto result;
        try { result = call.get(); }
        catch (FeignException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, label + " introuvable");
        } catch (FeignException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, label + " : service indisponible");
        }
        if (result == null || !id.equals(result.id())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, label + " introuvable");
        }
    }

    public Review create(ReviewRequest request) {
        if (request.customerId() == null || request.customerId() <= 0 ||
            request.productId() == null || request.productId() <= 0 ||
            request.rating() == null || request.rating() < 1 || request.rating() > 5 ||
            request.comment() == null || request.comment().isBlank() || request.comment().length() > 1000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Client, produit, note de 1 a 5 et commentaire valides obligatoires");
        }
        checkReference(() -> customerClient.getCustomer(request.customerId()), request.customerId(), "Client");
        checkReference(() -> productClient.getProduct(request.productId()), request.productId(), "Produit");
        if (repository.existsByCustomerIdAndProductId(request.customerId(), request.productId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce client a deja donne son avis sur ce produit");
        }
        try {
            return repository.saveAndFlush(new Review(request.customerId(), request.productId(), request.rating(), request.comment().trim()));
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Conflit lors de la creation de l'avis");
        }
    }
}