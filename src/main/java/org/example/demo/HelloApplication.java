package org.example.demo;

import javafx.application.Application;
import javafx.stage.Stage;

public class HelloApplication extends Application {

    @Override
    public void start(Stage stage) {
        Service.getInstance().setPrimaryStage(stage);
        Service.getInstance().changeScene("Auth.fxml", "Магазин обуви");
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
