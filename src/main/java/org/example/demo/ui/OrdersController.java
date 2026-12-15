package org.example.demo.ui;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.Spinner;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import org.example.demo.DB.DBHandler;
import org.example.demo.Order;
import org.example.demo.OrderItem;
import org.example.demo.Repository.OrderRepository;
import org.example.demo.Service;
import org.example.demo.StockItem;
import org.example.demo.User;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Контроллер заказов.
 * Доступ: менеджер и администратор. Изменение даты — только администратор.
 */
public class OrdersController {

    @FXML private Label status;
    @FXML private Label accessHint;
    @FXML private Label orderTotal;
    @FXML private TableView<Order> ordersTable;
    @FXML private TableView<OrderItem> itemsTable;
    @FXML private Button btnNewOrder;
    @FXML private Button btnAddItem;
    @FXML private Button btnRemoveItem;
    @FXML private Button btnDeleteOrder;
    @FXML private Button btnEditDate;

    private OrderRepository orderRepository;
    private boolean canManage;
    private boolean canEditOrder;

    @FXML
    public void initialize() {
        orderRepository = new OrderRepository(new DBHandler());
        applyRoleAccess();
        setupOrdersTable();
        setupItemsTable();
        loadOrders();
    }

    private void applyRoleAccess() {
        User user = Service.getInstance().getCurrentUser();
        canManage = user != null && (user.isManager() || user.isAdmin());
        canEditOrder = user != null && user.isAdmin();

        btnAddItem.setDisable(!canManage);
        btnRemoveItem.setDisable(!canManage);
        btnDeleteOrder.setDisable(!canManage);
        btnEditDate.setDisable(!canEditOrder);

        accessHint.setText("Роль: " + (user == null ? "Гость" : user.getRole()));
    }

    @FXML
    private void back() {
        Service.getInstance().changeScene("List.fxml", "Каталог обуви");
    }

    @FXML
    private void newOrder() {
        if (!canManage()) { showDenied(); return; }
        User user = Service.getInstance().getCurrentUser();
        if (user == null || !user.isAuthorized()) {
            status.setText("Создание заказа доступно только авторизованным сотрудникам");
            return;
        }
        try {
            int orderId = orderRepository.createOrder(user.getUserId());
            status.setText("Создан заказ № " + orderId + ". Добавьте товарные позиции.");
            loadOrders();
            selectOrder(orderId);
        } catch (SQLException e) {
            status.setText("Ошибка создания заказа: " + e.getMessage());
        }
    }

