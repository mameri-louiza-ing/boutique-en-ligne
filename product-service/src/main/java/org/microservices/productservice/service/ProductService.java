
package org.microservices.productservice.service;

import org.microservices.productservice.model.Product;
import org.microservices.productservice.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository repository;
    private final EntityManager entityManager;

    public ProductService(ProductRepository repository,
                          EntityManager entityManager) {
        this.repository = repository;
        this.entityManager = entityManager;
    }

    // Afficher tous les produits
    public List<Product> getAllProducts() {
        return repository.findAll();
    }

    // Rechercher un produit par son ID
    public Product getProductById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Produit introuvable"));
    }

    // Ajouter un produit
    public Product addProduct(Product product) {
        validateProduct(product);
        product.setId(null);
        return repository.save(product);
    }

    // Modifier un produit
    @Transactional
    public Product updateProduct(Long id, Product product) {
        validateProduct(product);

        Product existingProduct = lockProduct(id);

        existingProduct.setName(product.getName());
        existingProduct.setPrice(product.getPrice());
        existingProduct.setStock(product.getStock());

        return repository.save(existingProduct);
    }

    // Supprimer un produit
    @Transactional
    public void deleteProduct(Long id) {
        repository.delete(lockProduct(id));
    }

    // Diminuer le stock lors d'une commande
    @Transactional
    public void decreaseStock(Long id, int quantity) {
        validateQuantity(quantity);

        Product product = lockProduct(id);

        if (product.getStock() < quantity) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Stock insuffisant");
        }

        product.setStock(product.getStock() - quantity);
        repository.save(product);
    }

    // Restaurer le stock en cas d'échec
    @Transactional
    public void increaseStock(Long id, int quantity) {
        validateQuantity(quantity);

        Product product = lockProduct(id);

        if (quantity > Integer.MAX_VALUE - product.getStock()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Quantite trop grande");
        }

        product.setStock(product.getStock() + quantity);
        repository.save(product);
    }

    // Verrouiller le produit pendant la modification
    private Product lockProduct(Long id) {
        Product product = entityManager.find(
                Product.class, id, LockModeType.PESSIMISTIC_WRITE);

        if (product == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Produit introuvable");
        }

        return product;
    }

    // Vérifier les données du produit
    private void validateProduct(Product product) {
        if (product.getName() == null
                || product.getName().isBlank()
                || !Double.isFinite(product.getPrice())
                || product.getPrice() <= 0
                || product.getStock() < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Produit invalide");
        }
    }

    // Vérifier la quantité
    private void validateQuantity(int quantity) {
        if (quantity <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Quantite invalide");
        }
    }
}
