package com.fox.service;

import com.fox.model.Candidate;
import com.fox.model.Resume;
import com.fox.model.Skill;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.apache.poi.xwpf.usermodel.*;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.stream.Collectors;

public class DocumentExportService {

    private final SkillService skillService = new SkillService();

    public void exportToWord(Stage stage, Candidate candidate, Resume resume) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Candidate Profile");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Word Document (*.docx)", "*.docx"));
        fileChooser.setInitialFileName(candidate.getFirstname() + "_" + candidate.getLastname() + "_Profile.docx");

        File file = fileChooser.showSaveDialog(stage);

        if (file != null) {
            try (XWPFDocument document = new XWPFDocument();
                  FileOutputStream out = new FileOutputStream(file)) {

                // --- Заголовок документа ---
                XWPFParagraph titlePara = document.createParagraph();
                titlePara.setAlignment(ParagraphAlignment.CENTER);
                titlePara.setSpacingAfter(300); // Додаємо відступ знизу від заголовка

                XWPFRun titleRun = titlePara.createRun();
                titleRun.setText("CANDIDATE PROFILE");
                titleRun.setBold(true);
                titleRun.setFontSize(18);
                titleRun.setFontFamily("Arial");
                titleRun.setColor("2B1212");

                // --- Основна інформація ---
                addBulletPoint(document, "Full Name: ", candidate.getFirstname() + " " + candidate.getLastname());
                addBulletPoint(document, "Email: ", candidate.getEmail());
                addBulletPoint(document, "Phone: ", candidate.getPhone());

                // --- Інформація з резюме (якщо воно є) ---
                if (resume != null) {
                    addBulletPoint(document, "Summary: ", resume.getSummary());
                    addBulletPoint(document, "Experience: ", resume.getExperience());
                    addBulletPoint(document, "Education: ", resume.getEducation());

                    // 🚀 ВИПРАВЛЕНО: Збираємо всі назви скілів через кому для виведення в Word
                    String skillNames = "-";
                    if (resume.getSkillIds() != null && !resume.getSkillIds().isEmpty()) {
                        skillNames = resume.getSkillIds().stream()
                              .map(skillService::getById)
                              .filter(java.util.Objects::nonNull)
                              .map(Skill::getName)
                              .collect(Collectors.joining(", "));

                        if (skillNames.isBlank()) {
                            skillNames = "-";
                        }
                    }
                    addBulletPoint(document, "Skills: ", skillNames);

                    // Соцмережі (опціонально, але корисно додати до експорту)
                    if (resume.getTelegram() != null && !resume.getTelegram().isBlank()) {
                        addBulletPoint(document, "Telegram: ", resume.getTelegram());
                    }
                } else {
                    addBulletPoint(document, "Resume: ", "No resume available");
                }

                document.write(out);

            } catch (IOException e) {
                throw new RuntimeException("Не вдалося зберегти файл: " + e.getMessage(), e);
            }
        }
    }

    /**
     * Метод приймає XWPFDocument і створює новий абзац для кожного пункту.
     */
    private void addBulletPoint(XWPFDocument document, String label, String value) {
        XWPFParagraph paragraph = document.createParagraph();
        paragraph.setSpacingAfter(100); // Невеликий естетичний відступ між пунктами

        // Жирний маркер та мітка
        XWPFRun runLabel = paragraph.createRun();
        runLabel.setFontFamily("Arial");
        runLabel.setFontSize(12);
        runLabel.setBold(true);
        runLabel.setText("• " + label);

        // Звичайний текст значення
        XWPFRun runValue = paragraph.createRun();
        runValue.setFontFamily("Arial");
        runValue.setFontSize(12);
        runValue.setText(value != null && !value.isBlank() ? value : "-");
    }
}