package com.fox.view;

import com.fox.model.Candidate;
import com.fox.model.Interview;
import com.fox.model.Resume;
import com.fox.model.Skill;
import com.fox.model.Recruiter;
import com.fox.service.CandidateService;
import com.fox.service.DocumentExportService;
import com.fox.service.InterviewService;
import com.fox.service.PrintService;
import com.fox.service.ResumeService;
import com.fox.service.SkillService;
import javafx.application.Platform;
import javafx.collections.FXCollections;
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

import java.awt.Desktop;
import java.io.File;
import java.net.URI;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

public class CandidateListView {

    private final CandidateService service = new CandidateService();
    private final ResumeService resumeService = new ResumeService();
    private final DocumentExportService exportService = new DocumentExportService();
    private final PrintService printService = new PrintService();
    private final SkillService skillService = new SkillService();
    private final InterviewService interviewService = new InterviewService();

    private ImageView avatarView;

    private Label nameLabel;
    private Label phoneLabel;
    private Label emailLabel;

    private Label summaryText;
    private Label experienceText;
    private Label educationText;
    private Label skillsText;

    private VBox interviewContainer;

    private HBox socialMediaBox;

    private Button instagramBtn;
    private Button telegramBtn;
    private Button discordBtn;
    private Button githubBtn;
    private Button linkedinBtn;

    private VBox innerCard;

    private Candidate selectedCandidate;
    private Resume selectedResume;

    // 👤 Зберігаємо поточного рекрутера для повернення в меню
    private Recruiter currentRecruiter;

    // 🎯 Цільовий кандидат для відображення (якщо відкриваємо з таблиці відгуків)
    private Candidate targetCandidate;

    // 🔍 Список кандидатів, які відповідають скілам вакансії (для кастомної фільтрації)
    private List<Candidate> customCandidateList;

    // ==========================================
    // КОНСТРУКТОРИ ТА СЕТЕРИ
    // ==========================================

    public CandidateListView() {}

    public CandidateListView(Recruiter recruiter) {
        this.currentRecruiter = recruiter;
    }

    // Конструктор для відкриття картки ОДНОГО конкретного кандидата
    public CandidateListView(Recruiter recruiter, Candidate candidate) {
        this.currentRecruiter = recruiter;
        this.targetCandidate = candidate;
    }

    // Сетер для передачі заздалегідь відфільтрованого списку кандидатів
    public void setCustomCandidateList(List<Candidate> customList) {
        this.customCandidateList = customList;
    }

    // ==========================================
    // ГОЛОВНИЙ МЕТОД ЗАВАНТАЖЕННЯ
    // ==========================================

    public void show(Stage stage) {
        // 1. Створюємо індикатор
        BorderPane loadingRoot = new BorderPane();
        loadingRoot.setStyle("-fx-background-color: #2b1212;");
        ProgressIndicator progress = new ProgressIndicator();
        loadingRoot.setCenter(progress);

        Scene scene = new Scene(loadingRoot);
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();

        // 2. Використовуємо Task з правильною обробкою помилок
        Task<List<Candidate>> loadTask = new Task<>() {
            @Override
            protected List<Candidate> call() throws Exception {
                // Тестуємо: якщо тут виникне помилка, ми її побачимо
                if (customCandidateList != null) return customCandidateList;
                if (targetCandidate != null) return List.of(targetCandidate);

                // Якщо тут метод зависає - проблема в запиті до БД
                return service.getCandidatesWithResume();
            }
        };

        loadTask.setOnSucceeded(e -> {
            // Оновлюємо UI лише після успіху
            try {
                buildUI(stage, scene, loadTask.getValue());
            } catch (Exception ex) {
                ex.printStackTrace();
                showAlert("Помилка UI", "Не вдалося побудувати вікно.");
            }
        });

        loadTask.setOnFailed(e -> {
            // Якщо база даних не відповіла або сталася помилка
            Throwable ex = loadTask.getException();
            ex.printStackTrace(); // ДИВІТЬСЯ В КОНСОЛЬ IDEA
            Platform.runLater(() -> showAlert("Помилка бази", ex.getMessage()));
        });

        // 3. Запуск у фоні
        Thread thread = new Thread(loadTask);
        thread.setDaemon(true); // Щоб потік закривався при виході з програми
        thread.start();
    }
    // ==========================================
    // ПОБУДОВА ІНТЕРФЕЙСУ
    // ==========================================

