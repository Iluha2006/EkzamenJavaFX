package org.example.demo;

import java.math.BigDecimal;

public class StockItem {

    private int stockItemId;
    private String productName;
    private String manufacturerName;
    private String sizeValue;
    private BigDecimal price = BigDecimal.ZERO;
    private int availableQuantity;

    public StockItem() {
    }

    public StockItem(int stockItemId, String productName, String manufacturerName,
                     String sizeValue, BigDecimal price, int availableQuantity) {
        this.stockItemId = stockItemId;
        this.productName = productName;
        this.manufacturerName = manufacturerName;
        this.sizeValue = sizeValue;
        this.price = price;
        this.availableQuantity = availableQuantity;
    }

    @Override
    public String toString() {
        return productName + " · " + manufacturerName + " · размер " + sizeValue
                + " · остаток " + availableQuantity + " шт.";
    }

    public int getStockItemId() {
        return stockItemId;
    }

    public void setStockItemId(int stockItemId) {
        this.stockItemId = stockItemId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getManufacturerName() {
        return manufacturerName;
    }

    public void setManufacturerName(String manufacturerName) {
        this.manufacturerName = manufacturerName;
    }

    public String getSizeValue() {
        return sizeValue;
    }

    public void setSizeValue(String sizeValue) {
        this.sizeValue = sizeValue;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public int getAvailableQuantity() {
        return availableQuantity;
    }

    public void setAvailableQuantity(int availableQuantity) {
        this.availableQuantity = availableQuantity;
    }
}
