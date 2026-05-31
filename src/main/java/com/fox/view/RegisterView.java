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
import javafx.stage.Screen;
import javafx.stage.Stage;
import java.util.Objects;

public class RegisterView {

    public static void show(Stage stage) {

        // --- 1. ГОЛОВНИЙ КОРЕНЕВИЙ КОНТЕЙНЕР ---
        HBox root = new HBox();

        // --- 2. ЛІВА ПАНЕЛЬ (ФОРМА РЕЄСТРАЦІЇ) ---
        VBox formBox = new VBox(14);
        formBox.setPadding(new Insets(20, 40, 40, 40));
        formBox.setAlignment(Pos.CENTER);
        formBox.setStyle("-fx-background-color: #2D1414;");

        // Фіксуємо ширину форми 35% від ширини екрану
        formBox.prefWidthProperty().bind(root.widthProperty().multiply(0.35));
        formBox.setMinWidth(350);

        // Кнопка Back
        Button backButton = new Button("← Back");
        backButton.setStyle("-fx-background-color: transparent; -fx-text-fill: #D3D3D3; -fx-cursor: hand; -fx-font-size: 14px;");
        backButton.setOnAction(e -> new MainMenu().show(stage));

        HBox backButtonContainer = new HBox(backButton);
        backButtonContainer.setAlignment(Pos.TOP_LEFT);
        VBox.setMargin(backButtonContainer, new Insets(0, 0, 5, -20));

        // Заголовок Sign up
        Label titleLabel = new Label("Sign up");
        titleLabel.setTextFill(Color.WHITE);
        titleLabel.setUnderline(true);
        titleLabel.fontProperty().bind(Bindings.createObjectBinding(() -> {
            double size = formBox.getWidth() * 0.12;
            size = Math.clamp(size, 32, 50);
            return Font.font("System", FontWeight.NORMAL, FontPosture.ITALIC, size);
        }, formBox.widthProperty()));

        // Поля введення
        TextField firstNameField = createStyledTextField("firstname", formBox);
        TextField lastNameField = createStyledTextField("lastname", formBox);
        TextField companyField = createStyledTextField("company name", formBox);
        TextField locationField = createStyledTextField("location", formBox);

        companyField.setVisible(false);
        companyField.setManaged(false);
        locationField.setVisible(false);
        locationField.setManaged(false);

        PasswordField passwordField = new PasswordField();
        setupControlStyle(passwordField, "password", formBox);
        TextField emailField = createStyledTextField("email", formBox);
        TextField phoneField = createStyledTextField("phone", formBox);

        // --- ВИБІР РОЛІ ---
        ToggleGroup roleGroup = new ToggleGroup();
        RadioButton candidateRadio = new RadioButton("Кандидат");
        candidateRadio.setToggleGroup(roleGroup);
        candidateRadio.setSelected(true);
        candidateRadio.setStyle("-fx-text-fill: #D3D3D3; -fx-cursor: hand; -fx-font-weight: bold;");

        RadioButton recruiterRadio = new RadioButton("Рекрутер");
        recruiterRadio.setToggleGroup(roleGroup);
        recruiterRadio.setStyle("-fx-text-fill: #D3D3D3; -fx-cursor: hand; -fx-font-weight: bold;");

        HBox roleContainer = new HBox(25, candidateRadio, recruiterRadio);
        roleContainer.setAlignment(Pos.CENTER);
        roleContainer.prefWidthProperty().bind(formBox.widthProperty().multiply(0.65));

        candidateRadio.setOnAction(e -> {
            companyField.setVisible(false); companyField.setManaged(false);
            locationField.setVisible(false); locationField.setManaged(false);
        });

        recruiterRadio.setOnAction(e -> {
            companyField.setVisible(true); companyField.setManaged(true);
            locationField.setVisible(true); locationField.setManaged(true);
        });

        // Кнопка Register
        Button registerButton = new Button("Register");
        registerButton.setStyle("-fx-background-color: #D3D3D3; -fx-background-radius: 0; -fx-text-fill: black; -fx-cursor: hand; -fx-font-weight: bold;");
        registerButton.prefWidthProperty().bind(formBox.widthProperty().multiply(0.65));
        registerButton.setPrefHeight(45);

        Label resultLabel = new Label();
        resultLabel.setTextFill(Color.LIGHTGRAY);

        formBox.getChildren().addAll(
              backButtonContainer, titleLabel, firstNameField, lastNameField,
              companyField, locationField, passwordField, emailField, phoneField,
              roleContainer, registerButton, resultLabel
        );

        // --- 3. ПРАВА ПАНЕЛЬ (З КАРТИНКОЮ) ---
        StackPane imagePane = new StackPane();
        HBox.setHgrow(imagePane, Priority.ALWAYS); // Права панель забирає весь простір

        try {
            Image img = new Image(Objects.requireNonNull(
                  RegisterView.class.getResource("/images/bg1.jpg")).toExternalForm());

            BackgroundSize backgroundSize = new BackgroundSize(
                  BackgroundSize.AUTO, BackgroundSize.AUTO, false, false, true, true);

            BackgroundImage backgroundImage = new BackgroundImage(
                  img, BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT,
                  BackgroundPosition.CENTER, backgroundSize);

            imagePane.setBackground(new Background(backgroundImage));
        } catch (Exception e) {
            imagePane.setStyle("-fx-background-color: #1A1A1A;");
        }

        root.getChildren().addAll(formBox, imagePane);

        // --- 4. ПОВНОЕКРАННИЙ РЕЖИМ ---
        var bounds = Screen.getPrimary().getBounds();
        Scene scene = new Scene(root, bounds.getWidth(), bounds.getHeight());

        stage.setTitle("Recruitment Agency");
        stage.setScene(scene);
        stage.initStyle(javafx.stage.StageStyle.UNDECORATED); // Прибирає стандартну рамку вікна (з кнопками закриття)
        stage.setMaximized(true);                             // Розгортає вікно на весь простір
        stage.show();
    }

    private static TextField createStyledTextField(String prompt, Region parent) {
        TextField field = new TextField();
        setupControlStyle(field, prompt, parent);
        return field;
    }

    private static void setupControlStyle(Control control, String prompt, Region parent) {
        if (control instanceof TextField) ((TextField) control).setPromptText(prompt);
        control.prefWidthProperty().bind(parent.widthProperty().multiply(0.65));
        control.setMaxWidth(400);
        control.setPrefHeight(38);
        control.setStyle("-fx-background-color: #D3D3D3; -fx-background-radius: 0; -fx-prompt-text-fill: #666666; -fx-text-fill: black;");
    }
}