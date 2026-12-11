
package org.microservices.productservice.config;

import org.microservices.productservice.model.Product;
import org.microservices.productservice.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initProducts(ProductRepository repository) {
        return args -> {

            if (repository.count() == 0) {

                repository.save(new Product("Ordinateur", 85000, 10));
                repository.save(new Product("Souris", 2000, 30));
                repository.save(new Product("Clavier", 4500, 20));
                repository.save(new Product("Ecran", 25000, 15));
                repository.save(new Product("Casque", 3500, 25));

                System.out.println("Produits initialises avec succes !");
            }
        };
    }
}
