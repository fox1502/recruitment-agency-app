package com.fox.view;

import com.fox.model.Candidate;
import com.fox.model.Recruiter;
import com.fox.repository.RecruiterRepository;
import com.fox.service.RecruiterService;
import com.fox.service.VacancyService;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

import java.io.File;
import java.util.List;

public class RecruiterMenu {

    private final RecruiterRepository recruiterRepository = new RecruiterRepository();
    private final VacancyService vacancyService = new VacancyService();
    private final RecruiterService recruiterService = new RecruiterService();

    private ImageView avatarView;
    private TextField companyNameField, locationField;
    private TextArea companyInformationArea, companyDescriptionArea;
    private Label statusLabel;
    private Button saveProfileButton;

    public void show(Stage stage, Recruiter recruiterUser) {
        // Головний контейнер з темним фоном
        StackPane rootWrapper = new StackPane();
        rootWrapper.setStyle("-fx-background-color: #2b1212;");

        // ScrollPane для гнучкості інтерфейсу
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        scrollPane.setStyle("-fx-background: #2b1212; -fx-background-color: transparent; -fx-padding: 30 20 30 20;");

        // Центральна картка профілю
        VBox innerCard = new VBox(20);
        innerCard.setPadding(new Insets(40, 60, 40, 60));
        innerCard.setStyle("-fx-background-color: #f2ebd9; -fx-background-radius: 40px;");
        innerCard.setMaxWidth(650);
        innerCard.setAlignment(Pos.TOP_CENTER);

        // =====================================================
        // ВЕРХНЯ ЧАСТИНА: Аватар + Контакти
        // =====================================================
        HBox topProfileRow = new HBox(35);
        topProfileRow.setAlignment(Pos.CENTER_LEFT);
        topProfileRow.setMaxWidth(520);

        VBox avatarBox = new VBox(8);
        avatarBox.setAlignment(Pos.CENTER);

        avatarView = new ImageView();
        avatarView.setFitWidth(130);
        avatarView.setFitHeight(130);
        Rectangle clip = new Rectangle(130, 130);
        clip.setArcWidth(25);
        clip.setArcHeight(25);
        avatarView.setClip(clip);
        setAvatarImage(recruiterUser.getPhotoPath());

        Button browsePhotoBtn = new Button("Змінити фото");
        browsePhotoBtn.setStyle("-fx-background-color: #2b1212; -fx-text-fill: white; -fx-cursor: hand; -fx-font-size: 11px; -fx-background-radius: 5px;");
        browsePhotoBtn.setOnAction(e -> {
            com.fox.controller.CandidateControlle controller = new com.fox.controller.CandidateControlle();
            com.fox.model.Candidate tempCandidate = new com.fox.model.Candidate();
            File photo = controller.selectPhoto(stage, tempCandidate);
            if (photo != null) {
                recruiterUser.setPhotoPath(photo.getAbsolutePath());
                setAvatarImage(photo.getAbsolutePath());
            }
        });
        avatarBox.getChildren().addAll(avatarView, browsePhotoBtn);

        VBox contactInfoBox = new VBox(10);
        contactInfoBox.setAlignment(Pos.CENTER_LEFT);

        String fullName = (recruiterUser.getFirstname() == null || recruiterUser.getFirstname().equalsIgnoreCase("null"))
              ? "Recruiter Name" : recruiterUser.getFirstname() + " " + recruiterUser.getLastname();

        contactInfoBox.getChildren().addAll(
              createContactBlock("📇 Recruiter Name", fullName),
              createContactBlock("📞 Phone Number", (recruiterUser.getPhone() != null ? recruiterUser.getPhone() : "+380987654321")),
              createContactBlock("✉️ Email Address", recruiterUser.getEmail())
        );
        topProfileRow.getChildren().addAll(avatarBox, contactInfoBox);

        // =====================================================
        // ЦЕНТРАЛЬНА ЧАСТИНА: Поля введення
        // =====================================================
        VBox fieldsContainer = new VBox(12);
        fieldsContainer.setAlignment(Pos.TOP_LEFT);
        fieldsContainer.setMaxWidth(520);

        companyNameField = new TextField();
        setupFieldStyle(companyNameField, "Введіть назву компанії...");
        if (recruiterUser.getCompanyName() != null) companyNameField.setText(recruiterUser.getCompanyName());

        locationField = new TextField();
        setupFieldStyle(locationField, "Місто або Remote...");
        if (recruiterUser.getLocation() != null) locationField.setText(recruiterUser.getLocation());

        companyInformationArea = createTextAreaStyle("Коротка інформація про сферу діяльності...");
        if (recruiterUser.getBio() != null) companyInformationArea.setText(recruiterUser.getBio());

        companyDescriptionArea = createTextAreaStyle("Детальний опис технологій та переваг...");
        if (recruiterUser.getCompanyDescription() != null) companyDescriptionArea.setText(recruiterUser.getCompanyDescription());

        fieldsContainer.getChildren().addAll(
              createSectionHeader("Company name"), companyNameField,
              createSectionHeader("Location"), locationField,
              createSectionHeader("Company Information:"), companyInformationArea,
              createSectionHeader("Company Description:"), companyDescriptionArea
        );

        // =====================================================
        // НИЖНЯ ЧАСТИНА: Блок кнопок (Розбито на 2 логічні рядки)
        // =====================================================
        VBox actionButtonsContainer = new VBox(12);
        actionButtonsContainer.setAlignment(Pos.CENTER);
        actionButtonsContainer.setMaxWidth(520);

        // Рядок 1: Управління вакансіями
        HBox row1 = new HBox(15);
        row1.setAlignment(Pos.CENTER);

        Button createVacancyBtn = new Button("➕ Створити\nвакансію");
        Button myVacanciesBtn = new Button("👤 Мої вакансії");
        Button responsesBtn = new Button("📬 Відгуки\nкандидатів");

        styleBottomButton(createVacancyBtn);
        styleBottomButton(myVacanciesBtn);
        styleBottomButton(responsesBtn);
        row1.getChildren().addAll(createVacancyBtn, myVacanciesBtn, responsesBtn);

        // Рядок 2: Робота з кандидатами та пошук
        HBox row2 = new HBox(15);
        row2.setAlignment(Pos.CENTER);

        Button viewAllCandidatesBtn = new Button("👥 Вся база\nкандидатів");
        // 🌟 Ця кнопка шукає кандидатів суто під вимоги (requirements) вакансій цього рекрутера
        Button matchedCandidatesBtn = new Button("🎯 Розумний підбір\n(за скілами)");

        styleBottomButton(viewAllCandidatesBtn);
        // Робимо кнопку підбору візуально акцентованою (інший колір)
        styleBottomButton(matchedCandidatesBtn);
        matchedCandidatesBtn.setStyle(matchedCandidatesBtn.getStyle() + "-fx-background-color: #5c1d1d; -fx-border-color: #f2ebd9; -fx-border-radius: 12px;");

        row2.getChildren().addAll(viewAllCandidatesBtn, matchedCandidatesBtn);

        actionButtonsContainer.getChildren().addAll(row1, row2);

        // =====================================================
        // ОБРОБНИКИ ПОДІЙ ДЛЯ КНОПОК ПОШУКУ
        // =====================================================
        // Тепер усі кнопки використовують той самий `stage`,
// що забезпечує "перемикання" без залишення зайвих вікон.

        createVacancyBtn.setOnAction(e -> new CreateVacancyView().show(stage, recruiterUser));
        myVacanciesBtn.setOnAction(e -> new VacancyView().show(stage, recruiterUser));
        responsesBtn.setOnAction(e -> new RecruiterResponsesView().show(stage, recruiterUser)); // Змінено на stage
        viewAllCandidatesBtn.setOnAction(e -> new CandidateListView(recruiterUser).show(stage));
        // 2. Розумний підбір із завантаженням через Task (щоб UI не зависав)
        matchedCandidatesBtn.setOnAction(e -> {
            statusLabel.setText("Аналіз стеку...");
            statusLabel.setStyle("-fx-text-fill: #2b1212;");

            Task<List<Candidate>> filterTask = new Task<>() {
                @Override
                protected List<Candidate> call() {
                    return recruiterService.getCandidatesByRecruiterSkills(recruiterUser.getRecruiterId());
                }
            };

            filterTask.setOnSucceeded(event -> {
                List<Candidate> matched = filterTask.getValue();
                Platform.runLater(() -> {
                    statusLabel.setText("");
                    if (matched.isEmpty()) {
                        Alert alert = new Alert(Alert.AlertType.INFORMATION);
                        alert.setTitle("Підбір кандидатів");
                        alert.setHeaderText(null);
                        alert.setContentText("На жаль, кандидатів із відповідними навичками під стек ваших вакансій не знайдено.");
                        alert.showAndWait();
                    } else {
                        CandidateListView filteredView = new CandidateListView(recruiterUser);
                        filteredView.setCustomCandidateList(matched);
                        filteredView.show(stage);
                    }
                });
            });

            filterTask.setOnFailed(event -> Platform.runLater(() -> {
                statusLabel.setText("Помилка аналізу!");
                statusLabel.setStyle("-fx-text-fill: red;");
            }));

            new Thread(filterTask).start();
        });

        // =====================================================
        // СИСТЕМНИЙ РЯДОК: Збереження та Вихід
        // =====================================================
        HBox systemRow = new HBox(15);
        systemRow.setAlignment(Pos.CENTER);
        systemRow.setMaxWidth(520);

        statusLabel = new Label();
        statusLabel.setStyle("-fx-text-fill: #2b1212; -fx-font-weight: bold; -fx-font-size: 13px;");

        saveProfileButton = new Button("💾 Зберегти профіль");
        saveProfileButton.setStyle("-fx-background-color: #3a1c1c; -fx-text-fill: white; -fx-cursor: hand; -fx-font-weight: bold; -fx-padding: 8 20 8 20; -fx-background-radius: 8px;");
        saveProfileButton.setOnAction(e -> handleSaveProfile(recruiterUser));

        Button logoutBtn = new Button("Вихід");
        logoutBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #2b1212; -fx-cursor: hand; -fx-border-color: #2b1212; -fx-border-radius: 6px; -fx-padding: 6 14 6 14;");
        logoutBtn.setOnAction(e -> new LoginView().show(stage));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        systemRow.getChildren().addAll(logoutBtn, spacer, statusLabel, saveProfileButton);

        innerCard.getChildren().addAll(topProfileRow, fieldsContainer, actionButtonsContainer, systemRow);

        StackPane scrollContentHolder = new StackPane(innerCard);
        scrollContentHolder.setStyle("-fx-background-color: transparent;");
        scrollPane.setContent(scrollContentHolder);

        rootWrapper.getChildren().add(scrollPane);


        // ... ваш код до створення сцени ...

        Scene scene = new Scene(rootWrapper);
        stage.setScene(scene);
        stage.setTitle("Створення вакансії");

        // 1. Спочатку показуємо вікно
        stage.show();

        // 2. Вже після .show() примусово розгортаємо його на доступну область
        // Це найнадійніший метод для UNDECORATED вікон
        javafx.geometry.Rectangle2D bounds = javafx.stage.Screen.getPrimary().getVisualBounds();
        stage.setX(bounds.getMinX());
        stage.setY(bounds.getMinY());
        stage.setWidth(bounds.getWidth());
        stage.setHeight(bounds.getHeight());
    }


