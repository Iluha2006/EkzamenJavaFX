package org.example.demo.ui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import org.example.demo.DB.DBHandler;
import org.example.demo.Repository.UserRepository;
import org.example.demo.Service;
import org.example.demo.User;

import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;


public class AuthController implements Initializable {

    @FXML
    private TextField login;
    @FXML
    private Label error;


    private UserRepository userRepository;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        userRepository = new UserRepository(new DBHandler());
    }

    @FXML
    void Login(ActionEvent event) {
        String text = login.getText().trim();
        if (text.isEmpty()) {
            error.setText("Введите логин");
            return;
        }
        try {
            User user = userRepository.findByLogin(text);
            if (user == null) {
                error.setText("Пользователь с логином «" + text + "» не найден");
                return;
            }
            Service.getInstance().setCurrentUser(user);
            Service.getInstance().changeScene("List.fxml", "Каталог обуви");
        } catch (SQLException e) {
            error.setText("Ошибка базы данных: " + e.getMessage());
        }
    }


    @FXML
    void Guest(ActionEvent event) {
        Service.getInstance().setCurrentUser(User.guest());
        Service.getInstance().changeScene("List.fxml", "Каталог обуви");
    }
}
