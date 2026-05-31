package com.fox.config;

import java.sql.Connection;
import java.sql.DriverManager;

public class DatabaseConfig {

    private static final String URL =
          "jdbc:postgresql://localhost:5432/recruitment_agency";

    private static final String USER =
          "postgres";

    private static final String PASSWORD =
          "20121502";

    public static Connection getConnection() {

        try {

            return DriverManager.getConnection(
                  URL,
                  USER,
                  PASSWORD
            );

        } catch (Exception e) {

            e.printStackTrace();
        }

        return null;
    }
}