    // =====================================================
    // СТИЛІЗАЦІЯ КОМПОНЕНТІВ
    // =====================================================

    private VBox createContactBlock(String title, String value) {
        VBox block = new VBox(1);
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 17px; -fx-text-fill: #2b1212; -fx-font-weight: bold; -fx-underline: true;");
        Label valueLabel = new Label(value);
        valueLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #444444; -fx-padding: 0 0 0 2;");
        block.getChildren().addAll(titleLabel, valueLabel);
        return block;
    }

    private Label createSectionHeader(String title) {
        Label label = new Label(title);
        label.setStyle("-fx-font-size: 16px; -fx-text-fill: #2b1212; -fx-font-weight: bold; -fx-underline: true; -fx-padding: 4 0 2 0;");
        return label;
    }

    private void setupFieldStyle(TextField field, String prompt) {
        field.setPromptText(prompt);
        field.setStyle("-fx-background-color: #fcf9f2; -fx-background-radius: 10px; -fx-border-color: #2b1212; -fx-border-radius: 10px; -fx-border-width: 1.2px; -fx-text-fill: black; -fx-padding: 8 12 8 12; -fx-font-size: 13px;");
    }

    private TextArea createTextAreaStyle(String prompt) {
        TextArea area = new TextArea();
        area.setPromptText(prompt);
        area.setPrefHeight(75);
        area.setWrapText(true);
        area.setStyle("-fx-control-inner-background: #fcf9f2; -fx-background-color: transparent; -fx-text-fill: black; -fx-border-color: #2b1212; -fx-border-radius: 12px; -fx-border-width: 1.2px; -fx-padding: 2; -fx-font-size: 13px;");
        return area;
    }

