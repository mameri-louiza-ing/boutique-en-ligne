package com.boutique.promotion_service.service;
import com.boutique.promotion_service.client.ProductClient;
import com.boutique.promotion_service.dto.*;
import com.boutique.promotion_service.entity.Promotion;
import com.boutique.promotion_service.repository.PromotionRepository;
import feign.FeignException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
@Service
public class PromotionService {
    private final PromotionRepository repository;
    private final ProductClient productClient;
    public PromotionService(PromotionRepository repository, ProductClient productClient) {
        this.repository = repository; this.productClient = productClient;
    }
    public List<Promotion> getAll() { return repository.findAll(); }
    public Promotion getById(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Promotion introuvable"));
    }
    private String normalize(String code) {
        if (code == null || !code.trim().matches("[A-Za-z0-9_-]{3,40}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Code de 3 a 40 caracteres obligatoire");
        }
        return code.trim().toUpperCase(Locale.ROOT);
    }
    private ProductDto product(Long id) {
        if (id == null || id <= 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Produit invalide");
        ProductDto p;
        try { p = productClient.getProduct(id); }
        catch (FeignException.NotFound e) { throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Produit introuvable"); }
        catch (FeignException e) { throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Product-service indisponible"); }
        if (p == null || !id.equals(p.id())) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Produit introuvable");
        return p;
    }
    public Promotion create(PromotionRequest r) {
        String code = normalize(r.code());
        if (r.discountPercent() == null || r.discountPercent() < 1 || r.discountPercent() > 100 ||
            r.startDate() == null || r.endDate() == null || r.endDate().isBefore(r.startDate())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Reduction de 1 a 100 et dates valides obligatoires");
        }
        product(r.productId());
        if (repository.existsByCode(code)) throw new ResponseStatusException(HttpStatus.CONFLICT, "Code deja utilise");
        try { return repository.saveAndFlush(new Promotion(code, r.productId(), r.discountPercent(), r.startDate(), r.endDate())); }
        catch (DataIntegrityViolationException e) { throw new ResponseStatusException(HttpStatus.CONFLICT, "Conflit de promotion"); }
    }
    public Promotion setActive(Long id, Boolean active) {
        if (active == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Active obligatoire");
        Promotion p = getById(id); p.setActive(active); return repository.save(p);
    }
    public PromotionQuote quote(QuoteRequest r) {
        String code = normalize(r.code());
        if (r.quantity() == null || r.quantity() <= 0 || r.productId() == null || r.productId() <= 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Produit et quantite valides obligatoires");
        Promotion p = repository.findByCode(code).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Code inconnu"));
        LocalDate today = LocalDate.now();
        if (!p.isActive() || today.isBefore(p.getStartDate()) || today.isAfter(p.getEndDate()) || !p.getProductId().equals(r.productId()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Promotion non applicable");
        ProductDto product = product(r.productId());
        if (product.price() == null || product.price().signum() < 0)
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Prix produit invalide");
        BigDecimal original = product.price().multiply(BigDecimal.valueOf(r.quantity())).setScale(2, RoundingMode.HALF_UP);
        BigDecimal discount = original.multiply(BigDecimal.valueOf(p.getDiscountPercent())).movePointLeft(2).setScale(2, RoundingMode.HALF_UP);
        return new PromotionQuote(code, r.productId(), product.name(), r.quantity(), p.getDiscountPercent(), original, discount, original.subtract(discount), "DZD");
    }
}