package com.fox.controller;

import com.fox.model.Candidate;
import com.fox.model.Resume;
import com.fox.service.CandidateService;
import com.fox.service.ResumeService;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.control.Label;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import java.io.File;

public class CandidateControlle { // 🚀 ВИПРАВЛЕНО: Додано літеру 'r' у назву класу

    private final ResumeService resumeService = new ResumeService();
    private final CandidateService candidateService = new CandidateService();

    public File selectPhoto(Stage stage, Candidate user) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Оберіть фото профілю");
        fileChooser.getExtensionFilters().add(
              new FileChooser.ExtensionFilter("Зображення (*.png, *.jpg)", "*.png", "*.jpg", "*.jpeg")
        );
        File file = fileChooser.showOpenDialog(stage);

        if (file != null) {
            user.setPhotoPath(file.getAbsolutePath());
            candidateService.update(user);
        }
        return file;
    }

    public Resume handleSaveOrUpdate(Candidate user, Resume existingResume, String summary,
          String exp, String edu, List<Integer> skillIds, // 🚀 ВИПРАВЛЕНО: перейменовано на skillIds для множини
          String instagram, String telegram, String discord,
          String github, String linkedin, Label statusLabel) {

        // Перевірка текстових полів на порожнечу, а списку скілів — на null або empty
        if (summary == null || summary.trim().isEmpty() ||
              exp == null || exp.trim().isEmpty() ||
              edu == null || edu.trim().isEmpty() ||
              skillIds == null || skillIds.isEmpty()) { // 🚀 ВИПРАВЛЕНО: тепер перевіряємо, чи обрано бодай один скіл

            statusLabel.setText("❌ Заповніть обов'язкові поля (включаючи навички)!");
            statusLabel.setStyle("-fx-text-fill: #ff4444; -fx-font-weight: bold;");
            return null;
        }

        // Створюємо об'єкт резюме з актуальними даними
        Resume resume = new Resume(
              existingResume != null ? existingResume.getId() : null,
              user.getId(),
              summary,
              exp,
              edu,
              skillIds, // 🚀 ВИПРАВЛЕНО: передаємо напряму вже готовий список List<Integer>
              instagram,
              telegram,
              discord,
              github,
              linkedin
        );

        try {
            // Використовуємо єдиний метод saveOrUpdate, який реалізовано у вашому ResumeService
            resumeService.saveOrUpdate(resume);

            // Оновлюємо статус в залежності від того, чи це було створення, чи оновлення
            if (existingResume == null) {
                statusLabel.setText("✅ Профіль успішно створено!");
            } else {
                statusLabel.setText("✅ Профіль успішно оновлено!");
            }

            statusLabel.setStyle("-fx-text-fill: #2ecc71; -fx-font-weight: bold;");
            return resume; // Повертаємо об'єкт для оновлення стану у View

        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("❌ Помилка при збереженні в базу даних.");
            statusLabel.setStyle("-fx-text-fill: #ff4444; -fx-font-weight: bold;");
            return null;
        }
    }
}