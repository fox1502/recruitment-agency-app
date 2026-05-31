package com.fox.view;

import com.fox.model.Candidate;
import com.fox.model.Interview;
import com.fox.model.Resume;
import com.fox.model.Vacancy;
import com.fox.service.CandidateService;
import com.fox.service.InterviewService;
import com.fox.service.ResumeService;
import com.fox.service.VacancyService;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class InterviewsStreamWindow {

    private final CandidateService candidateService = new CandidateService();
    private final InterviewService interviewService = new InterviewService();
    private final ResumeService resumeService = new ResumeService();
    private final VacancyService vacancyService = new VacancyService();

    public static class InterviewTableEntry {
        private final StringProperty date;
        private final StringProperty candidateName;
        private final StringProperty vacancyTitle;
        private final StringProperty status;
        private final StringProperty resumeSummary;

        public InterviewTableEntry(String date, String candidateName, String vacancyTitle, String status, String resumeSummary) {
            this.date = new SimpleStringProperty(date);
            this.candidateName = new SimpleStringProperty(candidateName);
            this.vacancyTitle = new SimpleStringProperty(vacancyTitle);
            this.status = new SimpleStringProperty(status);
            this.resumeSummary = new SimpleStringProperty(resumeSummary);
        }

        public StringProperty dateProperty() { return date; }
        public StringProperty candidateNameProperty() { return candidateName; }
        public StringProperty vacancyTitleProperty() { return vacancyTitle; }
        public StringProperty statusProperty() { return status; }
        public StringProperty resumeSummaryProperty() { return resumeSummary; }
    }

    public void show(Stage ownerStage) {
        Stage stage = new Stage();
        stage.initModality(Modality.WINDOW_MODAL);
        stage.initOwner(ownerStage);
        stage.setTitle("Scheduled Interviews Stream");

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #2b1212; -fx-padding: 20;");

        ProgressIndicator progress = new ProgressIndicator();
        progress.setStyle("-fx-progress-color: #f2ebd9;");
        root.setCenter(progress);

        Scene scene = new Scene(root, 1000, 600);
        stage.setScene(scene);

        Task<List<InterviewTableEntry>> loadTask = new Task<>() {
            @Override
            protected List<InterviewTableEntry> call() throws Exception {
                List<Candidate> candidates = candidateService.getCandidatesWithResume();
                List<Interview> flatInterviews = new ArrayList<>();

                for (Candidate c : candidates) {
                    try {
                        // 🚀 ВИПРАВЛЕНО КРИТИЧНУ ПОМИЛКУ: приймаємо List<Interview>, а не поодинокий об'єкт
                        List<Interview> candidateInterviews = (List<Interview>) interviewService.getAllByCandidateId(c.getId());
                        if (candidateInterviews != null && !candidateInterviews.isEmpty()) {
                            flatInterviews.addAll(candidateInterviews);
                        }
                    } catch (Exception e) {
                        System.err.println("Помилка завантаження співбесіди для кандидата " + c.getId() + ": " + e.getMessage());
                    }
                }

                flatInterviews.sort((a, b) -> {
                    if (a.getInterviewDate() == null) return 1;
                    if (b.getInterviewDate() == null) return -1;
                    return a.getInterviewDate().compareTo(b.getInterviewDate());
                });

                List<InterviewTableEntry> entries = new ArrayList<>();
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd 'о' HH:mm");

                for (Interview interview : flatInterviews) {
                    Candidate currentCandidate = candidates.stream()
                          .filter(cand -> cand.getId() == interview.getCandidateId())
                          .findFirst()
                          .orElse(null);

                    String cName = (currentCandidate != null)
                          ? currentCandidate.getLastname() + " " + currentCandidate.getFirstname()
                          : "Кандидат #" + interview.getCandidateId();

                    String vacancyTitle = "Не вказано";
                    try {
                        int vacancyId = interview.getVacancyId();
                        Vacancy vacancy = vacancyService.getById(vacancyId);
                        if (vacancy != null && vacancy.getTitle() != null) {
                            vacancyTitle = vacancy.getTitle();
                        }
                    } catch (Exception e) {
                        System.err.println("Не вдалося отримати назву вакансії для ID " + interview.getVacancyId());
                    }

                    String currentStatus = interview.getStatus() != null ? interview.getStatus() : "SCHEDULED";

                    String formattedDate = interview.getInterviewDate() != null
                          ? interview.getInterviewDate().format(formatter)
                          : "-";

                    String summary = "-";
                    if (currentCandidate != null) {
                        Resume r = resumeService.getByCandidateId(currentCandidate.getId());
                        if (r != null && r.getSummary() != null && !r.getSummary().isBlank()) {
                            summary = r.getSummary();
                        }
                    }

                    entries.add(new InterviewTableEntry(formattedDate, cName, vacancyTitle, currentStatus, summary));
                }
                return entries;
            }
        };

        loadTask.setOnSucceeded(e -> {
            List<InterviewTableEntry> entries = loadTask.getValue();
            Platform.runLater(() -> {
                TableView<InterviewTableEntry> tableView = new TableView<>();
                tableView.setItems(FXCollections.observableArrayList(entries));

                tableView.setStyle(
                      "-fx-background-color: #1a1a1a; " +
                            "-fx-control-inner-background: #1a1a1a; " +
                            "-fx-text-fill: white;" +
                            "-fx-table-cell-border-color: #333333;"
                );

                TableColumn<InterviewTableEntry, String> dateCol = new TableColumn<>("Дата та Час");
                dateCol.setCellValueFactory(data -> data.getValue().dateProperty());
                dateCol.setPrefWidth(150);

                TableColumn<InterviewTableEntry, String> nameCol = new TableColumn<>("Кандидат");
                nameCol.setCellValueFactory(data -> data.getValue().candidateNameProperty());
                nameCol.setPrefWidth(180);

                TableColumn<InterviewTableEntry, String> vacancyCol = new TableColumn<>("Вакансія");
                vacancyCol.setCellValueFactory(data -> data.getValue().vacancyTitleProperty());
                vacancyCol.setPrefWidth(160);

                TableColumn<InterviewTableEntry, String> statusCol = new TableColumn<>("Статус Вакансії");
                statusCol.setCellValueFactory(data -> data.getValue().statusProperty());
                statusCol.setPrefWidth(120);

                TableColumn<InterviewTableEntry, String> resumeCol = new TableColumn<>("Коротке резюме");
                resumeCol.setCellValueFactory(data -> data.getValue().resumeSummaryProperty());
                resumeCol.setPrefWidth(350);

                tableView.getColumns().addAll(dateCol, nameCol, vacancyCol, statusCol, resumeCol);

                VBox container = new VBox(15, tableView);
                container.setPadding(new Insets(10));
                VBox.setVgrow(tableView, javafx.scene.layout.Priority.ALWAYS);

                root.setCenter(container);
            });
        });

        loadTask.setOnFailed(e -> {
            Throwable ex = loadTask.getException();
            ex.printStackTrace();
            Platform.runLater(() -> {
                Label errorLabel = new Label("Помилка завантаження даних: " + ex.getMessage());
                errorLabel.setStyle("-fx-text-fill: red; -fx-font-size: 16px; -fx-padding: 20;");
                root.setCenter(errorLabel);
            });
        });

        

        stage.setScene(scene);
        stage.initStyle(javafx.stage.StageStyle.UNDECORATED);
        Rectangle2D visualBounds = Screen.getPrimary().getVisualBounds();
        stage.setX(visualBounds.getMinX());
        stage.setY(visualBounds.getMinY());
        stage.setWidth(visualBounds.getWidth());
        stage.setHeight(visualBounds.getHeight());

        stage.show();
    }
}