package ru.kafpin10.lab_6kursovic;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import ru.kafpin10.lab_6kursovic.util.DatabaseManager;

import java.net.URL;

public class MainApplication extends Application {

    private static final String RESOURCE_PREFIX = "/ru/kafpin10/lab_6kursovic/";

    @Override
    public void start(Stage stage) throws Exception {
        DatabaseManager.init();

        URL url = MainApplication.class.getResource("/ru/kafpin10/lab_6kursovic/login_view.fxml");
        if (url == null) {
            System.err.println("Файл не найден: /ru/kafpin10/lab_6kursovic/login_view.fxml ");
            return;
        }
        FXMLLoader loader = new FXMLLoader(url);
        Scene scene = new Scene(loader.load(), 400, 300);

        var cssUrl = getClass().getResource(RESOURCE_PREFIX + "styles.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        stage.setTitle("Вход в систему");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}