package com.fox.service;

import com.fox.config.DatabaseConfig;
import com.fox.model.Resume;
import com.fox.repository.CandidateRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class ResumeService {

    private final CandidateRepository repo = new CandidateRepository();

    public Resume getByCandidateId(Long id) {
        Resume resume = repo.findByCandidateId(id);

        // 🚀 ВИПРАВЛЕНО: Якщо резюме знайдено, окремо завантажуємо для нього список skillIds з проміжної таблиці
        if (resume != null) {
            resume.setSkillIds(getSkillIdsForResume(resume.getId()));
        }
        return resume;
    }

    public void saveOrUpdate(Resume resume) {
        if (getByCandidateId(resume.getCandidateId()) != null) {
            updateResume(resume);
        } else {
            saveResume(resume);
        }
    }

    private void saveResume(Resume resume) {
        // 🚀 ВИПРАВЛЕНО: Видалено skill_id з основної таблиці resume
        String sqlResume = """
              INSERT INTO resume 
              (candidate_id, summary, experience, education, instagram, telegram, discord, github, linkedin) 
              VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
              """;

        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false); // Включаємо транзакційність

            try (PreparedStatement pstmt = conn.prepareStatement(sqlResume,
                  Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setLong(1, resume.getCandidateId());
                pstmt.setString(2, resume.getSummary());
                pstmt.setString(3, resume.getExperience());
                pstmt.setString(4, resume.getEducation());
                pstmt.setString(5, resume.getInstagram());
                pstmt.setString(6, resume.getTelegram());
                pstmt.setString(7, resume.getDiscord());
                pstmt.setString(8, resume.getGithub());
                pstmt.setString(9, resume.getLinkedin());

                pstmt.executeUpdate();

                // Отримуємо згенерований БД ID нового резюме, щоб прив'язати до нього скіли
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        long resumeId = generatedKeys.getLong(1);
                        resume.setId(resumeId);

                        // Зберігаємо скіли в проміжну таблицю
                        saveSkillIds(conn, resumeId, resume.getSkillIds());
                    }
                }

                conn.commit(); // Фіксуємо зміни в БД
                System.out.println("✅ Резюме та скіли успішно створено для ID кандидата: "
                      + resume.getCandidateId());
            } catch (SQLException e) {
                conn.rollback(); // Відкочуємо транзакцію у разі помилки
                throw e;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void updateResume(Resume resume) {
        // 🚀 ВИПРАВЛЕНО: Видалено skill_id з апдейту основної таблиці
        String sqlResume = """
              UPDATE resume 
              SET summary = ?, experience = ?, education = ?, 
                  instagram = ?, telegram = ?, discord = ?, github = ?, linkedin = ? 
              WHERE candidate_id = ?
              """;

        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false); // Включаємо транзакційність

            try {
                // 1. Оновлюємо основні текстові поля резюме
                try (PreparedStatement pstmt = conn.prepareStatement(sqlResume)) {
                    pstmt.setString(1, resume.getSummary());
                    pstmt.setString(2, resume.getExperience());
                    pstmt.setString(3, resume.getEducation());
                    pstmt.setString(4, resume.getInstagram());
                    pstmt.setString(5, resume.getTelegram());
                    pstmt.setString(6, resume.getDiscord());
                    pstmt.setString(7, resume.getGithub());
                    pstmt.setString(8, resume.getLinkedin());
                    pstmt.setLong(9, resume.getCandidateId());

                    pstmt.executeUpdate();
                }

                // Переконуємося, що у нас є актуальний ID резюме
                Long resumeId = resume.getId();
                if (resumeId == null) {
                    Resume existing = repo.findByCandidateId(resume.getCandidateId());
                    if (existing != null)
                        resumeId = existing.getId();
                }

                if (resumeId != null) {
                    // 2. Видаляємо всі старі зв'язки зі скілами для цього резюме
                    deleteSkillIds(conn, resumeId);

                    // 3. Записуємо оновлений (новий) список скілів
                    saveSkillIds(conn, resumeId, resume.getSkillIds());
                }

                conn.commit(); // Фіксуємо транзакцію
                System.out.println("✅ Резюме та список скілів успішно оновлено для ID кандидата: "
                      + resume.getCandidateId());
            } catch (SQLException e) {
                conn.rollback(); // Відкат при форс-мажорі
                throw e;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ==========================================
    // ДОПОМІЖНІ МЕТОДИ ДЛЯ РОБОТИ З ТАБЛИЦЕЮ СКІЛІВ
    // ==========================================

    /**
     * Завантажує всі `skill_id` для конкретного резюме з таблиці зв'язку
     */
    private java.util.List<Integer> getSkillIdsForResume(Long resumeId) {
        java.util.List<Integer> skillIds = new java.util.ArrayList<>();
        // 🚀 FIX: Запит робимо до таблиці зв'язку resume_skills, а не до довідника skills
        String sql = "SELECT skill_id FROM resume_skills WHERE resume_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
              PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, resumeId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    skillIds.add(rs.getInt("skill_id"));
                }
            }
        } catch (SQLException e) {
            System.err.println(
                  "Помилка завантаження скілів для резюме #" + resumeId + ": " + e.getMessage());
        }
        return skillIds;
    }

    /**
     * Пакетно (Batch) записує колекцію скілів у базу даних
     */
    private void saveSkillIds(Connection conn, long resumeId, java.util.List<Integer> skillIds)
          throws SQLException {
        if (skillIds == null || skillIds.isEmpty())
            return;

        // 🚀 FIX: Змінено таблицю на resume_skills та колонку на resume_id
        String sql = "INSERT INTO resume_skills (resume_id, skill_id) VALUES (?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (Integer skillId : skillIds) {
                if (skillId != null) {
                    pstmt.setLong(1, resumeId);
                    pstmt.setInt(2, skillId);
                    pstmt.addBatch();
                }
            }
            pstmt.executeBatch();
        }
    }

    /**
     * Очищає таблицю зв'язків перед оновленням даних
     */
    private void deleteSkillIds(Connection conn, long resumeId) throws SQLException {
        // 🚀 FIX: Змінено таблицю на resume_skills та умову на resume_id
        String sql = "DELETE FROM resume_skills WHERE resume_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, resumeId);
            pstmt.executeUpdate();
        }
    }
}