module org.example.demo {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.postgresql.jdbc;

    exports org.example.demo;
    exports org.example.demo.DB;
    exports org.example.demo.Repository;

    opens org.example.demo.ui to javafx.fxml;
}
