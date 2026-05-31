package com.fox.view;

import com.fox.model.Candidate;
import com.fox.model.Resume;
import com.fox.model.Skill;
import com.fox.model.Vacancy;
import com.fox.service.ResumeService;
import com.fox.service.SkillService;
import com.fox.service.VacancyService;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class VacancyMatchingView {

    private final VacancyService vacancyService = new VacancyService();
    private final SkillService skillService = new SkillService();
    private final ResumeService resumeService = new ResumeService();

    private Label resumeName;
    private Label resumeSummary;
    private Label resumeExperience;
    private Label resumeEducation;
    private Label resumeSkills;

    private Label jobTitleLabel;
    private Label workFormatLabel;
    private Label companyLabel;
    private Label responsibilitiesLabel;
    private Label requirementsLabel;

    // ==========================================
    // 1. РЕЖИМ: СТВОРЕННЯ НОВОЇ ВАКАНСІЇ (Викликається з RecruiterMenu)
    // ==========================================
    public void show(Stage stage, com.fox.model.Recruiter recruiterUser) {
        stage.setTitle("Створити нову вакансію");

        VBox root = new VBox(15);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #2b1212;");
        root.setAlignment(Pos.TOP_CENTER);

        Label headerLabel = new Label("➕ Введення даних нової вакансії");
        headerLabel.setStyle("-fx-text-fill: #f2ebd9; -fx-font-size: 20px; -fx-font-weight: bold;");

        TextField titleField = createFormTextField("Назва вакансії (напр. Java Developer)");
        ComboBox<String> formatComboBox = new ComboBox<>(FXCollections.observableArrayList("Remote", "Office", "Hybrid"));
        formatComboBox.setPromptText("Оберіть формат роботи");
        formatComboBox.setMaxWidth(Double.MAX_VALUE);
        formatComboBox.setStyle("-fx-background-color: #fcf9f2; -fx-text-fill: black;");

        TextArea companyArea = createFormTextArea("Інформація про компанію...");
        if (recruiterUser.getCompanyDescription() != null) {
            companyArea.setText(recruiterUser.getCompanyDescription());
        }

        TextArea responsibilitiesArea = createFormTextArea("Обов'язки кандидата...");
        TextArea requirementsArea = createFormTextArea("Вимоги до знань та навичок (java, sql...)");

        Button saveBtn = new Button("💾 Опублікувати вакансію");
        saveBtn.setMaxWidth(Double.MAX_VALUE);
        saveBtn.setStyle("-fx-background-color: #3a1c1c; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10; -fx-cursor: hand;");

        saveBtn.setOnAction(e -> {
            if (titleField.getText().isBlank() || formatComboBox.getValue() == null) {
                showAlert("Помилка", "Назва вакансії та формат роботи є обов'язковими!");
                return;
            }

            Vacancy newVacancy = new Vacancy();
            newVacancy.setTitle(titleField.getText().trim());
            newVacancy.setWorkFormat(formatComboBox.getValue());
            newVacancy.setCompanyInfo(companyArea.getText().trim());
            newVacancy.setResponsibilities(responsibilitiesArea.getText().trim());
            newVacancy.setRequirements(requirementsArea.getText().trim());
            newVacancy.setRecruiterId(recruiterUser.getRecruiterId().intValue());

            try {
                vacancyService.save(newVacancy);
                showAlert("Успіх", "Вакансію успішно створено!");
                new RecruiterMenu().show(stage, recruiterUser);
            } catch (Exception ex) {
                ex.printStackTrace();
                showAlert("Помилка", "Не вдалося зберегти вакансію: " + ex.getMessage());
            }
        });

        Button cancelBtn = new Button("Скасувати");
        cancelBtn.setMaxWidth(Double.MAX_VALUE);
        cancelBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #f2ebd9; -fx-border-color: #f2ebd9; -fx-cursor: hand;");
        cancelBtn.setOnAction(e -> new RecruiterMenu().show(stage, recruiterUser));

        GridPane formGrid = new GridPane();
        formGrid.setVgap(12);
        formGrid.setHgap(10);
        formGrid.setMaxWidth(500);

        formGrid.add(new Label("Назва:") {{ setStyle("-fx-text-fill: #f2ebd9; -fx-font-weight: bold;"); }}, 0, 0);
        formGrid.add(titleField, 1, 0);

        formGrid.add(new Label("Формат:") {{ setStyle("-fx-text-fill: #f2ebd9; -fx-font-weight: bold;"); }}, 0, 1);
        formGrid.add(formatComboBox, 1, 1);

        formGrid.add(new Label("Компанія:") {{ setStyle("-fx-text-fill: #f2ebd9; -fx-font-weight: bold;"); }}, 0, 2);
        formGrid.add(companyArea, 1, 2);

        formGrid.add(new Label("Обов'язки:") {{ setStyle("-fx-text-fill: #f2ebd9; -fx-font-weight: bold;"); }}, 0, 3);
        formGrid.add(responsibilitiesArea, 1, 3);

        formGrid.add(new Label("Вимоги:") {{ setStyle("-fx-text-fill: #f2ebd9; -fx-font-weight: bold;"); }}, 0, 4);
        formGrid.add(requirementsArea, 1, 4);

        ColumnConstraints col2 = new ColumnConstraints();
        col2.setHgrow(Priority.ALWAYS);
        formGrid.getColumnConstraints().addAll(new ColumnConstraints(), col2);

        root.getChildren().addAll(headerLabel, formGrid, saveBtn, cancelBtn);

        Scene scene = new Scene(root, 650, 750);
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }

    // ==========================================
    // 2. РЕЖИМ: ПІДБІР ВАКАНСІЙ ДЛЯ КАНДИДАТА
    // ==========================================
    public void show(Stage stage, Candidate candidate) {
        if (candidate == null) {
            showAlert("Помилка", "Немає даних про кандидата!");
            return;
        }

        Resume resume = resumeService.getByCandidateId(candidate.getId());

        stage.setTitle("Підбір вакансій для " + candidate.getFirstname() + " " + candidate.getLastname());

        // ==========================================
        // LEFT PANEL (Candidate Resume & Filter)
        // ==========================================
        VBox leftPanel = new VBox(20);
        leftPanel.setPadding(new Insets(25));
        leftPanel.setStyle("-fx-background-color: #311311;");
        leftPanel.setPrefWidth(420);

        VBox resumeInfoBox = new VBox(12);

        resumeName = createLeftLabel("Name: " + candidate.getFirstname() + " " + candidate.getLastname());
        resumeSummary = createLeftLabel("Summary: " + (resume != null ? safeText(resume.getSummary()) : "Створіть профіль"));
        resumeExperience = createLeftLabel("Work experience: " + (resume != null ? safeText(resume.getExperience()) : "-"));
        resumeEducation = createLeftLabel("Education: " + (resume != null ? safeText(resume.getEducation()) : "-"));

        String skillsString = "-";
        if (resume != null && resume.getSkillIds() != null && !resume.getSkillIds().isEmpty()) {
            skillsString = resume.getSkillIds().stream()
                  .map(skillService::getById)
                  .filter(Objects::nonNull)
                  .map(Skill::getName)
                  .collect(Collectors.joining(", "));

            if (skillsString.isBlank()) {
                skillsString = "-";
            }
        }
        resumeSkills = createLeftLabel("Skills: " + skillsString);

        resumeInfoBox.getChildren().addAll(resumeName, resumeSummary, resumeExperience, resumeEducation, resumeSkills);

        Button backToMenuBtn = new Button("< Назад до кабінету");
        backToMenuBtn.setMaxWidth(Double.MAX_VALUE);
        backToMenuBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #f2ebd9; -fx-border-color: #f2ebd9; -fx-cursor: hand; -fx-padding: 6;");
        backToMenuBtn.setOnAction(e -> new CandidateMenu().show(stage, candidate));

        // ==========================================
        // VACANCY LIST
        // ==========================================
        ListView<Vacancy> vacancyListView = new ListView<>();
        vacancyListView.setStyle("-fx-background-color: transparent; -fx-control-inner-background: transparent; -fx-border-color: transparent;");
        VBox.setVgrow(vacancyListView, Priority.ALWAYS);

        try {
            List<Vacancy> matchedVacancies = (resume != null)
                  ? vacancyService.getMatchedVacancies(resume)
                  : vacancyService.getAllVacancies();

            vacancyListView.setItems(FXCollections.observableArrayList(matchedVacancies));
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Помилка", "Не вдалося завантажити вакансії");
        }

        // LIST CELL FACTORY
        vacancyListView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Vacancy item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                    setStyle("-fx-background-color: transparent;");
                } else {
                    VBox wrapper = new VBox(8);
                    wrapper.setPadding(new Insets(12));
                    wrapper.setStyle("-fx-background-color: #5c2420; -fx-background-radius: 10;");

                    Label title = new Label(item.getTitle());
                    title.setStyle("-fx-text-fill: white; -fx-font-size: 15px; -fx-font-weight: bold;");

                    Label format = new Label("Format: " + safeText(item.getWorkFormat()));
                    format.setStyle("-fx-text-fill: #f2ebd9;");

                    // 🛠️ ЗМІНЕНО: Текст кнопки тепер нейтральніший
                    Button selectBtn = new Button("Відгукнутися");
                    UiComponentFactory.styleActionButton(selectBtn, "#d4a24c");

                    // 🛠️ ЗМІНЕНО: Прибираємо InterviewScheduleDialog.
                    // Замість цього викликаємо сервіс збереження відгуку та повідомляємо користувача.
                    selectBtn.setOnAction(e -> {
                        try {
                            // Оскільки точна назва вашого методу у БД/Сервісі невідома,
                            // викликаємо логіку реєстрації відгуку на вакансію.
                            // Наприклад: vacancyService.applyForVacancy(candidate.getId(), item.getVacancyId());

                            // Тимчасовий варіант демонстрації збереження статусу:
                            vacancyService.applyForVacancy(candidate.getId().intValue(), item.getId());

                            showAlert("Успішно!", "Ви успішно відгукнулися на вакансію \"" + item.getTitle() + "\".\nРекрутер отримав сповіщення та зв'яжеться з вами!");
                        } catch (Exception ex) {
                            ex.printStackTrace();
                            showAlert("Помилка", "Не вдалося зберегти відгук: " + ex.getMessage());
                        }
                    });

                    wrapper.getChildren().addAll(title, format, selectBtn);
                    setGraphic(wrapper);
                }
            }
        });

        leftPanel.getChildren().addAll(resumeInfoBox, backToMenuBtn, new Separator(), vacancyListView);

        // ==========================================
        // RIGHT PANEL (Detailed Vacancy Card)
        // ==========================================
        StackPane rightPanelWrapper = new StackPane();
        rightPanelWrapper.setStyle("-fx-background-color: #2b1212;");

        VBox rightCard = new VBox(25);
        rightCard.setPadding(new Insets(40));
        rightCard.setStyle("-fx-background-color: #f2ebd9; -fx-background-radius: 30px;");
        StackPane.setMargin(rightCard, new Insets(30));

        jobTitleLabel = createRightLabel("Job title: Оберіть вакансію зі списку ліворуч", "22px", true);
        workFormatLabel = createRightLabel("Work format: -", "15px", false);
        companyLabel = createRightLabel("About the company: -", "15px", false);
        responsibilitiesLabel = createRightLabel("Responsibilities: -", "15px", false);
        requirementsLabel = createRightLabel("Candidate requirements: -", "15px", false);

        rightCard.getChildren().addAll(jobTitleLabel, workFormatLabel, companyLabel, responsibilitiesLabel, requirementsLabel);
        rightPanelWrapper.getChildren().add(rightCard);

        vacancyListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                jobTitleLabel.setText("Job title: " + safeText(newVal.getTitle()));
                workFormatLabel.setText("Work format: " + safeText(newVal.getWorkFormat()));
                companyLabel.setText("About the company:\n" + safeText(newVal.getCompanyInfo()));
                responsibilitiesLabel.setText("Responsibilities:\n" + safeText(newVal.getResponsibilities()));
                requirementsLabel.setText("Candidate requirements:\n" + safeText(newVal.getRequirements()));
            }
        });

        SplitPane splitPane = new SplitPane(leftPanel, rightPanelWrapper);
        splitPane.setDividerPositions(0.38);
        splitPane.setStyle("-fx-background-color: #1a1a1a; -fx-box-border: transparent;");

        // 1. Отримуємо параметри основного монітора
        var bounds = javafx.stage.Screen.getPrimary().getBounds();

