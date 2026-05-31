package com.fox.service;

import com.fox.config.DatabaseConfig;
import com.fox.model.Skill;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class SkillService {

    public List<Skill> getAllSkills() {

        List<Skill> skills = new ArrayList<>();

        String sql = "SELECT id, name FROM skills ORDER BY name";

        try (Connection connection = DatabaseConfig.getConnection();
              PreparedStatement statement = connection.prepareStatement(sql);
              ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {

                skills.add(
                      new Skill(
                            rs.getInt("id"),
                            rs.getString("name")
                      )
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return skills;
    }

    // ✅ FIXED METHOD
    public Skill getById(int id) {

        String sql = "SELECT id, name FROM skills WHERE id = ?";

        try (Connection connection = DatabaseConfig.getConnection();
              PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            ResultSet rs = statement.executeQuery();

            if (rs.next()) {
                return new Skill(
                      rs.getInt("id"),
                      rs.getString("name")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }
}