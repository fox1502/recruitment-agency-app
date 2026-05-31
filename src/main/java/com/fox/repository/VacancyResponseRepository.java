package com.fox.repository;

import com.fox.config.DatabaseConfig;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VacancyResponseRepository {

    /**
     * Створення запису про відгук
     */
    public boolean saveResponse(int candidateId, int vacancyId) {
        String sql = "INSERT INTO vacancy_responses (candidate_id, vacancy_id, status) VALUES (?, ?, 'PENDING')";
        try (Connection conn = DatabaseConfig.getConnection();
              PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, candidateId);
            stmt.setInt(2, vacancyId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Оновлення статусу відгуку (для інтерфейсу рекрутера)
     */
    public boolean updateStatus(int responseId, String newStatus) {
        String sql = "UPDATE vacancy_responses SET status = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
              PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newStatus);
            stmt.setInt(2, responseId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}