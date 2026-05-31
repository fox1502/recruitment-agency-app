package com.fox.view;

import com.fox.model.Recruiter;
import com.fox.model.Vacancy;
import com.fox.service.VacancyService;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.List;

public class VacancyView {

    private final VacancyService vacancyService = new VacancyService();

    public void show(Stage stage, Recruiter recruiterUser) {
        // Головний контейнер у фірмовому темному стилі
        VBox root = new VBox(20);
        root.setPadding(new Insets(30, 40, 30, 40));
        root.setStyle("-fx-background-color: #2b1212;");
        root.setAlignment(Pos.TOP_CENTER);

        // Заголовок вікна
        Label titleLabel = new Label("💼 Мої опубліковані вакансії");
        titleLabel.setStyle("-fx-text-fill: #f2ebd9; -fx-font-size: 22px; -fx-font-weight: bold;");

        Label companyLabel = new Label("Компанія: " + recruiterUser.getCompanyName());
        companyLabel.setStyle("-fx-text-fill: #d3d3d3; -fx-font-size: 14px; -fx-font-style: italic;");

        // Створення таблиці
        TableView<Vacancy> table = new TableView<>();
        table.setStyle("-fx-background-color: #f2ebd9; -fx-background-radius: 10px; -fx-padding: 5;");

        // Налаштування колонок
        TableColumn<Vacancy, String> titleCol = new TableColumn<>("Назва посади");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        titleCol.setPrefWidth(180);

        TableColumn<Vacancy, String> formatCol = new TableColumn<>("Формат роботи");
        formatCol.setCellValueFactory(new PropertyValueFactory<>("workFormat"));
        formatCol.setPrefWidth(130);

        TableColumn<Vacancy, String> reqCol = new TableColumn<>("Вимоги (Requirements)");
        reqCol.setCellValueFactory(new PropertyValueFactory<>("requirements"));
        reqCol.setPrefWidth(250);

        table.getColumns().addAll(titleCol, formatCol, reqCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        // 🚀 Звантаження даних з БД саме для цього рекрутера
        int currentRecruiterId = recruiterUser.getRecruiterId().intValue();
        List<Vacancy> myVacancies = vacancyService.getVacanciesByRecruiter(currentRecruiterId);
        table.setItems(FXCollections.observableArrayList(myVacancies));

        // Нижній рядок з кнопкою "Назад"
        HBox bottomRow = new HBox();
        bottomRow.setAlignment(Pos.CENTER_LEFT);

        Button backButton = new Button("< Назад до профілю");
        backButton.setStyle("-fx-background-color: transparent; -fx-text-fill: #f2ebd9; -fx-cursor: hand; -fx-font-size: 14px; -fx-border-color: #f2ebd9; -fx-border-radius: 5px; -fx-padding: 6 12 6 12;");
        backButton.setOnAction(e -> new RecruiterMenu().show(stage, recruiterUser));
        bottomRow.getChildren().add(backButton);

        VBox.setVgrow(table, Priority.ALWAYS);
        root.getChildren().addAll(titleLabel, companyLabel, table, bottomRow);

        // Створюємо сцену без жорстко заданих розмірів, щоб вона тягнулася за вікном
        Scene scene = new Scene(root);

        stage.setScene(scene);
        stage.setTitle("Перегляд вакансій - " + recruiterUser.getCompanyName());

// РОЗГОРНУТИ НА ВЕСЬ ЕКРАН
        stage.setMaximized(true);

// centerOnScreen() при Maximize не потрібен, тому що вікно і так займе всю площу
        stage.show();
    }
}
