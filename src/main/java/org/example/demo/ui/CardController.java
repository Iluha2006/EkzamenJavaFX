package org.example.demo.ui;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Text;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.demo.Product;
import org.example.demo.Service;


import java.io.File;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;



public class CardController {



    @FXML
    public Label finalPriceDiscount;

    @FXML
    private HBox root;
    @FXML
    private StackPane imageBox;
    @FXML
    private ImageView image;
    @FXML
    private Label name;
    @FXML
    private Label manufacturer;
    @FXML
    private Label category;
    @FXML
    private Label composition;
    @FXML
    private Label quantity;
    @FXML
    private Text price;


    private Product product;

    public void setProduct(Product product) {
        this.product = product;

        loadProductImage(product);
        name.setText(product.getProductName());
        manufacturer.setText(product.getManufacturerName());
        category.setText(product.getCategoryName());
        composition.setText("Состав: " + product.getComposition());
        quantity.setText("Количество: " + product.getTotalQuantity());
        price.setText(String.valueOf(product.getPrice()));
        setDiscountAndPrice(product);
        highlightScarce(product.getTotalQuantity() < 3);

    }

    @FXML
    private void openDetails(MouseEvent event) {
        if (product == null) {
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/demo/Detail.fxml"));
            Parent rootNode = loader.load();
            DetailController controller = loader.getController();
            controller.setProductId(product.getProductId());

            Stage stage = new Stage();
            stage.setTitle("Карточка товара");
            stage.initModality(Modality.WINDOW_MODAL);
            Stage owner = Service.getInstance().getPrimaryStage();
            if (owner != null) {
                stage.initOwner(owner);
            }
            Scene scene = new Scene(rootNode);
            java.net.URL css = getClass().getResource("/org/example/demo/style.css");
            if (css != null) {
                scene.getStylesheets().add(css.toExternalForm());
            }
            stage.setScene(scene);
            stage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
            Service.getInstance().showAlert("Ошибка", "Не удалось открыть карточку товара: " + e.getMessage(),
                    javafx.scene.control.Alert.AlertType.ERROR);
        }
    }

    private void highlightScarce(boolean scarce) {
        if (root == null) {
            return;
        }
        if (scarce) {
            root.setStyle("-fx-background-color: #ff8080;");
        } else {
            root.setStyle("");
        }
    }
    private void setDiscountAndPrice(Product product) {
        int discount = product.getDiscount();
        double finalPrice = product.calculateTotalPrice();



        if (discount > 0) {

            price.setStyle("-fx-strikethrough: true;");
            finalPriceDiscount.setText( String.format("%.2f руб.", finalPrice));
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
            Image images = null;

            if (imagePath != null && !imagePath.isBlank()) {
                File file = new File(imagePath);
                if (file.exists()) {
                    // toURI() сам кодирует пробелы и кириллицу в пути
                    images = new Image(file.toURI().toString(), 120, 120, true, true);
                } else {
                    // запасной вариант: в БД только имя файла — ищем в ресурсах
                    InputStream stream = getClass()
                            .getResourceAsStream("/org/example/demo/images/" + imagePath);
                    if (stream != null) {
                        images = new Image(stream, 120, 120, true, true);
                    }
                }
            }

            if (images != null && !images.isError()) {
                image.setImage(images);
            } else {
                image.setImage(loadNoPhoto());
            }
        } catch (Exception e) {
            e.printStackTrace();
            image.setImage(loadNoPhoto());
        }
    }

    private Image loadNoPhoto() {
        InputStream stream = getClass()
                .getResourceAsStream("/org/example/demo/images/no-photo.png");
        return stream != null ? new Image(stream) : null;
    }






}