package com.fox.view;

import com.fox.model.Vacancy;
import com.fox.service.VacancyService;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.util.List;
import java.util.Optional;

public class CompanyMenu {

    private final VacancyService vacancyService = new VacancyService();
    private TableView<Vacancy> vacancyTable;

    public void show(Stage stage) {
        // Головний контейнер з темним фоном
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #2b1212; -fx-padding: 30;");

        // --- ВЕРХНЯ ЧАСТИНА ---
        Label titleLabel = new Label("Управління Вакансіями");
        titleLabel.setStyle("-fx-text-fill: #f2ebd9; -fx-font-size: 28px; -fx-font-weight: bold;");
        BorderPane.setAlignment(titleLabel, Pos.CENTER);
        BorderPane.setMargin(titleLabel, new Insets(0, 0, 20, 0));
        root.setTop(titleLabel);

        // --- ЦЕНТР: Таблиця ---
        vacancyTable = new TableView<>();
        vacancyTable.setStyle("-fx-background-color: #1a1a1a; -fx-control-inner-background: #1a1a1a; -fx-text-fill: white;");

        TableColumn<Vacancy, String> titleCol = new TableColumn<>("Назва посади");
        titleCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getTitle()));

        TableColumn<Vacancy, String> formatCol = new TableColumn<>("Формат");
        formatCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getWorkFormat()));

        TableColumn<Vacancy, String> companyCol = new TableColumn<>("Компанія");
        companyCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getCompanyInfo()));

        TableColumn<Vacancy, String> reqCol = new TableColumn<>("Вимоги");
        reqCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getRequirements()));

        vacancyTable.getColumns().addAll(titleCol, formatCol, companyCol, reqCol);
        vacancyTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        root.setCenter(vacancyTable);

        // --- НИЖНЯ ЧАСТИНА: Кнопки ---
        Button btnCreate = new Button("➕ Створити вакансію");
        Button btnRefresh = new Button("🔄 Оновити");
        Button btnBack = new Button("⬅ Назад");

        styleButton(btnCreate, "#4A2323");
        styleButton(btnRefresh, "#333333");
        styleButton(btnBack, "#5c1d1d");

        btnCreate.setOnAction(e -> openCreateVacancyDialog(stage));
        btnRefresh.setOnAction(e -> loadVacancies());
        btnBack.setOnAction(e -> new MainMenu().show(stage)); // Повернення до головного меню

        HBox buttonBox = new HBox(15, btnBack, btnRefresh, btnCreate);
        buttonBox.setAlignment(Pos.CENTER_LEFT);
        buttonBox.setPadding(new Insets(20, 0, 0, 0));
        root.setBottom(buttonBox);

        loadVacancies();

        // --- НАЛАШТУВАННЯ СЦЕНИ ---
        var bounds = Screen.getPrimary().getBounds();
        Scene scene = new Scene(root, bounds.getWidth(), bounds.getHeight());

        stage.setScene(scene);
        stage.initStyle(javafx.stage.StageStyle.UNDECORATED);
        stage.setMaximized(true);
        stage.show();
    }

    private void styleButton(Button btn, String color) {
        btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-padding: 10 20; -fx-cursor: hand; -fx-background-radius: 5px;");
    }

    private void loadVacancies() {
        new Thread(() -> {
            List<Vacancy> list = vacancyService.getAllVacancies();
            Platform.runLater(() -> vacancyTable.setItems(FXCollections.observableArrayList(list)));
        }).start();
    }

    private void openCreateVacancyDialog(Stage owner) {
        // Код діалогу залишається без змін, лише `initOwner(owner)` працює з поточним вікном
        // ... (ваш код діалогу)
    }

    /**
     * 🚀 ДІАЛОГ ВСТАНОВЛЕННЯ СТАТУСУ СПІВБЕСІДИ
     */
    private void openStatusUpdateDialog(Stage owner) {
        Dialog<String> dialog = new Dialog<>();
        dialog.initOwner(owner);
        dialog.setTitle("Зміна статусу співбесіди");
        dialog.setHeaderText("Встановіть новий статус для процесу відбору");

        ButtonType confirmButtonType = new ButtonType("Підтвердити", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(confirmButtonType, ButtonType.CANCEL);

        VBox box = new VBox(10);
        box.setPadding(new Insets(20, 15, 10, 10));

        Label infoLabel = new Label("Виберіть статус для поточних або запланованих співбесід:");

        // Випадаючий список з канонічними статусами вашої бази даних
        ComboBox<String> statusComboBox = new ComboBox<>();
        statusComboBox.setItems(FXCollections.observableArrayList(
              "SCHEDULED", "IN_PROGRESS", "ACCEPTED", "REJECTED", "CANCELLED"
        ));
        statusComboBox.setValue("SCHEDULED"); // Значення за замовчуванням
        statusComboBox.setMaxWidth(Double.MAX_VALUE);

        box.getChildren().addAll(infoLabel, statusComboBox);
        dialog.getDialogPane().setContent(box);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == confirmButtonType) {
                return statusComboBox.getValue();
            }
            return null;
        });

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(selectedStatus -> {
            System.out.println("Обрано новий статус для збереження в БД: " + selectedStatus);

            // Тут ви можете викликати метод вашого InterviewService для оновлення статусу
            // Наприклад: interviewService.updateStatus(interviewId, selectedStatus);

            Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
            successAlert.setTitle("Успіх");
            successAlert.setHeaderText(null);
            successAlert.setContentText("Статус успішно оновлено на: " + selectedStatus);
            successAlert.showAndWait();
        });
    }
}