// 2. Створюємо сцену на розміри монітора
        Scene scene = new Scene(splitPane, bounds.getWidth(), bounds.getHeight());

// 3. Застосовуємо налаштування
        stage.setScene(scene);
        stage.initStyle(javafx.stage.StageStyle.UNDECORATED);
        stage.setMaximized(true); // Розгортає на весь екран
        stage.show();
    }

    // ==========================================
    // ВСПОМІЖНІ МЕТОДИ СТИЛІЗАЦІЇ
    // ==========================================
    private TextField createFormTextField(String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setStyle("-fx-background-color: #fcf9f2; -fx-text-fill: black; -fx-padding: 8; -fx-border-color: #2b1212; -fx-border-radius: 4;");
        return field;
    }

    private TextArea createFormTextArea(String prompt) {
        TextArea area = new TextArea();
        area.setPromptText(prompt);
        area.setPrefRowCount(3);
        area.setWrapText(true);
        area.setStyle("-fx-control-inner-background: #fcf9f2; -fx-text-fill: black;");
        return area;
    }

    private Label createLeftLabel(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;");
        label.setWrapText(true);
        return label;
    }

    private Label createRightLabel(String text, String fontSize, boolean isHeader) {
        Label label = new Label(text);
        label.setStyle("-fx-text-fill: #2b1212; -fx-font-size: " + fontSize + "; -fx-font-weight: " + (isHeader ? "bold" : "normal") + ";");
        label.setWrapText(true);
        return label;
    }

    private String safeText(String text) {
        return text == null || text.isBlank() ? "-" : text;
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}