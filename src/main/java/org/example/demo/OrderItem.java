package org.example.demo;

import java.math.BigDecimal;


public class OrderItem {

    private int orderItemId;
    private int orderId;
    private int stockItemId;
    private String productName;
    private String manufacturerName;
    private String sizeValue;
    private int quantity;
    private BigDecimal unitPrice = BigDecimal.ZERO;

    public OrderItem() {
    }

    public OrderItem(int orderItemId, int orderId, int stockItemId, String productName,
                     String manufacturerName, String sizeValue, int quantity, BigDecimal unitPrice) {
        this.orderItemId = orderItemId;
        this.orderId = orderId;
        this.stockItemId = stockItemId;
        this.productName = productName;
        this.manufacturerName = manufacturerName;
        this.sizeValue = sizeValue;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }


    public String getProductLabel() {
        return productName == null ? "—" : productName;
    }

    public String getManufacturerLabel() {
        return manufacturerName == null ? "—" : manufacturerName;
    }

    public String getSizeLabel() {
        return sizeValue == null || sizeValue.isBlank() ? "—" : sizeValue;
    }

    public BigDecimal getLineTotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    @Override
    public String toString() {
        return getProductLabel() + " | " + getManufacturerLabel() + " | размер " + getSizeLabel()
                + " | " + quantity + " шт. | " + unitPrice + " ₽ | итого " + getLineTotal() + " ₽";
    }

    public int getOrderItemId() {
        return orderItemId;
    }

    public void setOrderItemId(int orderItemId) {
        this.orderItemId = orderItemId;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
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

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }
}
