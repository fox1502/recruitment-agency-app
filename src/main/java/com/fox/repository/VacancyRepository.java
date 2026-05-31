package com.fox.repository;

import com.fox.model.Vacancy;
import com.fox.config.DatabaseConfig;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class VacancyRepository {

    /**
     * Знаходить усі вакансії, які належать конкретному рекрутеру
     */
    public List<Vacancy> findByRecruiterId(int recruiterId) {
        List<Vacancy> vacancies = new ArrayList<>();


        String sql = """
            SELECT id, title, work_format, company_info, responsibilities, requirements, recruiter_id 
            FROM vacancies 
            WHERE recruiter_id = ? 
            ORDER BY id DESC
            """;

        try (Connection connection = DatabaseConfig.getConnection();
              PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, recruiterId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    // 🚀 ВИПРАВЛЕНО: Мапимо дані, використовуючи правильні сеттери з моделі Vacancy
                    Vacancy vacancy = new Vacancy();
                    vacancy.setId(resultSet.getInt("id"));
                    vacancy.setTitle(resultSet.getString("title"));
                    vacancy.setWorkFormat(resultSet.getString("work_format"));
                    vacancy.setCompanyInfo(resultSet.getString("company_info"));
                    vacancy.setResponsibilities(resultSet.getString("responsibilities"));
                    vacancy.setRequirements(resultSet.getString("requirements"));

                    // Зчитуємо recruiter_id безпечно (оскільки це Integer, що може бути null)
                    int recId = resultSet.getInt("recruiter_id");
                    if (!resultSet.wasNull()) {
                        vacancy.setRecruiterId(recId);
                    }

                    vacancies.add(vacancy);
                }
            }
        } catch (SQLException e) {
            System.err.println("Помилка при отриманні вакансій рекрутера з БД: " + e.getMessage());
            e.printStackTrace();
        }
        return vacancies;
    }
}