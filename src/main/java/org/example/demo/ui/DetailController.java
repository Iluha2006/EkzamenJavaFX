package org.example.demo.ui;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import org.example.demo.DB.DBHandler;
import org.example.demo.Product;
import org.example.demo.Repository.OrderRepository;
import org.example.demo.Repository.ProductRepository;
import org.example.demo.Service;
import org.example.demo.StockItem;
import org.example.demo.User;

import java.io.File;
import java.io.InputStream;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/**
 * Контроллер окна карточки товара.
 * Авторизованный пользователь может добавить товар в заказ.
 */
public class DetailController {

    @FXML
    private ImageView image;
    @FXML
    private Label name;
    @FXML
    private Label manufacturer;
    @FXML
    private Label category;
    @FXML
    private Label description;
    @FXML
    private Label composition;
    @FXML
    private Label sizes;
    @FXML
    private Label quantity;
    @FXML
    private Text price;
    @FXML
    private Label finalPriceDiscount;
    @FXML
    private ComboBox<StockItem> sizeBox;
    @FXML
    private Spinner<Integer> quantitySpinner;
    @FXML
    private Label availableLabel;
    @FXML
    private Label status;
    @FXML
    private Button addToOrderButton;
    @FXML
    private Button closeButton;

    private Product product;
    private ProductRepository productRepository;
    private OrderRepository orderRepository;

    public void initialize() {
        DBHandler dbHandler = new DBHandler();
        productRepository = new ProductRepository(dbHandler);
        orderRepository = new OrderRepository(dbHandler);

        quantitySpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 1, 1));
        quantitySpinner.setDisable(true);
        sizeBox.setOnAction(e -> onSizeSelected());

        applyRoleAccess();
    }

    private void applyRoleAccess() {
        User user = Service.getInstance().getCurrentUser();
        boolean authorized = user != null && user.isAuthorized();
        addToOrderButton.setVisible(authorized);
        addToOrderButton.setManaged(authorized);
        if (!authorized) {
            status.setText("Добавление в заказ доступно только авторизованному пользователю.");
        }
    }

    public void setProductId(int productId) {
        try {
            this.product = productRepository.findById(productId);
            if (product == null) {
                status.setText("Товар не найден.");
                return;
            }
            fillProduct();
            loadStockItems(productId);
        } catch (SQLException e) {
            status.setText("Ошибка загрузки товара: " + e.getMessage());
        }
    }

    private void fillProduct() {
        loadProductImage(product);
        name.setText(nullToDash(product.getProductName()));
        manufacturer.setText("Производитель: " + nullToDash(product.getManufacturerName()));
        category.setText("Категория: " + nullToDash(product.getCategoryName()) + " / " + nullToDash(product.getSubcategoryName()));
        description.setText("Описание: " + nullToDash(product.getDescription()));
        composition.setText("Состав: " + nullToDash(product.getComposition()));
        sizes.setText("Доступные размеры: " + (product.getAvailableSizes() == null || product.getAvailableSizes().isBlank() ? "—" : product.getAvailableSizes()));
        quantity.setText("На складе всего: " + product.getTotalQuantity() + " шт.");
        price.setText(String.valueOf(product.getPrice()));
        setDiscountAndPrice(product);
    }

    private void loadStockItems(int productId) throws SQLException {
        List<StockItem> items = productRepository.findStockItemsByProductId(productId);
        sizeBox.setItems(FXCollections.observableArrayList(items));
        if (items.isEmpty()) {
            availableLabel.setText("Нет в наличии");
            quantitySpinner.setDisable(true);
            addToOrderButton.setDisable(true);
            status.setText("Товара нет в наличии.");
        } else {
            sizeBox.getSelectionModel().selectFirst();
            onSizeSelected();
        }
    }

    private void onSizeSelected() {
        StockItem selected = sizeBox.getValue();
        if (selected == null) {
            quantitySpinner.setDisable(true);
            addToOrderButton.setDisable(true);
            availableLabel.setText("Размер не выбран");
            return;
        }
        int max = Math.max(1, selected.getAvailableQuantity());
        quantitySpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, max, 1));
        quantitySpinner.setDisable(false);
        addToOrderButton.setDisable(false);
        availableLabel.setText("В наличии для размера " + selected.getSizeValue() + ": " + selected.getAvailableQuantity() + " шт.");
    }

    @FXML
    private void addToOrder() {
        User user = Service.getInstance().getCurrentUser();
        if (user == null || !user.isAuthorized()) {
            Service.getInstance().showAlert("Доступ запрещён",
                    "Добавлять товар в заказ может только авторизованный пользователь.",
                    Alert.AlertType.WARNING);
            return;
        }

        StockItem selected = sizeBox.getValue();
        if (selected == null || product == null) {
            status.setText("Выберите размер.");
            return;
        }

        int qty = quantitySpinner.getValue() == null ? 0 : quantitySpinner.getValue();
        if (qty <= 0 || qty > selected.getAvailableQuantity()) {
            status.setText("Нельзя выбрать больше, чем есть на складе (" + selected.getAvailableQuantity() + " шт.).");
            return;
        }

        try {
            int orderId = orderRepository.findOrCreateOpenOrderForUser(user.getUserId());
            BigDecimal unitPrice = selected.getPrice() != null ? selected.getPrice() : BigDecimal.valueOf(product.getPrice());
            orderRepository.addItem(orderId, selected.getStockItemId(), qty, unitPrice);
            status.setText("Товар добавлен в заказ № " + orderId + ".");
            Service.getInstance().showAlert("Успех", "Товар добавлен в заказ № " + orderId + ".", Alert.AlertType.INFORMATION);
        } catch (Exception e) {
            String message = e.getMessage();
            status.setText("Ошибка добавления в заказ: " + (message == null || message.isBlank() ? e.getClass().getSimpleName() : message));
        }
    }

    @FXML
    private void close() {
        Stage stage = (Stage) closeButton.getScene().getWindow();
        stage.close();
    }

    private void setDiscountAndPrice(Product product) {
        int discount = product.getDiscount();
        double finalPrice = product.calculateTotalPrice();
        if (discount > 0) {
            price.setStyle("-fx-strikethrough: true;");
            finalPriceDiscount.setText(String.format("%.2f руб.", finalPrice));
            finalPriceDiscount.setVisible(true);
            finalPriceDiscount.setManaged(true);
        } else {
            price.setStyle("");
            finalPriceDiscount.setText("");
            finalPriceDiscount.setVisible(false);
            finalPriceDiscount.setManaged(false);
        }
    }

    private void loadProductImage(Product product) {
        String imagePath = product.getImageName();
        try {
            Image img = null;
            if (imagePath != null && !imagePath.isBlank()) {
                File file = new File(imagePath);
                if (file.exists()) {
                    img = new Image(file.toURI().toString(), 260, 260, true, true);
                } else {
                    InputStream stream = getClass().getResourceAsStream("/org/example/demo/images/" + imagePath);
                    if (stream != null) {
                        img = new Image(stream, 260, 260, true, true);
                    }
                }
            }
            image.setImage((img != null && !img.isError()) ? img : loadNoPhoto());
        } catch (Exception e) {
            image.setImage(loadNoPhoto());
        }
    }

    private Image loadNoPhoto() {
        try (InputStream stream = getClass().getResourceAsStream("/org/example/demo/images/picture.png")) {
            if (stream == null) {
                return null;
            }
            return new Image(stream, 260, 260, true, true);
        } catch (Exception e) {
            return null;
        }
    }

    private String nullToDash(String value) {
        return value == null || value.isBlank() ? "—" : value;
    }
}
