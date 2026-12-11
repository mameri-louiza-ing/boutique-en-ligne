package com.boutique.order_service;

import feign.FeignException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository repo;
    private final CustomerClient customerClient;
    private final ProductClient productClient;

    public OrderService(OrderRepository repo, CustomerClient customerClient, ProductClient productClient) {
        this.repo = repo;
        this.customerClient = customerClient;
        this.productClient = productClient;
    }

    public Order createOrder(OrderRequest req) {
        if (req.quantity() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantité invalide");
        }

        // 1. Le client existe ?
        try {
            customerClient.getCustomer(req.customerId());
        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Client introuvable");
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Customer service indisponible");
        }

        // 2. Le produit existe et le stock est suffisant ?
        ProductDto product;
        try {
            product = productClient.getProduct(req.productId());
        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Produit introuvable");
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Product service indisponible");
        }
        if (product.stock() < req.quantity()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Stock insuffisant");
        }

        // 3. Mise à jour du stock : si ça échoue, pas de commande
        try {
            productClient.decreaseStock(req.productId(), req.quantity());
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Mise à jour du stock impossible");
        }

        // 4. Enregistrement ; si échec, on remet le stock (compensation)
        try {
            Order o = new Order();
            o.setCustomerId(req.customerId());
            o.setProductId(req.productId());
            o.setQuantity(req.quantity());
            o.setTotalPrice(product.price() * req.quantity());
            o.setStatus("CONFIRMED");
            o.setCreatedAt(LocalDateTime.now());
            return repo.save(o);
        } catch (Exception e) {
            productClient.increaseStock(req.productId(), req.quantity());
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Commande annulée");
        }
    }

    public List<Order> findAll() {
        return repo.findAll();
    }

    public Order findById(Long id) {
        return repo.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Commande introuvable"));
    }
}