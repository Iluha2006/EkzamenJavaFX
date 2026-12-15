package org.example.demo.Handler;

import javafx.scene.control.ComboBox;
import org.example.demo.Product;
import org.example.demo.Service;


import java.util.Comparator;
import java.util.List;

public class SortHandler {

    private  Service service;
    public SortHandler(Service service) {
        this.service = service;
    }


    public void setupSorting(ComboBox<String> sortBy) {

            sortBy.setVisible(true);
            sortBy.getItems().clear();
            sortBy.getItems().addAll(
                    "Без сортировки",
                    "По возрастанию цены",
                    "По убыванию цены"
            );
            sortBy.getSelectionModel().selectFirst();

    }

    public void sortProducts(List<Product> products, ComboBox<String> sortBy) {
        String selectedOption = sortBy.getSelectionModel().getSelectedItem();
        if (selectedOption == null || selectedOption.equals("Без сортировки")) return;

        Comparator<Product> comparator;
        switch (selectedOption) {
            case "По возрастанию цены":
                comparator = Comparator.comparing(Product::getPrice);
                break;
            case "По убыванию цены":
                comparator = Comparator.comparing(Product::getPrice).reversed();
                break;
            default:
                return;
        }
        products.sort(comparator);
    }
}