    private void styleBottomButton(Button btn) {
        btn.setPrefWidth(160);
        btn.setPrefHeight(50);
        btn.setAlignment(Pos.CENTER);
        btn.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        // Базові стилі для звичайних кнопок та акцентної кнопки підбору
        final String commonStyle = "-fx-font-size: 13px; -fx-font-weight: bold; -fx-cursor: hand; ";

        final String defaultStyle = commonStyle + "-fx-background-color: transparent; -fx-text-fill: #2b1212; -fx-border-color: #2b1212; -fx-border-radius: 8px;";
        final String matchedStyle = commonStyle + "-fx-background-color: #5c1d1d; -fx-text-fill: white; -fx-border-color: #f2ebd9; -fx-border-radius: 12px;";

        // Встановлюємо початковий вигляд залежно від призначення кнопки
        boolean isMatchedBtn = "Розумний підбір".equals(btn.getText());
        btn.setStyle(isMatchedBtn ? matchedStyle : defaultStyle);

        // Динамічний ховер без пошкодження структури стилю та ковтання події кліку
        btn.setOnMouseEntered(e -> {
            if (isMatchedBtn) {
                btn.setStyle(commonStyle + "-fx-background-color: #782626; -fx-text-fill: white; -fx-border-color: #f2ebd9; -fx-border-radius: 12px;");
            } else {
                btn.setStyle(commonStyle + "-fx-background-color: #e3dac9; -fx-text-fill: #2b1212; -fx-border-color: #2b1212; -fx-border-radius: 8px; -fx-underline: true;");
            }
        });

        btn.setOnMouseExited(e -> {
            btn.setStyle(isMatchedBtn ? matchedStyle : defaultStyle);
        });
    }