    @FXML
    private void addItem() {
        if (!canManage()) { showDenied(); return; }
        Order order = ordersTable.getSelectionModel().getSelectedItem();
        if (order == null) {
            status.setText("Сначала выберите заказ в списке слева");
            return;
        }
        List<StockItem> stock;
        try {
            stock = orderRepository.findStockItems();
        } catch (SQLException e) {
            status.setText("Ошибка склада: " + e.getMessage());
            return;
        }
        if (stock.isEmpty()) {
            status.setText("Нет доступных позиций на складе");
            return;
        }

        ListView<StockItem> picker = new ListView<>(FXCollections.observableArrayList(stock));
        picker.setPrefWidth(480);
        picker.setPrefHeight(300);
        picker.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
        picker.getSelectionModel().selectFirst();
        picker.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(StockItem item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.toString());
            }
        });

        Spinner<Integer> quantitySpinner = new Spinner<>(1, stock.get(0).getAvailableQuantity(), 1);
        quantitySpinner.setEditable(true);
        quantitySpinner.setPrefWidth(120);
        picker.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            if (selected != null) {
                quantitySpinner.setValueFactory(new javafx.scene.control.SpinnerValueFactory.IntegerSpinnerValueFactory(1, selected.getAvailableQuantity(), 1));
            }
        });

        javafx.scene.layout.VBox content = new javafx.scene.layout.VBox(8, picker, new Label("Количество:"), quantitySpinner);
        content.setPadding(new javafx.geometry.Insets(8));

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Добавить позицию в заказ № " + order.getOrderId());
        dialog.setHeaderText("Выберите позицию склада и количество");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.getDialogPane().setContent(content);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isEmpty() || result.get() != ButtonType.OK) {
            status.setText("Добавление позиции отменено");
            return;
        }
        StockItem selected = picker.getSelectionModel().getSelectedItem();
        if (selected == null) {
            status.setText("Позиция не выбрана");
            return;
        }
        int quantity = quantitySpinner.getValue() == null ? 1 : quantitySpinner.getValue();
        if (quantity <= 0 || quantity > selected.getAvailableQuantity()) {
            status.setText("Нельзя выбрать больше, чем есть на складе (" + selected.getAvailableQuantity() + " шт.).");
            return;
        }

        try {
            orderRepository.addItem(order.getOrderId(), selected.getStockItemId(), quantity, selected.getPrice());
            status.setText("Позиция добавлена в заказ № " + order.getOrderId());
            loadOrders();
            selectOrder(order.getOrderId());
        } catch (SQLException e) {
            status.setText("Ошибка добавления позиции: " + e.getMessage());
        }
    }

    @FXML
    private void removeItem() {
        if (!canManage()) { showDenied(); return; }
        Order order = ordersTable.getSelectionModel().getSelectedItem();
        OrderItem item = itemsTable.getSelectionModel().getSelectedItem();
        if (order == null || item == null) {
            status.setText("Выберите заказ и позицию, которую нужно удалить");
            return;
        }
        try {
            orderRepository.removeItem(item.getOrderItemId());
            status.setText("Позиция удалена из заказа № " + order.getOrderId());
            loadOrders();
            selectOrder(order.getOrderId());
        } catch (SQLException e) {
            status.setText("Ошибка удаления позиции: " + e.getMessage());
        }
    }

    @FXML
    private void deleteOrder() {
        if (!canManage()) { showDenied(); return; }
        Order order = ordersTable.getSelectionModel().getSelectedItem();
        if (order == null) {
            status.setText("Сначала выберите заказ в списке слева");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Удалить заказ № " + order.getNumberLabel() + " вместе со всеми позициями?",
                ButtonType.OK, ButtonType.CANCEL);
        confirm.setHeaderText(null);
        confirm.setTitle("Удаление заказа");
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isEmpty() || result.get() != ButtonType.OK) {
            status.setText("Удаление заказа отменено");
            return;
        }

        try {
            orderRepository.deleteOrder(order.getOrderId());
            status.setText("Заказ № " + order.getNumberLabel() + " удалён");
            loadOrders();
        } catch (SQLException e) {
            status.setText("Ошибка удаления заказа: " + e.getMessage());
        }
    }

    @FXML
    private void editDate() {
        if (!canEditOrder) {
            status.setText("Изменение даты доступно только администратору");
            return;
        }
        Order order = ordersTable.getSelectionModel().getSelectedItem();
        if (order == null) {
            status.setText("Сначала выберите заказ в списке слева");
            return;
        }

        DatePicker datePicker = new DatePicker();
        datePicker.setValue(order.getOrderDate() == null ? null : order.getOrderDate().toLocalDate());
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Изменить дату заказа");
        dialog.setHeaderText("Заказ № " + order.getOrderId());
        dialog.getDialogPane().setContent(datePicker);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isEmpty() || result.get() != ButtonType.OK) {
            status.setText("Изменение даты отменено");
            return;
        }
        if (datePicker.getValue() == null) {
            status.setText("Дата не выбрана");
            return;
        }
        try {
            LocalDateTime time = order.getOrderDate() == null
                    ? datePicker.getValue().atStartOfDay()
                    : datePicker.getValue().atTime(order.getOrderDate().toLocalTime());
            orderRepository.updateDate(order.getOrderId(), java.sql.Timestamp.valueOf(time));
            status.setText("Дата заказа № " + order.getOrderId() + " изменена");
            loadOrders();
            selectOrder(order.getOrderId());
        } catch (SQLException e) {
            status.setText("Ошибка изменения даты: " + e.getMessage());
        }
    }

    private boolean canManage() {
        User user = Service.getInstance().getCurrentUser();
        return user != null && (user.isManager() || user.isAdmin());
    }

    private void showDenied() {
        User user = Service.getInstance().getCurrentUser();
        status.setText("Недостаточно прав. Текущая роль: " + (user == null ? "Гость" : user.getRole()));
    }

    private void loadOrders() {
        try {
            List<Order> orders = orderRepository.findAll();
            ObservableList<Order> data = FXCollections.observableArrayList(orders);
            ordersTable.setItems(data);
            if (!data.isEmpty()) {
                ordersTable.getSelectionModel().selectFirst();
            } else {
                itemsTable.getItems().clear();
                orderTotal.setText("0,00 ₽");
                status.setText("Заказов пока нет. Создайте новый заказ.");
            }
        } catch (SQLException e) {
            status.setText("Ошибка базы данных: " + e.getMessage());
        }
    }

    private void selectOrder(int orderId) {
        for (Order order : ordersTable.getItems()) {
            if (order.getOrderId() == orderId) {
                ordersTable.getSelectionModel().select(order);
                break;
            }
        }
        loadItems(orderId);
    }

    private void loadItems(int orderId) {
        try {
            List<OrderItem> items = orderRepository.findItems(orderId);
            itemsTable.setItems(FXCollections.observableArrayList(items));
            BigDecimal total = BigDecimal.ZERO;
            for (OrderItem item : items) {
                total = total.add(item.getLineTotal());
            }
            orderTotal.setText(formatMoney(total));
        } catch (SQLException e) {
            status.setText("Ошибка загрузки позиций: " + e.getMessage());
        }
    }

    private void setupOrdersTable() {
        TableColumn<Order, Number> idCol = new TableColumn<>("№");
        idCol.setPrefWidth(70);
        idCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getOrderId()));

        TableColumn<Order, String> dateCol = new TableColumn<>("Дата");
        dateCol.setPrefWidth(140);
        dateCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getFormattedDate()));

        TableColumn<Order, String> clientCol = new TableColumn<>("Клиент");
        clientCol.setPrefWidth(170);
        clientCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getClientFullName()));

        TableColumn<Order, Number> countCol = new TableColumn<>("Позиций");
        countCol.setPrefWidth(90);
        countCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getItemCount()));

        TableColumn<Order, String> totalCol = new TableColumn<>("Сумма");
        totalCol.setPrefWidth(110);
        totalCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(formatMoney(c.getValue().getTotalAmount())));

        ordersTable.getColumns().setAll(idCol, dateCol, clientCol, countCol, totalCol);
        ordersTable.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            if (selected != null) {
                loadItems(selected.getOrderId());
            } else {
                itemsTable.getItems().clear();
                orderTotal.setText("0,00 ₽");
            }
        });
    }

    private void setupItemsTable() {
        TableColumn<OrderItem, String> nameCol = new TableColumn<>("Товар");
        nameCol.setPrefWidth(220);
        nameCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getProductName()));

        TableColumn<OrderItem, String> sizeCol = new TableColumn<>("Размер");
        sizeCol.setPrefWidth(70);
        sizeCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getSizeValue()));

        TableColumn<OrderItem, String> priceCol = new TableColumn<>("Цена");
        priceCol.setPrefWidth(90);
        priceCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(formatMoney(c.getValue().getUnitPrice())));

        TableColumn<OrderItem, Number> qtyCol = new TableColumn<>("Кол-во");
        qtyCol.setPrefWidth(70);
        qtyCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getQuantity()));

        TableColumn<OrderItem, String> sumCol = new TableColumn<>("Сумма");
        sumCol.setPrefWidth(90);
        sumCol.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(formatMoney(c.getValue().getLineTotal())));

        itemsTable.getColumns().setAll(nameCol, sizeCol, priceCol, qtyCol, sumCol);
    }

    private String formatMoney(BigDecimal value) {
        BigDecimal safe = value == null ? BigDecimal.ZERO : value;
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(new Locale("ru", "RU"));
        symbols.setDecimalSeparator(',');
        symbols.setGroupingSeparator(' ');
        DecimalFormat format = new DecimalFormat("#,##0.00", symbols);
        format.setGroupingUsed(true);
        return format.format(safe.setScale(2, RoundingMode.HALF_UP)) + " ₽";
    }
}
