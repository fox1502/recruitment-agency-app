package com.fox.repository;

import com.fox.model.Recruiter;
import com.fox.config.DatabaseConfig;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class RecruiterRepository {

    // Внутрішній допоміжний метод (Mapper), щоб не дублювати код створення об'єкта
    private Recruiter mapResultSetToRecruiter(ResultSet rs) throws SQLException {

        return new Recruiter(
              rs.getLong("recruiter_id"),
              rs.getString("company_name"),
              rs.getString("company_website"),
              rs.getString("location"),
              rs.getString("bio"),
              rs.getString("company_description"),
              rs.getString("firstname"),
              rs.getString("lastname"),
              rs.getString("email"),
              rs.getString("phone"),
              rs.getString("photo_path"),
              rs.getString("password"), // ← ДОДАТИ
              com.fox.enums.Role.RECRUITER
        );
    }
    // =================================================================
    public Recruiter findByEmail(String email, String password) {

        String sql = "SELECT * FROM recruiter WHERE email = ?";

        try (
              Connection conn = DatabaseConfig.getConnection();
              PreparedStatement stmt = conn.prepareStatement(sql)
        ) {

            stmt.setString(1, email);

            ResultSet rs = stmt.executeQuery();

            // Користувач знайдений
            if (rs.next()) {

                String dbPassword = rs.getString("password");

                System.out.println("DEBUG: Пароль у базі: " + dbPassword);
                System.out.println("DEBUG: Введений пароль: " + password);

                // Перевірка пароля
                if (dbPassword != null && dbPassword.equals(password)) {

                    System.out.println("DEBUG: Авторизація успішна");

                    // Використовуємо mapper
                    return mapResultSetToRecruiter(rs);

                } else {

                    System.out.println("DEBUG: Невірний пароль");
                }

            } else {

                System.out.println("DEBUG: Користувача не знайдено");
            }

        } catch (Exception e) {

            e.printStackTrace();
        }

        return null;
    }
    // =================================================================
    // 2. МЕТОД ДЛЯ РЕЄСТРАЦІЇ НОВОГО РЕКРУТЕРА (З автогенерацією ID)
    // =================================================================
    public boolean register(Recruiter recruiter, String email, String phone, String password) {
        // Додаємо збереження полів імені при першій реєстрації, якщо вони передані через UI
        String sql = """
            INSERT INTO recruiter (company_name, location, email, phone, password, firstname, lastname)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection connection = DatabaseConfig.getConnection();
              PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, recruiter.getCompanyName());
            statement.setString(2, recruiter.getLocation());
            statement.setString(3, email);
            statement.setString(4, phone);
            statement.setString(5, password);
            statement.setString(6, recruiter.getFirstname()); // Передаємо ім'я
            statement.setString(7, recruiter.getLastname());  // Передаємо прізвище

            int affectedRows = statement.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        recruiter.setRecruiterId(generatedKeys.getLong(1));
                    }
                }
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // =================================================================
    // 3. ОНОВЛЕННЯ / ЗБЕРЕЖЕННЯ ІСНУЮЧОГО (З врахуванням фото)
    // =================================================================
    public boolean saveOrUpdate(Recruiter recruiter) {
        // Використовуємо звичайний UPDATE, бо запис вже існує.
        // Це унеможливить затирання або пошкодження інших полів (наприклад, паролю)
        String sql = """
        UPDATE recruiter 
        SET company_name = ?, 
            company_website = ?, 
            location = ?, 
            bio = ?, 
            company_description = ?, 
            photo_path = ?,
            firstname = ?,
            lastname = ?,
            email = ?,
            phone = ?
        WHERE recruiter_id = ?
        """;

        try (Connection connection = DatabaseConfig.getConnection();
              PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, recruiter.getCompanyName());
            statement.setString(2, recruiter.getCompanyWebsite());
            statement.setString(3, recruiter.getLocation());
            statement.setString(4, recruiter.getBio());
            statement.setString(5, recruiter.getCompanyDescription());
            statement.setString(6, recruiter.getPhotoPath());
            statement.setString(7, recruiter.getFirstname());
            statement.setString(8, recruiter.getLastname());
            statement.setString(9, recruiter.getEmail());
            statement.setString(10, recruiter.getPhone());
            statement.setLong(11, recruiter.getRecruiterId()); // Умова за якою оновлюємо

            return statement.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

}