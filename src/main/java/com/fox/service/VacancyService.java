package com.fox.service;

import com.fox.config.DatabaseConfig;
import com.fox.model.Resume;
import com.fox.model.Vacancy;
import com.fox.model.Skill;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class VacancyService {

    /**
     * Отримати всі вакансії (базовий метод без фільтрації)
     */
    public List<Vacancy> getAllVacancies() {
        List<Vacancy> vacancies = new ArrayList<>();
        String query = """
              SELECT id, title, work_format, company_info, responsibilities, requirements, recruiter_id
              FROM vacancies
              """;

        try (Connection conn = DatabaseConfig.getConnection();
              PreparedStatement stmt = conn.prepareStatement(query);
              ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Vacancy vacancy = new Vacancy(
                      rs.getInt("id"),
                      rs.getString("title"),
                      rs.getString("work_format"),
                      rs.getString("company_info"),
                      rs.getString("responsibilities"),
                      rs.getString("requirements")
                );
                vacancy.setRecruiterId(rs.getInt("recruiter_id"));
                vacancies.add(vacancy);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Не вдалося завантажити вакансії", e);
        }
        return vacancies;
    }

    /**
     * Знаходить усі вакансії, які належать конкретному рекрутеру
     */
    public List<Vacancy> getVacanciesByRecruiter(int recruiterId) {
        List<Vacancy> vacancies = new ArrayList<>();
        String query = """
              SELECT id, title, work_format, company_info, responsibilities, requirements, recruiter_id
              FROM vacancies
              WHERE recruiter_id = ?
              ORDER BY id DESC
              """;

        try (Connection conn = DatabaseConfig.getConnection();
              PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, recruiterId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Vacancy vacancy = new Vacancy(
                          rs.getInt("id"),
                          rs.getString("title"),
                          rs.getString("work_format"),
                          rs.getString("company_info"),
                          rs.getString("responsibilities"),
                          rs.getString("requirements")
                    );
                    vacancy.setRecruiterId(rs.getInt("recruiter_id"));
                    vacancies.add(vacancy);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Не вдалося завантажити вакансії рекрутера з ID: " + recruiterId, e);
        }
        return vacancies;
    }

    /**
     * Розумний підбір: ФІЛЬТРУЄ вакансії відповідно до списку скілів у резюме кандидата.
     */
    public List<Vacancy> getMatchedVacancies(Resume resume) {
        if (resume == null || resume.getSkillIds() == null || resume.getSkillIds().isEmpty()) {
            return getAllVacancies();
        }

        List<Vacancy> vacancies = new ArrayList<>();
        List<String> skillNames = new ArrayList<>();

        try {
            SkillService skillService = new SkillService();
            List<Skill> allSkills = skillService.getAllSkills();

            if (allSkills != null) {
                skillNames = allSkills.stream()
                      .filter(s -> resume.getSkillIds().contains(s.getSkillId()))
                      .map(s -> s.getName().trim().toLowerCase())
                      .filter(name -> !name.isEmpty())
                      .collect(Collectors.toList());
            }
        } catch (Exception e) {
            System.err.println("Помилка сервісу навичок: " + e.getMessage());
        }

        if (skillNames.isEmpty()) {
            return getAllVacancies();
        }

        StringBuilder queryBuilder = new StringBuilder(
              "SELECT id, title, work_format, company_info, responsibilities, requirements, recruiter_id FROM vacancies WHERE "
        );

        for (int i = 0; i < skillNames.size(); i++) {
            queryBuilder.append("LOWER(requirements) LIKE ?");
            if (i < skillNames.size() - 1) {
                queryBuilder.append(" OR ");
            }
        }
        queryBuilder.append(" ORDER BY id DESC");

        try (Connection conn = DatabaseConfig.getConnection();
              PreparedStatement stmt = conn.prepareStatement(queryBuilder.toString())) {

            for (int i = 0; i < skillNames.size(); i++) {
                String searchPattern = "%" + skillNames.get(i) + "%";
                stmt.setString(i + 1, searchPattern);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Vacancy vacancy = new Vacancy(
                          rs.getInt("id"),
                          rs.getString("title"),
                          rs.getString("work_format"),
                          rs.getString("company_info"),
                          rs.getString("responsibilities"),
                          rs.getString("requirements")
                    );
                    vacancy.setRecruiterId(rs.getInt("recruiter_id"));
                    vacancies.add(vacancy);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Не вдалося виконати розумний підбір вакансій за списком скілів", e);
        }

        return vacancies;
    }

    /**
     * Отримати конкретну вакансію за її ID
     */
    public Vacancy getById(int id) {
        String query = """
              SELECT id, title, work_format, company_info, responsibilities, requirements, recruiter_id
              FROM vacancies
              WHERE id = ?
              """;

        try (Connection conn = DatabaseConfig.getConnection();
              PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Vacancy vacancy = new Vacancy(
                          rs.getInt("id"),
                          rs.getString("title"),
                          rs.getString("work_format"),
                          rs.getString("company_info"),
                          rs.getString("responsibilities"),
                          rs.getString("requirements")
                    );
                    vacancy.setRecruiterId(rs.getInt("recruiter_id"));
                    return vacancy;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Не вдалося знайти вакансію з ID: " + id, e);
        }
        return null;
    }

    /**
     * Зберігає новий об'єкт вакансії в таблицю `vacancies` із вказанням автора-рекрутера
     */
    public void save(Vacancy vacancy) {
        if (vacancy == null) {
            throw new IllegalArgumentException("Об'єкт вакансії не може бути null");
        }

        String query = """
              INSERT INTO vacancies (title, work_format, company_info, responsibilities, requirements, recruiter_id)
              VALUES (?, ?, ?, ?, ?, ?)
              """;

        try (Connection conn = DatabaseConfig.getConnection();
              PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, vacancy.getTitle());
            stmt.setString(2, vacancy.getWorkFormat());
            stmt.setString(3, vacancy.getCompanyInfo());
            stmt.setString(4, vacancy.getResponsibilities());
            stmt.setString(5, vacancy.getRequirements());

            if (vacancy.getRecruiterId() != null) {
                stmt.setInt(6, vacancy.getRecruiterId());
            } else {
                stmt.setNull(6, java.sql.Types.INTEGER);
            }

            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Не вдалося зберегти нову вакансію в базу даних", e);
        }
    }

    // =========================================================================
    // 🚀 НОВИЙ МЕТОД: Фіксація відгуку кандидата на вакансію
    // =========================================================================
    /**
     * Зберігає інформацію про те, що кандидат відгукнувся на вакансію.
     * Якщо у вас таблиця називається по-іншому (наприклад, `applications`),
     * просто змініть ім'я таблиці та колонок у рядку 'query'.
     */
    public void applyForVacancy(int candidateId, int vacancyId) {
        // Перевіряємо, чи такий відгук вже існує (щоб уникнути дублікатів)
        String checkQuery = "SELECT COUNT(*) FROM vacancy_responses WHERE candidate_id = ? AND vacancy_id = ?";
        String insertQuery = "INSERT INTO vacancy_responses (candidate_id, vacancy_id, status) VALUES (?, ?, 'PENDING')";

        try (Connection conn = DatabaseConfig.getConnection()) {

            // 1. Захист від подвійного кліку / повторного відгуку
            try (PreparedStatement checkStmt = conn.prepareStatement(checkQuery)) {
                checkStmt.setInt(1, candidateId);
                checkStmt.setInt(2, vacancyId);
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        // Якщо запис є — нічого не робимо (або кидаємо ексепшн)
                        throw new RuntimeException("Ви вже відгукнулися на цю вакансію раніше!");
                    }
                }
            }

            // 2. Безпосередньо запис відгуку
            try (PreparedStatement insertStmt = conn.prepareStatement(insertQuery)) {
                insertStmt.setInt(1, candidateId);
                insertStmt.setInt(2, vacancyId);
                insertStmt.executeUpdate();
            }

        } catch (SQLException e) {
            throw new RuntimeException("Помилка бази даних під час збереження відгуку на вакансію", e);
        }
    }
    /**
     * Повертає список відгуків на вакансії конкретного рекрутера
     */
    public List<com.fox.config.VacancyResponseInfo> getResponsesForRecruiter(int recruiterId) {
        List<com.fox.config.VacancyResponseInfo> responses = new ArrayList<>();

        // SQL JOIN для отримання назви вакансії та ПІБ кандидата
        String sql = """
            SELECT vr.id, vr.vacancy_id, v.title, vr.candidate_id, 
                   c.firstname, c.lastname, vr.status
            FROM vacancy_responses vr
            JOIN vacancies v ON vr.vacancy_id = v.id
            JOIN candidate c ON vr.candidate_id = c.id
            WHERE v.recruiter_id = ?
            """;

        try (Connection conn = DatabaseConfig.getConnection();
              PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, recruiterId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String fullName = rs.getString("firstname") + " " + rs.getString("lastname");

                    responses.add(new com.fox.config.VacancyResponseInfo(
                          rs.getInt("id"),
                          rs.getInt("vacancy_id"),
                          rs.getString("title"),
                          rs.getInt("candidate_id"),
                          fullName,
                          rs.getString("status")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Помилка отримання відгуків для рекрутера: " + recruiterId, e);
        }
        return responses;
    }
}