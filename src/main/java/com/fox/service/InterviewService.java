package com.fox.service;

import com.fox.config.DatabaseConfig;
import com.fox.model.Interview;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList; // 🚀 ДОДАНО імпорт для списків
import java.util.List;      // 🚀 ДОДАНО імпорт для списків

public class InterviewService {

    public void saveInterview(Interview interview) throws SQLException {
        String sql = "INSERT INTO interviews (candidate_id, vacancy_id, interview_date, status) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
              PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, interview.getCandidateId());
            pstmt.setInt(2, interview.getVacancyId());
            pstmt.setTimestamp(3, Timestamp.valueOf(interview.getInterviewDate()));
            pstmt.setString(4, interview.getStatus());
            pstmt.executeUpdate();
        }
    }

    /**
     *
     */
    public List<Interview> getAllByCandidateId(long candidateId) throws SQLException {
        List<Interview> interviews = new ArrayList<>();

        // Видалили "LIMIT 1", щоб завантажувати абсолютно всі записи
        String sql = "SELECT id, candidate_id, vacancy_id, interview_date, status " +
              "FROM public.interviews " +
              "WHERE candidate_id = ? " +
              "ORDER BY interview_date DESC";

        try (Connection conn = DatabaseConfig.getConnection();
              PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, candidateId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) { // 🚀 Замінено "if" на "while", щоб пройтися по всіх рядках БД
                    Interview interview = new Interview();
                    interview.setId(rs.getInt("id"));
                    interview.setCandidateId(rs.getLong("candidate_id"));
                    interview.setVacancyId(rs.getInt("vacancy_id"));
                    interview.setStatus(rs.getString("status"));

                    Timestamp timestamp = rs.getTimestamp("interview_date");
                    if (timestamp != null) {
                        interview.setInterviewDate(timestamp.toLocalDateTime());
                    }

                    interviews.add(interview); // Додаємо кожну знайдену співбесіду в загальний список
                }
            }
        }
        return interviews; // Повертаємо список (якщо співбесід немає, він просто буде порожнім)
    }

    /**
     * 🚀 НОВИЙ МЕТОД: Перевіряє, чи немає вже призначеної співбесіди на цю дату
     * (ігноруючи час, перевіряє суто календарний день)
     */
    public boolean isDateOccupied(LocalDate date) throws SQLException {
        String sql = "SELECT COUNT(*) FROM public.interviews WHERE DATE(interview_date) = ?";

        try (Connection conn = DatabaseConfig.getConnection();
              PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDate(1, java.sql.Date.valueOf(date));

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0; // true, якщо хоч один запис знайдено
                }
            }
        }
        return false;
    }

    public boolean isVacancyAlreadyScheduled(long candidateId, int vacancyId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM public.interviews WHERE candidate_id = ? AND vacancy_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
              PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, candidateId);
            pstmt.setInt(2, vacancyId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    /**
     * Перевіряє, чи немає вже призначеної співбесіди НА ЦЕЙ ЖЕ ЧАС (дата + година + хвилина)
     */
    public boolean isTimeSlotOccupied(LocalDateTime dateTime) throws SQLException {
        String sql = "SELECT COUNT(*) FROM public.interviews WHERE interview_date = ?";

        try (Connection conn = DatabaseConfig.getConnection();
              PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setTimestamp(1, Timestamp.valueOf(dateTime));

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }
}