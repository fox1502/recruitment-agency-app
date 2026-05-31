package com.fox.view;

import com.fox.controller.CandidateControlle;
import com.fox.model.Candidate;
import com.fox.model.Resume;
import com.fox.model.Skill;
import com.fox.service.ResumeService;
import com.fox.service.SkillService;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class CandidateMenu {

    private final ResumeService resumeService = new ResumeService();
    private final SkillService skillService = new SkillService();
    private final CandidateControlle controller = new CandidateControlle();

    private ImageView avatarView;
    private TextField instagramField, telegramField, discordField, githubField, linkedinField;
    private TextArea summaryArea, experienceArea, educationArea;
    private ComboBox<Object> skillsBox;
    private FlowPane tagsFlowPane;
    private final List<Skill> selectedSkillsList = new ArrayList<>();
    private ObservableList<Skill> allSkills;
    private FilteredList<Skill> filteredSkills;
    private Label statusLabel;
    private Button saveButton;
    private Resume existingResume;

    public void show(Stage stage, Candidate user) {

        StackPane rootWrapper = new StackPane();
        rootWrapper.setStyle("-fx-background-color: #2b1212; -fx-padding: 20;");

        VBox innerCard = new VBox(20);
        innerCard.setPadding(new Insets(25));
        innerCard.setStyle("-fx-background-color: #f2ebd9; -fx-background-radius: 30px;");
        innerCard.setMaxWidth(1200);
        innerCard.setAlignment(Pos.TOP_CENTER);

        // =====================================================
        // TOP SECTION (Фото + Інфо ліворуч, Соцмережі праворуч)
        // =====================================================
        HBox topRow = new HBox(40);
        topRow.setAlignment(Pos.TOP_LEFT);

        HBox profileInfoBlock = new HBox(20);
        profileInfoBlock.setAlignment(Pos.CENTER_LEFT);

        VBox avatarBox = new VBox(8);
        avatarBox.setAlignment(Pos.CENTER);
        avatarView = new ImageView();
        avatarView.setFitWidth(120);
        avatarView.setFitHeight(120);
        Rectangle clip = new Rectangle(120, 120);
        clip.setArcWidth(20); clip.setArcHeight(20);
        avatarView.setClip(clip);
        setAvatarImage(user.getPhotoPath());

        Button browsePhotoBtn = new Button("Обрати фото");
        browsePhotoBtn.setStyle("-fx-background-color: #2b1212; -fx-text-fill: white; -fx-cursor: hand; -fx-font-size: 11px;");
        browsePhotoBtn.setOnAction(e -> {
            File photo = controller.selectPhoto(stage, user);
            if (photo != null) setAvatarImage(photo.getAbsolutePath());
        });
        avatarBox.getChildren().addAll(avatarView, browsePhotoBtn);

        VBox headerInfo = new VBox(5);
        headerInfo.setAlignment(Pos.CENTER_LEFT);
        Label header = new Label(user.getFirstname() + " " + user.getLastname());
        header.setStyle("-fx-font-size: 24px; -fx-text-fill: #2b1212; -fx-font-weight: bold;");
        Label subHeader = new Label("📧 " + user.getEmail() + "\n📱 " + user.getPhone());
        subHeader.setStyle("-fx-text-fill: #555555; -fx-font-size: 14px; -fx-line-spacing: 5;");
        headerInfo.getChildren().addAll(header, subHeader);

        profileInfoBlock.getChildren().addAll(avatarBox, headerInfo);

        Region topSpacer = new Region();
        HBox.setHgrow(topSpacer, Priority.ALWAYS);

        VBox socialBlock = new VBox(8);
        socialBlock.setPrefWidth(450);
        socialBlock.setAlignment(Pos.TOP_LEFT);

        instagramField = new TextField(); telegramField = new TextField();
        discordField = new TextField(); githubField = new TextField(); linkedinField = new TextField();

        socialBlock.getChildren().addAll(
              UiComponentFactory.createSectionLabel("Social Media Links:"),
              UiComponentFactory.createSocialInputBlock(getClass(), "/icons/instagram.jpg", "Instagram", instagramField),
              UiComponentFactory.createSocialInputBlock(getClass(), "/icons/telegram.jpg", "Telegram", telegramField),
              UiComponentFactory.createSocialInputBlock(getClass(), "/icons/discord.jpg", "Discord", discordField),
              UiComponentFactory.createSocialInputBlock(getClass(), "/icons/github.jpg", "GitHub", githubField),
              UiComponentFactory.createSocialInputBlock(getClass(), "/icons/linkedin.jpg", "LinkedIn", linkedinField)
        );

        topRow.getChildren().addAll(profileInfoBlock, topSpacer, socialBlock);

        // =====================================================
        // LOWER SECTION (Поділ 50/50: Текстові поля VS Навички)
        // =====================================================
        GridPane bottomGrid = new GridPane();
        bottomGrid.setHgap(40);
        bottomGrid.setVgap(10);
        VBox.setVgrow(bottomGrid, Priority.ALWAYS);

        ColumnConstraints leftHalf = new ColumnConstraints();
        leftHalf.setPercentWidth(50);
        ColumnConstraints rightHalf = new ColumnConstraints();
        rightHalf.setPercentWidth(50);
        bottomGrid.getColumnConstraints().addAll(leftHalf, rightHalf);

        // --- ЛІВА ПОЛОВИНА: Текстові поля ---
        VBox textFieldsBlock = new VBox(10);
        textFieldsBlock.setAlignment(Pos.TOP_LEFT);

        summaryArea = UiComponentFactory.createStyledTextArea("Summary...");
        experienceArea = UiComponentFactory.createStyledTextArea("Work experience...");
        educationArea = UiComponentFactory.createStyledTextArea("Education...");

        summaryArea.setMaxWidth(Double.MAX_VALUE);
        experienceArea.setMaxWidth(Double.MAX_VALUE);
        educationArea.setMaxWidth(Double.MAX_VALUE);

        summaryArea.setPrefHeight(90);
        experienceArea.setPrefHeight(90);
        educationArea.setPrefHeight(70);

        textFieldsBlock.getChildren().addAll(
              UiComponentFactory.createSectionLabel("Summary:"), summaryArea,
              UiComponentFactory.createSectionLabel("Work experience:"), experienceArea,
              UiComponentFactory.createSectionLabel("Education:"), educationArea
        );

        // --- ПРАВА ПОЛОВИНА: Навички ---
        VBox skillsBlock = new VBox(10);
        skillsBlock.setAlignment(Pos.TOP_LEFT);

        tagsFlowPane = new FlowPane(8, 8);
        tagsFlowPane.setPadding(new Insets(5, 0, 5, 0));
        tagsFlowPane.setMaxWidth(Double.MAX_VALUE);

        skillsBox = new ComboBox<>();
        skillsBox.setEditable(true);
        skillsBox.setPromptText("Додати навичку...");
        skillsBox.setMaxWidth(Double.MAX_VALUE);

        allSkills = FXCollections.observableArrayList(skillService.getAllSkills());
        filteredSkills = new FilteredList<>(allSkills, p -> true);
        skillsBox.setItems((ObservableList) filteredSkills);
        setupSkillsLogic();

        skillsBlock.getChildren().addAll(
              UiComponentFactory.createSectionLabel("Skills:"),
              tagsFlowPane,
              skillsBox
        );

        bottomGrid.add(textFieldsBlock, 0, 0);
        bottomGrid.add(skillsBlock, 1, 0);

        // ================= LOAD DATA =================
        loadResumeData(user);

        // ================= ACTION BUTTONS =================
        HBox actionRow = new HBox(15);
        actionRow.setAlignment(Pos.CENTER_LEFT);
        actionRow.setPadding(new Insets(10, 0, 0, 0));

        // 🔘 Кнопка Logout
        Button logoutBtn = new Button("Logout");
        UiComponentFactory.styleFlexibleButton(logoutBtn, "transparent", "#2b1212");
        logoutBtn.setStyle(logoutBtn.getStyle() + "-fx-border-color: #2b1212; -fx-border-width: 2;");
        logoutBtn.setPrefWidth(120);
        logoutBtn.setOnAction(e -> new LoginView().show(stage));

        // 🚀 НАЛАШТОВАНО: Кнопка розумного підбору вакансій за скілами кандидата
        Button viewVacanciesBtn = new Button("🔍 Підібрати вакансії");
        UiComponentFactory.styleFlexibleButton(viewVacanciesBtn, "#2b1212", "white");
        viewVacanciesBtn.setStyle(viewVacanciesBtn.getStyle() + "-fx-border-color: #f2ebd9; -fx-border-width: 1;");
        viewVacanciesBtn.setPrefWidth(220);
        viewVacanciesBtn.setOnAction(e -> new VacancyMatchingView().show(stage, user));

        Region bottomSpacer = new Region();
        HBox.setHgrow(bottomSpacer, Priority.ALWAYS);

        statusLabel = new Label();
        statusLabel.setStyle("-fx-text-fill: #2b1212; -fx-font-weight: bold;");

        saveButton = new Button(existingResume == null ? "Create Profile" : "Update Profile");
        UiComponentFactory.styleFlexibleButton(saveButton, "#2b1212", "white");
        saveButton.setPrefWidth(200);
        saveButton.setOnAction(e -> handleSave(user));

        // Збираємо елементи керування докупи
        actionRow.getChildren().addAll(logoutBtn, viewVacanciesBtn, bottomSpacer, statusLabel, saveButton);

        // ================= FINAL ASSEMBLY =================
        innerCard.getChildren().addAll(topRow, new Separator(), bottomGrid, actionRow);
        rootWrapper.getChildren().add(innerCard);

        Scene scene = new Scene(rootWrapper, 1250, 820);
        stage.setScene(scene);
        stage.setTitle("Candidate Profile");
        stage.show();
    }

    private void handleSave(Candidate user) {
        List<Integer> selectedSkillIds = selectedSkillsList.stream()
              .map(Skill::getSkillId).collect(Collectors.toList());

        Resume updatedResume = controller.handleSaveOrUpdate(
              user, existingResume, summaryArea.getText(), experienceArea.getText(),
              educationArea.getText(), selectedSkillIds, instagramField.getText(),
              telegramField.getText(), discordField.getText(), githubField.getText(),
              linkedinField.getText(), statusLabel
        );

        if (updatedResume != null) {
            existingResume = updatedResume;
            saveButton.setText("Update Profile");
        }
    }

    private void loadResumeData(Candidate user) {
        existingResume = resumeService.getByCandidateId(user.getId());
        if (existingResume != null) {
            summaryArea.setText(existingResume.getSummary());
            experienceArea.setText(existingResume.getExperience());
            educationArea.setText(existingResume.getEducation());
            instagramField.setText(existingResume.getInstagram());
            telegramField.setText(existingResume.getTelegram());
            discordField.setText(existingResume.getDiscord());
            githubField.setText(existingResume.getGithub());
            linkedinField.setText(existingResume.getLinkedin());

            if (existingResume.getSkillIds() != null) {
                Platform.runLater(() -> {
                    for (Integer id : existingResume.getSkillIds()) {
                        allSkills.stream()
                              .filter(s -> s.getSkillId() == id.intValue())
                              .findFirst()
                              .ifPresent(this::addSkillTag);
                    }
                });
            }
        }
    }

    private void setupSkillsLogic() {
        skillsBox.setConverter(new StringConverter<>() {
            public String toString(Object o) { return (o instanceof Skill) ? ((Skill) o).getName() : (o == null ? "" : o.toString()); }
            public Object fromString(String s) { return allSkills.stream().filter(sk -> sk.getName().equalsIgnoreCase(s)).findFirst().map(sk -> (Object) sk).orElse(s); }
        });

        skillsBox.setOnAction(e -> {
            if (skillsBox.getValue() instanceof Skill) {
                addSkillTag((Skill) skillsBox.getValue());
                Platform.runLater(() -> { skillsBox.setValue(null); skillsBox.getEditor().clear(); });
            }
        });

        skillsBox.getEditor().textProperty().addListener((obs, oldV, newV) -> {
            Platform.runLater(() -> {
                filteredSkills.setPredicate(s -> !selectedSkillsList.contains(s) && (newV == null || newV.isEmpty() || s.getName().toLowerCase().contains(newV.toLowerCase())));
                if (!filteredSkills.isEmpty() && skillsBox.getEditor().isFocused()) skillsBox.show();
            });
        });
    }

    private void addSkillTag(Skill skill) {
        if (selectedSkillsList.contains(skill)) return;
        selectedSkillsList.add(skill);

        HBox tag = new HBox(5);
        tag.setAlignment(Pos.CENTER);
        tag.setPadding(new Insets(4, 10, 4, 10));
        tag.setStyle("-fx-background-color: #2b1212; -fx-background-radius: 12px;");

        Label label = new Label(skill.getName());
        label.setStyle("-fx-text-fill: white; -fx-font-size: 12px; -fx-font-weight: bold;");

        Button removeBtn = new Button("✕");
        removeBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #f2ebd9; -fx-cursor: hand; -fx-font-size: 10px; -fx-padding: 0 0 0 6;");
        removeBtn.setOnAction(e -> {
            tagsFlowPane.getChildren().remove(tag);
            selectedSkillsList.remove(skill);
        });

        tag.getChildren().addAll(label, removeBtn);
        tagsFlowPane.getChildren().add(tag);
    }

    private void setAvatarImage(String path) {
        if (path != null && !path.isEmpty() && new File(path).exists()) {
            avatarView.setImage(new Image(new File(path).toURI().toString()));
        } else {
            try {
                avatarView.setImage(new Image(getClass().getResourceAsStream("/images/default_avatar.jpg")));
            } catch (Exception e) { System.out.println("No avatar"); }
        }
    }
}