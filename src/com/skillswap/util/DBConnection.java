package com.skillswap.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static final String URL = System.getenv().getOrDefault(
            "SKILLSWAP_DB_URL", "jdbc:mysql://localhost:3306/skillswapdb");
    private static final String USER = System.getenv().getOrDefault("SKILLSWAP_DB_USER", "root");
    private static final String PASSWORD = System.getenv().getOrDefault("SKILLSWAP_DB_PASSWORD", "");

    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
}
