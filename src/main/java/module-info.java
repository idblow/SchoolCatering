module ru.kr.schoolcatering {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires static lombok;
    requires org.slf4j;


    opens ru.kr.schoolcatering to javafx.fxml;
    exports ru.kr.schoolcatering;
    exports ru.kr.schoolcatering.model;
    opens ru.kr.schoolcatering.model to javafx.fxml;
    exports ru.kr.schoolcatering.controller;
    opens ru.kr.schoolcatering.controller to javafx.fxml;
    exports ru.kr.schoolcatering.tools;
    opens ru.kr.schoolcatering.tools to javafx.fxml;
}