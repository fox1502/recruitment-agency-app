package com.fox.service;

import com.fox.config.DatabaseConfig;
import com.fox.model.Candidate;
import com.fox.repository.CandidateRepository;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class CandidateService {

    private final CandidateRepository repository =
          new CandidateRepository();

    // =====================================================
    // REGISTER
    // =====================================================

    public boolean register(Candidate candidate) {

        // 🚀 ДОДАНО: колонка role та ще один знак питання (?) у VALUES
        String sql = """
        INSERT INTO candidate
        (
            firstname,
            lastname,
            password,
            email,
            phone,
            role
        )
        VALUES (?, ?, ?, ?, ?, ?)
        """;

        try (
              Connection connection =
                    DatabaseConfig.getConnection();

              PreparedStatement statement =
                    connection.prepareStatement(sql)
        ) {

            statement.setString(
                  1,
                  candidate.getFirstname()
            );

            statement.setString(
                  2,
                  candidate.getLastname()
            );

            // 🔥 Записуємо звичайний пароль без жодного BCrypt
            statement.setString(
                  3,
                  candidate.getPassword()
            );

            statement.setString(
                  4,
                  candidate.getEmail()
            );

            statement.setString(
                  5,
                  candidate.getPhone()
            );

            // 🚀 ДОДАНО: зберігаємо назву ролі (CANDIDATE або RECRUITER) як рядок
            if (candidate.getRole() != null) {
                statement.setString(6, candidate.getRole().name());
            } else {
                // Фолбек, якщо роль чомусь не прийшла з форми
                statement.setString(6, "CANDIDATE");
            }

            return statement.executeUpdate() > 0;

        } catch (Exception e) {

            e.printStackTrace();

            return false;
        }
    }
    // =====================================================
    // LOGIN
    // =====================================================

    public Candidate findByEmail(String email, String password) {

        Candidate c = repository.findByEmail(email);

        if (c == null) {
            return null;
        }

        if (c.getPassword().equals(password)) {
            return c;
        }

        return null;
    }
    // =====================================================
    // UPDATE
    // =====================================================

    public boolean update(
          Candidate candidate
    ) {

        String sql = """
                UPDATE candidate
                SET
                    firstname = ?,
                    lastname = ?,
                    email = ?,
                    phone = ?,
                    photo_path = ?
                WHERE id = ?
                """;

        try (
              Connection connection =
                    DatabaseConfig.getConnection();

              PreparedStatement statement =
                    connection.prepareStatement(sql)
        ) {

            statement.setString(
                  1,
                  candidate.getFirstname()
            );

            statement.setString(
                  2,
                  candidate.getLastname()
            );

            statement.setString(
                  3,
                  candidate.getEmail()
            );

            statement.setString(
                  4,
                  candidate.getPhone()
            );

            statement.setString(
                  5,
                  candidate.getPhotoPath()
            );

            statement.setLong(
                  6,
                  candidate.getId()
            );

            return statement.executeUpdate() > 0;

        } catch (Exception e) {

            e.printStackTrace();

            return false;
        }
    }

    // =====================================================
    // DELETE
    // =====================================================

    public void deleteUser(Long id) {

        repository.delete(id);
    }



    public void updateUserRole(
          Long id,
          String newRole
    ) {

        repository.updateRole(id, newRole);
    }

    // =====================================================
    // GET ALL
    // =====================================================

    public List<Candidate> getAllCandidates() {

        return repository.findAll();
    }

    // =====================================================
    // FAST JOIN METHOD
    // =====================================================

    public List<Candidate> getCandidatesWithResume() {

        List<Candidate> candidates =
              new ArrayList<>();

        String sql = """
                SELECT DISTINCT c.*
                FROM candidate c
                INNER JOIN resume r
                ON c.id = r.candidate_id
                ORDER BY c.lastname
                """;

        try (
              Connection connection =
                    DatabaseConfig.getConnection();

              PreparedStatement statement =
                    connection.prepareStatement(sql);

              ResultSet rs =
                    statement.executeQuery()
        ) {

            while (rs.next()) {

                Candidate candidate =
                      new Candidate();

                candidate.setId(
                      rs.getLong("id")
                );

                candidate.setFirstname(
                      rs.getString("firstname")
                );

                candidate.setLastname(
                      rs.getString("lastname")
                );

                candidate.setEmail(
                      rs.getString("email")
                );

                candidate.setPhone(
                      rs.getString("phone")
                );

                candidate.setPhotoPath(
                      rs.getString("photo_path")
                );

                candidates.add(candidate);
            }

        } catch (Exception e) {

            e.printStackTrace();
        }

        return candidates;
    }
}