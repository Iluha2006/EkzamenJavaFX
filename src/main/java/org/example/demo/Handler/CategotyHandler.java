package org.example.demo.Handler;

import org.example.demo.Product;
import org.example.demo.Repository.ProductRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class CategotyHandler {

    private ProductRepository productRepository;

    public CategotyHandler(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> filterByCategory(List<Product> products, String category) {
        if (category == null || category.isBlank() || "Все категории".equals(category)) {
            return new ArrayList<>(products);
        }
        return products.stream()
                .filter(p -> category.equals(p.getCategoryName()))
                .collect(Collectors.toList());
    }

}
