
package org.microservices.productservice.controller;

import org.microservices.productservice.model.Product;
import org.microservices.productservice.service.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

@RestController
@RequestMapping({"/products", "/api/products"})
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // Tester le microservice
    @GetMapping("/ping")
    public String ping() {
        return "Product-service fonctionne correctement";
    }

    // Identifier l'instance pour tester LoadBalancer
    @GetMapping("/instance")
    public String getInstance(HttpServletRequest request) {
        return "Product-service - Port : " + request.getLocalPort();
    }

    // Afficher tous les produits
    @GetMapping
    public List<Product> getAllProducts() {
        return productService.getAllProducts();
    }

    // Rechercher un produit par son ID
    @GetMapping("/{id}")
    public Product getProductById(@PathVariable Long id) {
        return productService.getProductById(id);
    }

    // Ajouter un produit
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Product addProduct(@RequestBody Product product) {
        return productService.addProduct(product);
    }

    // Modifier un produit
    @PutMapping("/{id}")
    public Product updateProduct(@PathVariable Long id,
                                 @RequestBody Product product) {
        return productService.updateProduct(id, product);
    }

    // Supprimer un produit
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
    }

    // Diminuer le stock
    @PutMapping("/{id}/decrease-stock")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void decreaseStock(@PathVariable Long id,
                              @RequestParam("quantity") int quantity) {
        productService.decreaseStock(id, quantity);
    }

    // Restaurer le stock
    @PutMapping("/{id}/increase-stock")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void increaseStock(@PathVariable Long id,
                              @RequestParam("quantity") int quantity) {
        productService.increaseStock(id, quantity);
    }
}
