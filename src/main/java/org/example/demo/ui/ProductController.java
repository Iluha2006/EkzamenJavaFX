package org.example.demo.ui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import org.example.demo.DB.DBHandler;
import org.example.demo.Handler.CategotyHandler;
import org.example.demo.Handler.SearchHandler;
import org.example.demo.Handler.SortHandler;
import org.example.demo.Product;
import org.example.demo.Repository.ProductRepository;
import org.example.demo.Service;
import org.example.demo.User;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Контроллер каталога товаров.
 */
public class ProductController {

    @FXML
    private Label status;
    @FXML
    private TextField searchField;
    @FXML
    private ComboBox<String> categoryBox;
    @FXML
    private ComboBox<String> sortBox;
    @FXML
    private ListView<Node> cards;
    @FXML
    private Label fio;
    @FXML
    private Label role;
    @FXML
    private Button ordersButton;

    private ProductRepository productRepository;
    private CategotyHandler categoryHandler;
    private SortHandler sortHandler;
    private final SearchHandler searchHandler = new SearchHandler();
    private final List<Product> allProducts = new ArrayList<>();
    private boolean ready;

    public void initialize() {
        User user = Service.getInstance().getCurrentUser();
        if (user == null) {
            user = User.guest();
        }
        fio.setText(user.getFullName());
        role.setText(user.getRole());
        applyRoleAccess(user);

        productRepository = new ProductRepository(new DBHandler());
        categoryHandler = new CategotyHandler(productRepository);
        sortHandler = new SortHandler(Service.getInstance());
        sortHandler.setupSorting(sortBox);

        ready = false;
        searchField.textProperty().addListener((obs, o, n) -> {
            if (ready) refresh();
        });
        categoryBox.setOnAction(event -> {
            if (ready) refresh();
        });
        sortBox.setOnAction(event -> {
            if (ready) refresh();
        });

        loadProducts();
        setupCategories();
        ready = true;
        refresh();
    }

    private void applyRoleAccess(User user) {
        boolean canSeeOrders = user.isManager() || user.isAdmin();
        ordersButton.setVisible(canSeeOrders);
        ordersButton.setManaged(canSeeOrders);
    }

    @FXML
    void Orders(ActionEvent event) {
        User user = Service.getInstance().getCurrentUser();
        if (user == null || (!user.isManager() && !user.isAdmin())) {
            Service.getInstance().showAlert("Доступ запрещён",
                    "Раздел заказов доступен менеджеру и администратору.",
                    javafx.scene.control.Alert.AlertType.WARNING);
            return;
        }
        Service.getInstance().changeScene("Orders.fxml", "Заказы");
    }

    @FXML
    void Logout(ActionEvent event) {
        Service service = Service.getInstance();
        service.setCurrentUser(User.guest());
        service.changeScene("Auth.fxml", "Магазин");
    }

    private void loadProducts() {
        try {
            allProducts.clear();
            allProducts.addAll(productRepository.findAll());
        } catch (SQLException e) {
            status.setText("Ошибка базы данных: " + e.getMessage());
        }
    }

    private void setupCategories() {
        categoryBox.getItems().clear();
        categoryBox.getItems().add("Все категории");
        allProducts.stream()
                .map(Product::getCategoryName)
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .forEach(categoryBox.getItems()::add);
        categoryBox.getSelectionModel().selectFirst();
    }

    private void refresh() {
        List<Product> view = new ArrayList<>(allProducts);
        view = new ArrayList<>(searchHandler.search(view, searchField.getText()));
        view = new ArrayList<>(categoryHandler.filterByCategory(view, categoryBox.getValue()));
        sortHandler.sortProducts(view, sortBox);
        updateListView(view);
    }

    private void updateListView(List<Product> products) {
        cards.getItems().clear();
        for (Product p : products) {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/org/example/demo/Card.fxml"));
            Node root;
            try {
                root = fxmlLoader.load();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            CardController controller = fxmlLoader.getController();
            controller.setProduct(p);
            cards.getItems().add(root);
        }
    }
}
