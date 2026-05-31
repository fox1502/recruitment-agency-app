package com.fox.repository;

import com.fox.config.DatabaseConfig;
import com.fox.enums.Role;
import com.fox.model.Candidate;
import com.fox.model.Resume;
import com.fox.model.Skill;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CandidateRepository {

    // Збереження нового кандидата (виправлено назви колонок на snake_case)
    public void save(Candidate candidate) {
        String sql = """
                INSERT INTO candidate
                (firstname, lastname, email, phone, password, role, photo_path, interview_date)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConfig.getConnection();
              PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, candidate.getFirstname());
            statement.setString(2, candidate.getLastname());
            statement.setString(3, candidate.getEmail());
            statement.setString(4, candidate.getPhone());
            statement.setString(5, candidate.getPassword());
            statement.setString(6, candidate.getRole().name());
            statement.setString(7, candidate.getPhotoPath());

            if (candidate.getInterviewDate() != null) {
                statement.setString(8, candidate.getInterviewDate().toString());
            } else {
                statement.setNull(8, java.sql.Types.VARCHAR);
            }

            statement.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Видалення
    public void delete(Long id) {
        String sql = "DELETE FROM candidate WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
              PreparedStatement st = conn.prepareStatement(sql)) {
            st.setLong(1, id);
            st.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Отримання всіх кандидатів
    public List<Candidate> findAll() {
        List<Candidate> list = new ArrayList<>();
        String sql = "SELECT * FROM candidate";

        try (Connection conn = DatabaseConfig.getConnection();
              Statement stmt = conn.createStatement();
              ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(mapRowToCandidate(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Пошук кандидата за email
    public Candidate findByEmail(String email) {
        String sql = "SELECT * FROM candidate WHERE email = ?";

        try (Connection conn = DatabaseConfig.getConnection();
              PreparedStatement st = conn.prepareStatement(sql)) {

            st.setString(1, email);
            try (ResultSet rs = st.executeQuery()) {
                if (rs.next()) {
                    return mapRowToCandidate(rs);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    // Оновлення ролі користувача
    public void updateRole(Long id, String newRole) {
        String sql = "UPDATE candidate SET role = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
              PreparedStatement st = conn.prepareStatement(sql)) {
            st.setString(1, newRole);
            st.setLong(2, id);
            st.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Пошук резюме (Синхронізовано з полем skill_id замість skills)
    public Resume findByCandidateId(Long candidateId) {
        String sql = "SELECT * FROM resume WHERE candidate_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
              PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, candidateId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    // Перевіряємо, чи є skill_id в базі даних, щоб уникнути примітивного 0 замість null
                    Integer skillId = rs.getInt("skill_id");
                    if (rs.wasNull()) {
                        skillId = null;
                    }

                    long resumeId = rs.getLong("id");

// 1. Окремим методом або запитом дістаємо всі ID скілів для цього резюме
                    int idFromDb = rs.getInt("skill_id");
// rs.wasNull() перевіряє, чи було останнє зчитане поле в БД рівним NULL
                    List<Integer> skillIds = rs.wasNull() ? new java.util.ArrayList<>() : java.util.List.of(idFromDb);

                    return new Resume(
                          rs.getLong("id"),
                          rs.getLong("candidate_id"),
                          rs.getString("summary"),
                          rs.getString("experience"),
                          rs.getString("education"),
                          skillIds, // 🚀 ВИПРАВЛЕНО: передаємо список
                          rs.getString("instagram"),
                          rs.getString("telegram"),
                          rs.getString("discord"),
                          rs.getString("github"),
                          rs.getString("linkedin")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Пошук скіла за ID (🔥 FIX: додано DatabaseConfig.getConnection())
    public Skill findById(int id) {
        String sql = "SELECT id, name FROM skills WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
              PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Skill(
                          rs.getInt("id"),
                          rs.getString("name")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Допоміжний метод мапінгу
    private Candidate mapRowToCandidate(ResultSet rs) throws SQLException {
        String interviewDateStr = rs.getString("interview_date");
        LocalDate interviewDate = null;

        if (interviewDateStr != null && !interviewDateStr.trim().isEmpty()) {
            interviewDate = LocalDate.parse(interviewDateStr.trim());
        }

        return new Candidate(
              rs.getLong("id"),
              rs.getString("firstname"),
              rs.getString("lastname"),
              rs.getString("email"),
              rs.getString("phone"),
              rs.getString("password"),
              Role.valueOf(rs.getString("role").trim().toUpperCase()),
              rs.getString("photo_path"),
              interviewDate
        );
    }
}