    private void buildUI(Stage stage, Scene scene, List<Candidate> candidates) {
        ListView<Candidate> listView = new ListView<>();
        listView.setItems(FXCollections.observableArrayList(candidates));
        listView.setStyle(
              "-fx-background-color: #1a1a1a;" +
                    "-fx-control-inner-background: #1a1a1a;" +
                    "-fx-text-fill: white;" +
                    "-fx-border-color: #333333;"
        );

        listView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Candidate item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getLastname() + " " + item.getFirstname());
                    setStyle(
                          "-fx-text-fill: white;" +
                                "-fx-padding: 10;" +
                                "-fx-font-size: 14px;"
                    );
                }
            }
        });

        VBox rightWrapper = new VBox();
        rightWrapper.setStyle("-fx-background-color: #2b1212; -fx-padding: 20;");
        rightWrapper.setMinWidth(600);

        innerCard = new VBox(20);
        innerCard.setPadding(new Insets(30));
        innerCard.setStyle("-fx-background-color: #f2ebd9; -fx-background-radius: 40px;");
        VBox.setVgrow(innerCard, Priority.ALWAYS);

        HBox topRow = new HBox(30);
        topRow.setAlignment(Pos.TOP_LEFT);

        avatarView = new ImageView();
        avatarView.setFitWidth(140);
        avatarView.setFitHeight(140);
        avatarView.setPreserveRatio(true);
        avatarView.setSmooth(true);
        avatarView.setCache(true);

        Rectangle clip = new Rectangle(140, 140);
        clip.setArcWidth(25);
        clip.setArcHeight(25);
        avatarView.setClip(clip);

        VBox contactInfo = new VBox(12);
        contactInfo.setAlignment(Pos.CENTER_LEFT);

        nameLabel = UiComponentFactory.createContactLabel(getClass(), "/icons/name.jpg", "Name");
        phoneLabel = UiComponentFactory.createContactLabel(getClass(), "/icons/phone.jpg", "Phone");
        emailLabel = UiComponentFactory.createContactLabel(getClass(), "/icons/email.jpg", "Email");

        contactInfo.getChildren().addAll(nameLabel, phoneLabel, emailLabel);
        topRow.getChildren().addAll(avatarView, contactInfo);

        socialMediaBox = new HBox(12);
        socialMediaBox.setAlignment(Pos.CENTER_LEFT);

        instagramBtn = UiComponentFactory.createSocialButton(getClass(), "/icons/instagram.png");
        telegramBtn = UiComponentFactory.createSocialButton(getClass(), "/icons/telegram.png");
        discordBtn = UiComponentFactory.createSocialButton(getClass(), "/icons/discord.png");
        githubBtn = UiComponentFactory.createSocialButton(getClass(), "/icons/github.png");
        linkedinBtn = UiComponentFactory.createSocialButton(getClass(), "/icons/linkedin.png");

        socialMediaBox.getChildren().addAll(instagramBtn, telegramBtn, discordBtn, githubBtn, linkedinBtn);

        VBox detailsBox = new VBox(15);
        summaryText = UiComponentFactory.createSectionBlock(detailsBox, "Summary:");
        experienceText = UiComponentFactory.createSectionBlock(detailsBox, "Work experience:");
        educationText = UiComponentFactory.createSectionBlock(detailsBox, "Education:");
        skillsText = UiComponentFactory.createSectionBlock(detailsBox, "Skills:");

        Label interviewHeader = new Label("Scheduled Interviews:");
        interviewHeader.setStyle("-fx-font-weight: bold; -fx-text-fill: #2b1212; -fx-font-size: 14px;");

        interviewContainer = new VBox(6);
        interviewContainer.setPadding(new Insets(0, 0, 0, 5));
        detailsBox.getChildren().addAll(interviewHeader, interviewContainer);

        HBox actionButtons = new HBox(10);
        actionButtons.setAlignment(Pos.CENTER_LEFT);

        Button offerVacancyBtn = new Button("✉️ Запропонувати вакансію");
        UiComponentFactory.styleActionButton(offerVacancyBtn, "#4a2323");
        offerVacancyBtn.setOnAction(e -> {
            if (selectedCandidate == null) {
                showAlert("Увага", "Будь ласка, оберіть кандидата зі списку!");
                return;
            }
            showAlert("Пропозиція", "Надсилання пропозиції для кандидата: " + selectedCandidate.getFirstname() + " " + selectedCandidate.getLastname());
        });

        Button exportBtn = new Button("Export");
        UiComponentFactory.styleActionButton(exportBtn, "#2b1212");
        exportBtn.setOnAction(e -> handleExport(stage));

        Button printBtn = new Button("Print");
        UiComponentFactory.styleActionButton(printBtn, "#2b1212");
        printBtn.setOnAction(e -> handlePrint());

        Button backBtn = new Button("<- Назад");
        UiComponentFactory.styleActionButton(backBtn, "#3a1c1c");
        backBtn.setOnAction(e -> {
            if (currentRecruiter == null) {
                currentRecruiter = new Recruiter();
                currentRecruiter.setFirstname("Рекрутер");
            }
            new RecruiterMenu().show(stage, currentRecruiter);
        });

        actionButtons.getChildren().addAll(offerVacancyBtn, exportBtn, printBtn, backBtn);

        innerCard.getChildren().addAll(
              topRow,
              socialMediaBox,
              detailsBox,
              new Region() {{ VBox.setVgrow(this, Priority.ALWAYS); }},
              actionButtons
        );

        rightWrapper.getChildren().add(innerCard);

        SplitPane splitPane = new SplitPane(listView, rightWrapper);
        splitPane.setDividerPositions(0.23);
        splitPane.setStyle("-fx-background-color: #1a1a1a;");

        scene.setRoot(splitPane);

        listView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                updateDetails(newVal);
            }
        });

        if (!candidates.isEmpty()) {
            listView.getSelectionModel().select(0);
        }
    }

    // ==========================================
    // ЗАВАНТАЖЕННЯ ДЕТАЛЕЙ СТУДЕНТА/КАНДИДАТА
    // ==========================================

    private void updateDetails(Candidate candidate) {
        selectedCandidate = candidate;

        class CandidateDetailsHolder {
            Resume resume;
            java.util.List<com.fox.model.Interview> interviews;
            String skillNamesString = "-";
        }

        Task<CandidateDetailsHolder> task = new Task<>() {
            @Override
            protected CandidateDetailsHolder call() throws Exception {
                CandidateDetailsHolder holder = new CandidateDetailsHolder();
                holder.resume = resumeService.getByCandidateId(candidate.getId());

                try {
                    holder.interviews = interviewService.getAllByCandidateId(candidate.getId());
                } catch (Exception ex) {
                    System.err.println("Помилка завантаження співбесід: " + ex.getMessage());
                }

                if (holder.resume != null && holder.resume.getSkillIds() != null && !holder.resume.getSkillIds().isEmpty()) {
                    String mergedSkills = holder.resume.getSkillIds().stream()
                          .map(skillService::getById)
                          .filter(java.util.Objects::nonNull)
                          .map(Skill::getName)
                          .collect(Collectors.joining(", "));

                    if (!mergedSkills.isBlank()) {
                        holder.skillNamesString = mergedSkills;
                    }
                }
                return holder;
            }
        };

        task.setOnSucceeded(e -> {
            CandidateDetailsHolder holder = task.getValue();
            Resume resume = holder.resume;
            selectedResume = resume;

            nameLabel.setText(candidate.getFirstname() + " " + candidate.getLastname());
            phoneLabel.setText(candidate.getPhone());
            emailLabel.setText(candidate.getEmail());

            if (candidate.getPhotoPath() != null &&
                  !candidate.getPhotoPath().isEmpty() &&
                  new File(candidate.getPhotoPath()).exists()) {

                avatarView.setImage(new Image(new File(candidate.getPhotoPath()).toURI().toString(), true));
            } else {
                try {
                    // Це працює і в IDE, і в JAR-файлі
                    String imagePath = getClass().getResource("/images/default_avatar.jpg").toExternalForm();
                    avatarView.setImage(new Image(imagePath));
                } catch (Exception ex) {
                    System.err.println("Помилка завантаження аватара за замовчуванням: " + ex.getMessage());
                    // Можна встановити якесь інше fallback-зображення або ігнорувати
                }
            }

            interviewContainer.getChildren().clear();

            if (holder.interviews != null && !holder.interviews.isEmpty()) {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd 'о' HH:mm");

                for (com.fox.model.Interview interview : holder.interviews) {
                    String[] statusData = interview.getStatus().split("\\|");
                    String status = statusData[0];
                    String vacancyTitle = statusData.length > 1 ? statusData[1] : "Вакансія";

                    String formattedDate = interview.getInterviewDate().format(formatter);

                    Label singleInterviewLabel = new Label("• " + vacancyTitle + ": " + formattedDate + " [" + status + "]");
                    singleInterviewLabel.setStyle("-fx-text-fill: #2b1212; -fx-font-size: 13px; -fx-font-weight: bold;");

                    interviewContainer.getChildren().add(singleInterviewLabel);
                }
            } else {
                Label noInterviewsLabel = new Label("Не призначено жодної співбесіди");
                noInterviewsLabel.setStyle("-fx-text-fill: #777777; -fx-font-style: italic;");
                interviewContainer.getChildren().add(noInterviewsLabel);
            }

            if (resume != null) {
                summaryText.setText(resume.getSummary());
                experienceText.setText(resume.getExperience());
                educationText.setText(resume.getEducation());
                skillsText.setText(holder.skillNamesString);

                setupSocialMediaVisibility(instagramBtn, resume.getInstagram());
                setupSocialMediaVisibility(telegramBtn, resume.getTelegram());
                setupSocialMediaVisibility(discordBtn, resume.getDiscord());
                setupSocialMediaVisibility(githubBtn, resume.getGithub());
                setupSocialMediaVisibility(linkedinBtn, resume.getLinkedin());
            } else {
                summaryText.setText("-");
                experienceText.setText("-");
                educationText.setText("-");
                skillsText.setText("-");
                setupSocialMediaVisibility(instagramBtn, null);
                setupSocialMediaVisibility(telegramBtn, null);
                setupSocialMediaVisibility(discordBtn, null);
                setupSocialMediaVisibility(githubBtn, null);
                setupSocialMediaVisibility(linkedinBtn, null);
            }
        });

        new Thread(task).start();
    }

    private void setupSocialMediaVisibility(Button btn, String url) {
        if (url == null || url.isBlank()) {
            btn.setVisible(false);
            btn.setManaged(false);
        } else {
            btn.setVisible(true);
            btn.setManaged(true);
            btn.setOnAction(e -> {
                try {
                    String fixedUrl = url.trim();
                    if (!fixedUrl.startsWith("http://") && !fixedUrl.startsWith("https://")) {
                        fixedUrl = "https://" + fixedUrl;
                    }

                    java.net.URL urlObj = new java.net.URL(fixedUrl);
                    URI uri = new URI(
                          urlObj.getProtocol(),
                          urlObj.getAuthority(),
                          urlObj.getPath(),
                          urlObj.getQuery(),
                          urlObj.getRef()
                    );

                    if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                        Desktop.getDesktop().browse(uri);
                    }
                } catch (Exception ex) {
                    System.err.println("Некоректний URL");
                }
            });
        }
    }

    private void handleExport(Stage stage) {
        if (selectedCandidate == null) {
            showAlert("Увага", "Оберіть кандидата");
            return;
        }
        try {
            exportService.exportToWord(stage, selectedCandidate, selectedResume);
            showAlert("Успіх", "Export success");
        } catch (Exception e) {
            showAlert("Помилка", e.getMessage());
        }
    }

    private void handlePrint() {
        if (selectedCandidate == null) {
            showAlert("Увага", "Оберіть кандидата");
            return;
        }
        boolean success = printService.printCard(innerCard);
        if (!success) {
            showAlert("Помилка", "Print failed");
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}