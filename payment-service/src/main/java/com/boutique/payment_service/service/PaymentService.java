package com.boutique.payment_service.service;

import com.boutique.payment_service.client.OrderClient;
import com.boutique.payment_service.dto.*;
import com.boutique.payment_service.entity.*;
import com.boutique.payment_service.repository.PaymentRepository;
import feign.FeignException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class PaymentService {
    private final PaymentRepository repository;
    private final OrderClient orderClient;

    public PaymentService(PaymentRepository repository, OrderClient orderClient) {
        this.repository = repository;
        this.orderClient = orderClient;
    }

    public List<Payment> getAll() { return repository.findAll(); }

    public Payment getById(Long id) {
        return repository.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Paiement introuvable"));
    }

    public Payment getByOrder(Long orderId) {
        return repository.findByOrderId(orderId).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Paiement introuvable"));
    }

    public Payment create(PaymentRequest request) {
        if (request.orderId() == null || request.orderId() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Commande valide obligatoire");
        }
        if (repository.existsByOrderId(request.orderId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Un paiement existe deja pour cette commande");
        }
        List<OrderDto> orders;
        try {
            orders = orderClient.getOrders();
        } catch (FeignException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Order-service indisponible");
        }
        if (orders == null) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Reponse Order-service invalide");
        }
        OrderDto order = orders.stream().filter(o -> request.orderId().equals(o.id())).findFirst()
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Commande introuvable"));
        if (!"CONFIRMED".equals(order.status())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La commande doit etre confirmee");
        }
        if (order.totalPrice() == null || order.totalPrice().signum() <= 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Montant de commande invalide");
        }
        BigDecimal amount = order.totalPrice().setScale(2, RoundingMode.HALF_UP);
        if (amount.signum() <= 0 || amount.precision() > 19) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Montant de commande invalide");
        }
        try {
            return repository.saveAndFlush(new Payment(request.orderId(), amount));
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Conflit lors de la creation du paiement");
        }
    }

    @Transactional
    public Payment simulate(Long id, SimulationRequest request) {
        if (request.success() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le resultat de simulation est obligatoire");
        }
        Payment payment = repository.findForUpdate(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Paiement introuvable"));
        if (payment.getStatus() == PaymentStatus.PAID) {
            if (request.success()) { return payment; }
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Un paiement valide ne peut pas etre annule");
        }
        payment.setStatus(request.success() ? PaymentStatus.PAID : PaymentStatus.FAILED);
        return repository.save(payment);
    }
}