package org.example.demo;

import java.math.BigDecimal;


public class Product {


    public static final int MANY_THRESHOLD = 3;

    private int productId;
    private String categoryName;
    private String subcategoryName;
    private String manufacturerName;
    private String imageName;
    private String productName;
    private String description;
    private String composition;
    private int price;

    public int getDiscount() {
        return discount;
    }

    private int totalQuantity;
    private String availableSizes;
    private int discount = 25;
    private int totalPrice;

    public Product() {
    }

    public Product(int productId, String categoryName, String subcategoryName, String manufacturerName,
                   String imageName, String productName, String description, String composition,
                    int price, int totalQuantity, String availableSizes) {
        this.productId = productId;
        this.categoryName = categoryName;
        this.subcategoryName = subcategoryName;
        this.manufacturerName = manufacturerName;
        this.imageName = imageName;
        this.productName = productName;
        this.description = description;
        this.composition = composition;
        this.price = price;
        this.totalQuantity = totalQuantity;
        this.availableSizes = availableSizes;
    }


    public int getQuantity() {
        return totalQuantity;
    }


    public boolean isMany() {
        return totalQuantity > MANY_THRESHOLD;
    }


    public boolean isScarce() {
        return totalQuantity <= MANY_THRESHOLD;
    }

    public String getAvailability() {
        return isMany() ? "много" : "мало";
    }



    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getSubcategoryName() {
        return subcategoryName;
    }

    public void setSubcategoryName(String subcategoryName) {
        this.subcategoryName = subcategoryName;
    }

    public String getManufacturerName() {
        return manufacturerName;
    }

    public void setManufacturerName(String manufacturerName) {
        this.manufacturerName = manufacturerName;
    }

    public String getImageName() {
        return imageName;
    }

    public void setImageName(String imageName) {
        this.imageName = imageName;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getComposition() {
        return composition;
    }

    public void setComposition(String composition) {
        this.composition = composition;
    }

    public  int getPrice() {
        return price;
    }

    public void setPrice(int  price) {
        this.price = price;
    }

    public int getTotalQuantity() {
        return totalQuantity;
    }

    public void setTotalQuantity(int totalQuantity) {
        this.totalQuantity = totalQuantity;
    }

    public String getAvailableSizes() {
        return availableSizes;
    }

    public void setAvailableSizes(String availableSizes) {
        this.availableSizes = availableSizes;
    }

    public double calculateTotalPrice() {
        if (discount > 0) {
            this.totalPrice = getPrice() - ( getPrice() / 100 * discount);
        } else {
            this.totalPrice = price;
        }
        return this.totalPrice;
    }

}
