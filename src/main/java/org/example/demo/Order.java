package org.example.demo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;


public class Order {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private int orderId;
    private int userId;
    private LocalDateTime orderDate;
    private String clientFullName;
    private BigDecimal totalAmount = BigDecimal.ZERO;
    private int itemCount;

    public Order() {
    }

    public Order(int orderId, int userId, LocalDateTime orderDate, String clientFullName,
                 BigDecimal totalAmount, int itemCount) {
        this.orderId = orderId;
        this.userId = userId;
        this.orderDate = orderDate;
        this.clientFullName = clientFullName;
        this.totalAmount = totalAmount;
        this.itemCount = itemCount;
    }

    public String getFormattedDate() {
        return orderDate == null ? "—" : DATE_FORMAT.format(orderDate);
    }

    /** Номер заказа для отображения в списке. */
    public String getNumberLabel() {
        return "№ " + orderId;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }

    public String getClientFullName() {
        return clientFullName;
    }

    public void setClientFullName(String clientFullName) {
        this.clientFullName = clientFullName;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public int getItemCount() {
        return itemCount;
    }

    public void setItemCount(int itemCount) {
        this.itemCount = itemCount;
    }
}
