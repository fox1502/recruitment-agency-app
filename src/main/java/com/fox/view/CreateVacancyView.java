package com.fox.view;

import com.fox.model.Recruiter;
import com.fox.model.Vacancy;
import com.fox.service.VacancyService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Screen;
import javafx.stage.Stage;

public class CreateVacancyView {

    private final VacancyService vacancyService = new VacancyService();

    public void show(Stage stage, Recruiter recruiterUser) {
        // Основний контейнер для темного фону
        StackPane rootWrapper = new StackPane();
        rootWrapper.setStyle("-fx-background-color: #2b1212;");

        // Картка форми
        VBox formCard = new VBox(15);
        formCard.setPadding(new Insets(30, 40, 30, 40));
        formCard.setStyle("-fx-background-color: #f2ebd9; -fx-background-radius: 25px;");
        formCard.setAlignment(Pos.TOP_LEFT);

        Label headerLabel = new Label("➕ Публікація нової вакансії");
        headerLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #2b1212;");
        formCard.getChildren().add(headerLabel);

        // Поля форми
        TextField titleField = new TextField();
        setupInputStyle(titleField, "Наприклад: Junior Java Developer");

        TextField formatField = new TextField();
        setupInputStyle(formatField, "Remote / Office / Hybrid");

        TextArea infoField = createTextAreaStyle("Коротка інформація про проект...");
        if (recruiterUser.getCompanyDescription() != null) infoField.setText(recruiterUser.getCompanyDescription());

        TextArea responsibilitiesField = createTextAreaStyle("Обов'язки: Що потрібно буде робити...");
        TextArea requirementsField = createTextAreaStyle("Вимоги: Скіли, технології (java, sql, git...)");

        formCard.getChildren().addAll(
              createLabel("Назва вакансії:"), titleField,
              createLabel("Формат роботи:"), formatField,
              createLabel("Про компанію / проект:"), infoField,
              createLabel("Обов'язки кандидата:"), responsibilitiesField,
              createLabel("Вимоги до знань:"), requirementsField
        );

        // Футер з кнопками
        Label statusLabel = new Label();
        HBox buttonsRow = new HBox(15);
        buttonsRow.setAlignment(Pos.CENTER_RIGHT);

        Button cancelButton = new Button("Скасувати");
        cancelButton.setStyle("-fx-background-color: transparent; -fx-text-fill: #2b1212; -fx-border-color: #2b1212; -fx-border-radius: 6px; -fx-padding: 8 16;");
        cancelButton.setOnAction(e -> new RecruiterMenu().show(stage, recruiterUser));

        Button publishButton = new Button("🚀 Опублікувати");
        publishButton.setStyle("-fx-background-color: #2b1212; -fx-text-fill: #f2ebd9; -fx-font-weight: bold; -fx-background-radius: 6px; -fx-padding: 8 20;");

        publishButton.setOnAction(e -> {
            if (titleField.getText().trim().isEmpty()) {
                statusLabel.setText("Заповніть назву вакансії!");
                statusLabel.setStyle("-fx-text-fill: #ff4444;");
                return;
            }
            try {
                Vacancy vacancy = new Vacancy();
                vacancy.setTitle(titleField.getText().trim());
                vacancy.setWorkFormat(formatField.getText().trim());
                vacancy.setCompanyInfo(infoField.getText().trim());
                vacancy.setResponsibilities(responsibilitiesField.getText().trim());
                vacancy.setRequirements(requirementsField.getText().trim());
                vacancy.setRecruiterId(recruiterUser.getRecruiterId().intValue());

                vacancyService.save(vacancy);
                new RecruiterMenu().show(stage, recruiterUser);
            } catch (Exception ex) {
                statusLabel.setText("Помилка!");
                ex.printStackTrace();
            }
        });

        buttonsRow.getChildren().addAll(cancelButton, publishButton);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox footer = new HBox(statusLabel, spacer, buttonsRow);
        footer.setAlignment(Pos.CENTER_LEFT);
        formCard.getChildren().add(footer);

        // ScrollPane для центрування та прокрутки
        ScrollPane scrollPane = new ScrollPane(formCard);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: #2b1212;");
        scrollPane.setMaxWidth(800); // Обмеження ширини картки
        scrollPane.setMaxHeight(800); // Обмеження висоти картки

        // Ось це змушує ScrollPane бути по центру StackPane
        // 1. Спочатку додаємо компоненти в rootWrapper
        StackPane.setAlignment(scrollPane, Pos.CENTER);
        rootWrapper.getChildren().add(scrollPane);

        // 2. Створюємо сцену
        Scene scene = new Scene(rootWrapper);
        stage.setScene(scene);
        stage.setTitle("Створення вакансії");

        // 3. СПОЧАТКУ показуємо вікно (це критично!)
        stage.show();

        // 4. ТІЛЬКИ ПІСЛЯ show() задаємо розміри на весь екран
        // Використовуємо VisualBounds (це виключає панель завдань)
        Rectangle2D bounds = Screen.getPrimary().getVisualBounds();
        stage.setX(bounds.getMinX());
        stage.setY(bounds.getMinY());
        stage.setWidth(bounds.getWidth());
        stage.setHeight(bounds.getHeight());

        // 5. ПРИБЕРІТЬ рядок stage.setMaximized(true);
        // Якщо ви самі задаєте ширину/висоту через bounds, максимізація не потрібна.
    }

    private Label createLabel(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-font-weight: bold; -fx-text-fill: #2b1212; -fx-font-size: 13px;");
        return l;
    }

    private void setupInputStyle(TextField field, String prompt) {
        field.setPromptText(prompt);
        field.setStyle("-fx-background-color: #fcf9f2; -fx-border-color: #2b1212; -fx-border-radius: 6px; -fx-padding: 8;");
    }

    private TextArea createTextAreaStyle(String prompt) {
        TextArea area = new TextArea();
        area.setPromptText(prompt);
        area.setPrefHeight(100);
        area.setWrapText(true);
        area.setStyle("-fx-control-inner-background: #fcf9f2; -fx-border-color: #2b1212; -fx-border-radius: 8px;");
        return area;
    }
}