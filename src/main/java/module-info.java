module ru.kafpin10.lab_6kursovic {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens ru.kafpin10.lab_6kursovic to javafx.fxml;
    exports ru.kafpin10.lab_6kursovic;
    exports ru.kafpin10.lab_6kursovic.service;
    opens ru.kafpin10.lab_6kursovic.service to javafx.fxml;
}