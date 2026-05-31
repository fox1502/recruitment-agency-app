package com.fox.view;

import com.fox.config.VacancyResponseInfo;
import com.fox.model.Candidate;
import com.fox.model.Recruiter;
import com.fox.repository.VacancyResponseRepository;
import com.fox.service.VacancyService;
import com.fox.service.RecruiterService;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.util.List;

public class RecruiterResponsesView {

    private final VacancyService vacancyService = new VacancyService();
    private final VacancyResponseRepository responseRepository = new VacancyResponseRepository();
    private final RecruiterService recruiterService = new RecruiterService();

    public void show(Stage stage, Recruiter recruiter) {

        // Таблиця
        TableView<VacancyResponseInfo> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setStyle("-fx-background-color: #fcf9f2;");

        TableColumn<VacancyResponseInfo, String> vacancyCol = new TableColumn<>("Вакансія");
        vacancyCol.setCellValueFactory(new PropertyValueFactory<>("vacancyTitle"));

        TableColumn<VacancyResponseInfo, String> candidateCol = new TableColumn<>("Кандидат");
        candidateCol.setCellValueFactory(new PropertyValueFactory<>("candidateName"));

        TableColumn<VacancyResponseInfo, String> statusCol = new TableColumn<>("Статус");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        table.getColumns().addAll(vacancyCol, candidateCol, statusCol);
        loadData(table, recruiter.getRecruiterId());

        // Кнопки
        Button acceptBtn = new Button("Прийняти");
        Button rejectBtn = new Button("Відхилити");
        Button interviewBtn = new Button("Співбесіда");
        Button viewCandidateBtn = new Button("Переглянути");
        Button viewBySkillsBtn = new Button("🔍 Підібрати за скілами");

        // Стиль кнопок
        String btnStyle = "-fx-background-color: #2b1212; -fx-text-fill: white; -fx-padding: 8 15 8 15; -fx-background-radius: 6px; -fx-cursor: hand;";
        acceptBtn.setStyle(btnStyle);
        rejectBtn.setStyle(btnStyle);
        interviewBtn.setStyle(btnStyle);
        viewCandidateBtn.setStyle(btnStyle);
        viewBySkillsBtn.setStyle("-fx-background-color: #5c1d1d; -fx-text-fill: white; -fx-padding: 8 15 8 15; -fx-background-radius: 6px; -fx-cursor: hand;");

        // Дії
        Long recruiterId = recruiter.getRecruiterId();
        acceptBtn.setOnAction(e -> updateStatus(table, "ACCEPTED", recruiterId));
        rejectBtn.setOnAction(e -> updateStatus(table, "REJECTED", recruiterId));
        interviewBtn.setOnAction(e -> updateStatus(table, "INTERVIEW", recruiterId));
        viewCandidateBtn.setOnAction(e -> openCandidateView(table));
        viewBySkillsBtn.setOnAction(e -> openCandidatesBySkillsView(stage, recruiter));

        HBox buttonsRow = new HBox(10, acceptBtn, rejectBtn, interviewBtn, viewCandidateBtn, viewBySkillsBtn);
        buttonsRow.setAlignment(Pos.CENTER);

        // Кнопка Назад
        Button backBtn = new Button("⬅ Назад");
        backBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #2b1212; -fx-border-color: #2b1212; -fx-border-radius: 5px; -fx-cursor: hand;");
        backBtn.setOnAction(e -> new RecruiterMenu().show(stage, recruiter));

        // Контейнер
        VBox content = new VBox(15, new Label("Відгуки кандидатів"), table, buttonsRow);
        content.setAlignment(Pos.TOP_CENTER);

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(30, 60, 30, 60)); // Рамки збоку
        root.setStyle("-fx-background-color: #f2ebd9;");
        root.setTop(backBtn);
        root.setCenter(content);

        // Сцена
        var bounds = javafx.stage.Screen.getPrimary().getBounds();
        Scene scene = new Scene(root, bounds.getWidth(), bounds.getHeight());

        // 1. Створюємо сцену (можна з будь-якими початковими розмірами)

// 2. Налаштовуємо стейдж
        stage.setTitle("Candidate Database");
        stage.setScene(scene);

// Прибираємо рамки (хрестик, згортання)
        stage.initStyle(javafx.stage.StageStyle.UNDECORATED);

// 3. Розгортаємо вікно на весь екран
        stage.setMaximized(true);

// 4. Важливий момент: показуємо вікно, а потім фокусуємо
        stage.show();
        stage.toFront();
    }

    private void loadData(TableView<VacancyResponseInfo> table, Long recruiterId) {
        table.setItems(FXCollections.observableArrayList(vacancyService.getResponsesForRecruiter(recruiterId.intValue())));
    }

    private void updateStatus(TableView<VacancyResponseInfo> table, String status, Long recruiterId) {
        VacancyResponseInfo selected = table.getSelectionModel().getSelectedItem();
        if (selected != null) {
            responseRepository.updateStatus(selected.getResponseId(), status);
            loadData(table, recruiterId);
        }
    }

    private void openCandidateView(TableView<VacancyResponseInfo> table) {
        VacancyResponseInfo selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        Candidate candidate = new Candidate();
        candidate.setId((long) selected.getCandidateId());
        CandidateListView view = new CandidateListView(new Recruiter(), candidate);
        view.show((Stage) table.getScene().getWindow());
    }

    private void openCandidatesBySkillsView(Stage stage, Recruiter recruiter) {
        List<Candidate> matched = recruiterService.getCandidatesByRecruiterSkills(recruiter.getRecruiterId());
        CandidateListView view = new CandidateListView(recruiter);
        view.setCustomCandidateList(matched);
        view.show(stage);
    }
}