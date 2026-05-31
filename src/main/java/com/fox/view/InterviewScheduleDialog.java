package com.fox.view;

import com.fox.model.Candidate;
import com.fox.model.Interview;
import com.fox.model.Vacancy;
import com.fox.service.InterviewService;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class InterviewScheduleDialog {

    private final InterviewService interviewService = new InterviewService();

    public void showAndWait(Stage parentStage, Candidate candidate, Vacancy vacancy) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.initOwner(parentStage);
        dialog.setTitle("Призначення співбесіди");

        VBox root = new VBox(15);
        root.setPadding(new Insets(25));
        root.setAlignment(Pos.CENTER_LEFT);
        root.setStyle("-fx-background-color: #f2ebd9;");

        Label headerLabel = new Label("Призначити співбесіду для:\n" + candidate.getFirstname() + " " + candidate.getLastname());
        headerLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2b1212;");

        Label vacancyLabel = new Label("Посада: " + vacancy.getTitle());
        vacancyLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #555555;");

        // Вибір Дати (Блокуємо лише минуле та вихідні)
        Label dateTitle = new Label("Оберіть дату:");
        dateTitle.setStyle("-fx-font-weight: bold; -fx-text-fill: #2b1212;");
        DatePicker datePicker = new DatePicker(LocalDate.now());
        datePicker.setMaxWidth(Double.MAX_VALUE);

        datePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                boolean isWeekend = date.getDayOfWeek() == DayOfWeek.SATURDAY ||
                      date.getDayOfWeek() == DayOfWeek.SUNDAY;

                if (date.isBefore(LocalDate.now()) || isWeekend) {
                    setDisable(true);
                    setStyle("-fx-background-color: #eeeeee; -fx-text-fill: #888888;");
                }
            }
        });

        // Вибір Часу
        Label timeTitle = new Label("Оберіть час:");
        timeTitle.setStyle("-fx-font-weight: bold; -fx-text-fill: #2b1212;");

        HBox timeBox = new HBox(10);
        timeBox.setAlignment(Pos.CENTER_LEFT);

        ComboBox<String> hoursBox = new ComboBox<>(FXCollections.observableArrayList(
              "08", "09", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19"
        ));
        hoursBox.setValue("10");

        ComboBox<String> minutesBox = new ComboBox<>(FXCollections.observableArrayList(
              "00", "15", "30", "45"
        ));
        minutesBox.setValue("00");

        timeBox.getChildren().addAll(hoursBox, new Label(":"), minutesBox);

        // Кнопки дій
        HBox btnBox = new HBox(15);
        btnBox.setPadding(new Insets(10, 0, 0, 0));
        btnBox.setAlignment(Pos.CENTER_RIGHT);

        Button cancelBtn = new Button("Скасувати");
        UiComponentFactory.styleActionButton(cancelBtn, "#777777");
        cancelBtn.setOnAction(e -> dialog.close());

        Button confirmBtn = new Button("Підтвердити");
        UiComponentFactory.styleActionButton(confirmBtn, "#2b1212");

        confirmBtn.setOnAction(e -> {
            LocalDate selectedDate = datePicker.getValue();
            if (selectedDate == null) {
                showAlert("Увага", "Будь ласка, оберіть дату співбесіди.");
                return;
            }
            if (selectedDate.isBefore(LocalDate.now())) {
                showAlert("Увага", "Дата не може бути в минулому!");
                return;
            }

            DayOfWeek day = selectedDate.getDayOfWeek();
            if (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY) {
                showAlert("Увага", "Співбесіду можна призначити тільки в робочі дні (Пн-Пт)!");
                return;
            }

            try {
                // ПРАВИЛО 1: Перевірка "1 Вакансія = 1 Співбесіда" для цього кандидата
                if (interviewService.isVacancyAlreadyScheduled(candidate.getId(), vacancy.getId())) {
                    showAlert("Помилка", "Ви вже призначили співбесіду для цього кандидата на вакансію \"" + vacancy.getTitle() + "\"!");
                    return;
                }

                int hours = Integer.parseInt(hoursBox.getValue());
                int minutes = Integer.parseInt(minutesBox.getValue());
                LocalDateTime interviewDateTime = selectedDate.atTime(hours, minutes);

                // ПРАВИЛО 2: Перевірка на унікальність точного часу
                if (interviewService.isTimeSlotOccupied(interviewDateTime)) {
                    String formattedTime = hoursBox.getValue() + ":" + minutesBox.getValue();
                    showAlert("Зайнято", "Час " + formattedTime + " на дату " + selectedDate + " вже зайнятий іншою співбесідою!");
                    return;
                }

                // Якщо обидва правила пройшли успішно — зберігаємо запис
                Interview interview = new Interview(
                      candidate.getId(),
                      vacancy.getId(),
                      interviewDateTime,
                      "SCHEDULED"
                );

                interviewService.saveInterview(interview);

                String formattedTime = hoursBox.getValue() + ":" + minutesBox.getValue();
                showAlert("Успіх", "Співбесіду успішно створено!\nДата: " + selectedDate + "\nЧас: " + formattedTime);

                dialog.close();
                parentStage.close();

            } catch (NumberFormatException ex) {
                showAlert("Помилка", "Некоректний вибір часу.");
            } catch (java.sql.SQLException ex) {
                ex.printStackTrace();
                showAlert("Помилка БД", "Не вдалося зберегти співбесіду: " + ex.getMessage());
            }

        });

        btnBox.getChildren().addAll(cancelBtn, confirmBtn);
        root.getChildren().addAll(headerLabel, vacancyLabel, new Separator(), dateTitle, datePicker, timeTitle, timeBox, btnBox);

        Scene scene = new Scene(root, 380, 380);
        dialog.setScene(scene);
        dialog.setResizable(false);
        dialog.centerOnScreen();
        dialog.showAndWait();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}