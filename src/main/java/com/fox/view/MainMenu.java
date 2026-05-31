package com.fox.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Screen;
import javafx.stage.Stage;
import java.util.Objects;
import javafx.scene.image.Image;

public class MainMenu {

    public void show(Stage stage) {
        // --- ЛІВА ПАНЕЛЬ ---
        BorderPane leftPanel = new BorderPane();
        leftPanel.setPrefWidth(380);
        leftPanel.setStyle("-fx-background-color: #2D1414;");
        leftPanel.setPadding(new Insets(40, 20, 40, 20));

        // Контент (заголовок та кнопки)
        VBox topContent = new VBox(5, createHeaderLabel("RECRUITMENT"), createLine(), createHeaderLabel("AGENCY"));
        topContent.setAlignment(Pos.TOP_CENTER);

        Button signUpButton = new Button("Sign up");
        Button loginButton = new Button("Login");
        Button exitButton = new Button("Exit");

        String textButtonStyle = "-fx-background-color: transparent; -fx-font-family: 'Times New Roman'; -fx-font-size: 36px; -fx-text-fill: #dcdcdc; -fx-cursor: hand;";
        signUpButton.setStyle(textButtonStyle);
        loginButton.setStyle(textButtonStyle);
        exitButton.setStyle(textButtonStyle);

        // Обробка подій: просто міняємо сцену, не створюючи нове вікно
        signUpButton.setOnAction(e -> new RegisterView().show(stage));
        loginButton.setOnAction(e -> new CandidateListView().show(stage));
        exitButton.setOnAction(e -> stage.close());

        VBox buttonsBox = new VBox(30, signUpButton, loginButton);
        buttonsBox.setAlignment(Pos.CENTER);

        leftPanel.setCenter(new VBox(40, topContent, buttonsBox));
        leftPanel.setBottom(exitButton);

        // --- ПРАВА ПАНЕЛЬ ---
        StackPane rightPanel = new StackPane();
        // Переконайтеся, що шлях правильний
        try {
            Image image = new Image(Objects.requireNonNull(getClass().getResource("/images/bg.png")).toExternalForm());
            rightPanel.setBackground(new Background(new BackgroundImage(image, BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER, new BackgroundSize(100, 100, true, true, false, true))));
        } catch (Exception e) { e.printStackTrace(); }

        BorderPane root = new BorderPane();
        root.setLeft(leftPanel);
        root.setCenter(rightPanel);

        // --- НАЛАШТУВАННЯ СЦЕНИ ---
        Scene scene = new Scene(root, stage.getWidth() > 0 ? stage.getWidth() : 1280, stage.getHeight() > 0 ? stage.getHeight() : 720);

        stage.setScene(scene);
        stage.initStyle(javafx.stage.StageStyle.UNDECORATED);
        Rectangle2D visualBounds = Screen.getPrimary().getVisualBounds();
        stage.setX(visualBounds.getMinX());
        stage.setY(visualBounds.getMinY());
        stage.setWidth(visualBounds.getWidth());
        stage.setHeight(visualBounds.getHeight());

        stage.show();

    }

    private Label createHeaderLabel(String text) {
        Label label = new Label(text);
        label.setFont(Font.font("Times New Roman", 38));
        label.setTextFill(Color.WHITE);
        return label;
    }

    private Region createLine() {
        Region line = new Region();
        line.setPrefHeight(1.5);
        line.setMaxWidth(300);
        line.setStyle("-fx-background-color: #ffffff;");
        return line;
    }
}