    private void handleSaveProfile(Recruiter recruiterUser) {
        if (recruiterUser == null) {
            statusLabel.setText("Помилка: Користувач відсутній!");
            statusLabel.setStyle("-fx-text-fill: #ff4444; -fx-font-weight: bold;");
            return;
        }

        if (recruiterUser.getRecruiterId() == null) {
            recruiterUser.setRecruiterId(0L);
        }

        recruiterUser.setCompanyName(companyNameField.getText().trim());
        recruiterUser.setLocation(locationField.getText().trim());
        recruiterUser.setBio(companyInformationArea.getText().trim());
        recruiterUser.setCompanyDescription(companyDescriptionArea.getText().trim());

        try {
            boolean success = recruiterRepository.saveOrUpdate(recruiterUser);
            if (success) {
                statusLabel.setText("Збережено!");
                statusLabel.setStyle("-fx-text-fill: #006600; -fx-font-weight: bold;");
            } else {
                statusLabel.setText("Помилка БД!");
                statusLabel.setStyle("-fx-text-fill: #ff4444; -fx-font-weight: bold;");
            }
        } catch (Exception npe) {
            statusLabel.setText("Помилка збереження!");
            statusLabel.setStyle("-fx-text-fill: #ff4444; -fx-font-weight: bold;");
            npe.printStackTrace();
        }
    }

    private void setAvatarImage(String path) {
        if (path != null && !path.isEmpty() && new File(path).exists()) {
            avatarView.setImage(new Image(new File(path).toURI().toString()));
        } else {
            try {
                avatarView.setImage(new Image(getClass().getResourceAsStream("/images/default_avatar.jpg")));
            } catch (Exception e) {
                System.out.println("No avatar found");
            }
        }
    }
}