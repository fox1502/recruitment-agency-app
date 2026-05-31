package com.fox.view;

import com.fox.enums.Role;
import com.fox.model.Candidate;
import com.fox.model.Recruiter;
import com.fox.service.CandidateService;
import com.fox.service.RecruiterService;
import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import java.util.Objects;

public class LoginView {

    public void show(Stage stage) {

        HBox root = new HBox();
        VBox formBox = new VBox(25);
        formBox.setPadding(new Insets(20, 40, 40, 40));
        formBox.setAlignment(Pos.CENTER);
        formBox.setStyle("-fx-background-color: #2D1414;");
        formBox.prefWidthProperty().bind(root.widthProperty().multiply(0.35));
        formBox.setMinWidth(350);

        // Кнопка Назад
        Button backButton = new Button("<- Back");
        backButton.setStyle("-fx-background-color: transparent; -fx-text-fill: #D3D3D3; -fx-cursor: hand; -fx-font-size: 14px;");
        // ПЕРЕХІД: просто встановлюємо нову сцену (MainMenu)
        backButton.setOnAction(e -> new MainMenu().show(stage));

        HBox backButtonContainer = new HBox(backButton);
        backButtonContainer.setAlignment(Pos.TOP_LEFT);
        VBox.setMargin(backButtonContainer, new Insets(0, 0, 20, -20));

        Label titleLabel = new Label("Login");
        titleLabel.setTextFill(Color.WHITE);
        titleLabel.setUnderline(true);
        titleLabel.fontProperty().bind(Bindings.createObjectBinding(() -> {
            double size = Math.min(formBox.getWidth() * 0.12, 50); // Math.clamp для старших версій Java
            return Font.font("System", FontWeight.NORMAL, FontPosture.ITALIC, size);
        }, formBox.widthProperty()));

        TextField emailField = createStyledField("email", formBox);
        PasswordField passwordField = new PasswordField();
        setupFieldStyle(passwordField, "password", formBox);
        Label resultLabel = new Label();
        resultLabel.setTextFill(Color.web("#ff4444"));

        Button loginButton = new Button("Login");
        loginButton.setStyle("-fx-background-color: #D3D3D3; -fx-background-radius: 0; -fx-text-fill: black; -fx-cursor: hand; -fx-font-weight: bold;");
        loginButton.prefWidthProperty().bind(formBox.widthProperty().multiply(0.65));
        loginButton.setPrefHeight(45);

        loginButton.setOnAction(e -> {
            resultLabel.setText("");
            String email = emailField.getText().trim();
            String password = passwordField.getText();

            if (email.isEmpty() || password.isEmpty()) {
                resultLabel.setText("Заповніть всі поля!");
                return;
            }

            CandidateService candidateService = new CandidateService();
            RecruiterService recruiterService = new RecruiterService();

            Candidate candidate = candidateService.findByEmail(email, password);
            if (candidate != null) {
                if (candidate.getRole() == Role.CANDIDATE) new CandidateMenu().show(stage, candidate);
                else if (candidate.getRole() == Role.ADMIN) new AdminDashboard().show(stage);
                else if (candidate.getRole() == Role.COMPANY) new CompanyMenu().show(stage);

                return;
            }

            Recruiter recruiter = recruiterService.findByEmail(email, password);
            if (recruiter != null) {
                new RecruiterMenu().show(stage, recruiter);
                return;
            }

            resultLabel.setText("Невірний email або пароль");
        });

        formBox.getChildren().addAll(backButtonContainer, titleLabel, emailField, passwordField, loginButton, resultLabel);

        StackPane imagePane = new StackPane();
        HBox.setHgrow(imagePane, Priority.ALWAYS);
        try {
            Image img = new Image(Objects.requireNonNull(getClass().getResource("/images/bg2.jpg")).toExternalForm());
            imagePane.setBackground(new Background(new BackgroundImage(img, BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER, new BackgroundSize(100, 100, true, true, false, true))));
        } catch (Exception e) {
            imagePane.setStyle("-fx-background-color: #1A1A1A;");
        }

        root.getChildren().addAll(formBox, imagePane);

        // Встановлюємо нову сцену в існуючий stage
        Scene scene = new Scene(root, stage.getWidth() > 0 ? stage.getWidth() : 1280, stage.getHeight() > 0 ? stage.getHeight() : 720);
        stage.setScene(scene);
        stage.initStyle(javafx.stage.StageStyle.UNDECORATED);
        stage.setMaximized(true);
        stage.show();
    }

    private TextField createStyledField(String prompt, Region parent) {
        TextField field = new TextField();
        setupFieldStyle(field, prompt, parent);
        return field;
    }

    private void setupFieldStyle(Control control, String prompt, Region parent) {
        if (control instanceof TextField) ((TextField) control).setPromptText(prompt);
        control.prefWidthProperty().bind(parent.widthProperty().multiply(0.65));
        control.setMaxWidth(400);
        control.setPrefHeight(40);
        control.setStyle("-fx-background-color: #D3D3D3; -fx-background-radius: 0; -fx-prompt-text-fill: #666666; -fx-text-fill: black;");
    }
}