package org.example.demo.Handler;

import org.example.demo.Product;

import java.util.List;

public class SearchHandler {

    public List<Product> search(List<Product> products, String query) {
        if (query == null || query.isBlank()) {
            return products;
        }
        String needle = query.trim().toLowerCase();
        return products.stream().filter(p-> p.getProductName() != null && p.getProductName().toLowerCase().contains(needle) ||
                        p.getComposition() != null && p.getProductName().toLowerCase().contains(needle)
                ).toList();

    }


}
