module se233.project2 {
    requires javafx.controls;
    requires javafx.graphics;
    requires javafx.media;     // ถ้าใช้เสียง JavaFX
    requires java.logging;     // สำหรับ GameLogger
    requires javafx.fxml;
    requires java.desktop;

    exports se233.project2;
    exports se233.project2.controller;
    exports se233.project2.model;
    exports se233.project2.view;
    exports se233.project2.utils;
    exports se233.project2.model.exception;
}