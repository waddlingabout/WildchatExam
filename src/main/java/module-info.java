module guichat {
    requires javafx.controls;
    requires javafx.graphics;
    requires javafx.fxml;
    requires socket.io.client;
    requires engine.io.client;
    requires org.controlsfx.controls;
    requires java.sql;
    requires org.reflections;
    requires org.slf4j;

    opens guichat;
    opens controllers;
    opens communication;
}