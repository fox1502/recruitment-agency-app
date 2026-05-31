package com.fox.view;

import com.fox.model.Candidate;
import com.fox.service.CandidateService;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class AdminDashboard {

    private final CandidateService service = new CandidateService();
    private final TableView<Candidate> table = new TableView<>();

    public void show(Stage stage) {
        table.getColumns().clear();

        VBox root = new VBox(25);
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.TOP_CENTER);
        root.setStyle("-fx-background-color: #2b1212;");

        Label title = new Label("Admin Panel: User Management");
        title.setStyle("-fx-text-fill: #f2ebd9; -fx-font-size: 32px; -fx-font-weight: bold;");

        // Стилізація таблиці для відповідності темній темі
        table.setPlaceholder(new Label("No users found"));
        table.setStyle("-fx-background-color: #1a1a1a; -fx-control-inner-background: #1a1a1a; -fx-text-fill: white; -fx-table-cell-border-color: #333333;");

        // Колонки
        TableColumn<Candidate, Long> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Candidate, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("firstname"));

        TableColumn<Candidate, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));

        TableColumn<Candidate, String> roleCol = new TableColumn<>("Role");
        roleCol.setCellValueFactory(new PropertyValueFactory<>("role"));

        table.getColumns().addAll(idCol, nameCol, emailCol, roleCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        VBox.setVgrow(table, Priority.ALWAYS);

        refreshTable();

        // Елементи керування
        ComboBox<String> roleBox = new ComboBox<>(FXCollections.observableArrayList("ADMIN", "RECRUITER", "COMPANY", "CANDIDATE"));
        roleBox.setPromptText("Select Role");
        roleBox.setPrefHeight(45);
        roleBox.setPrefWidth(200);

        Button updateRoleBtn = createStyledButton("Change Role", "#d4a24c", "black");
        Button deleteBtn = createStyledButton("Delete User", "#ff4444", "white");
        Button exitBtn = createStyledButton("Exit", "#e0e0e0", "black");

        // Обробники
        updateRoleBtn.setOnAction(e -> {
            Candidate selected = table.getSelectionModel().getSelectedItem();
            if (selected != null && roleBox.getValue() != null) {
                service.updateUserRole(selected.getId(), roleBox.getValue());
                refreshTable();
            }
        });

        exitBtn.setOnAction(e -> new MainMenu().show(stage)); // Плавне повернення

        HBox controls = new HBox(20, roleBox, updateRoleBtn, deleteBtn, exitBtn);
        controls.setAlignment(Pos.CENTER);

        root.getChildren().addAll(title, table, controls);

        // Повноекранне налаштування
        var bounds = Screen.getPrimary().getBounds();
        Scene scene = new Scene(root, bounds.getWidth(), bounds.getHeight());

        stage.setScene(scene);
        stage.initStyle(StageStyle.UNDECORATED);
        stage.setMaximized(true);
        stage.show();
    }

    private Button createStyledButton(String text, String bgColor, String textColor) {
        Button btn = new Button(text);
        btn.setPrefSize(150, 45);
        btn.setStyle("-fx-background-color: " + bgColor + "; -fx-text-fill: " + textColor + "; -fx-font-weight: bold; -fx-cursor: hand; -fx-background-radius: 5;");
        return btn;
    }

    private void refreshTable() {
        table.setItems(FXCollections.observableArrayList(service.getAllCandidates()));
    }
}