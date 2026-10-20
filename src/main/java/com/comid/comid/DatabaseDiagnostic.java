package com.comid.comid;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class DatabaseDiagnostic {

    public static void main(String[] args) throws Exception {
        String url = System.getenv("DB_URL");
        String user = System.getenv("DB_USERNAME");
        String password = System.getenv("DB_PASSWORD");

        try (Connection connection =
                     DriverManager.getConnection(url, user, password);
             Statement statement = connection.createStatement()) {

            String sql = """
                SELECT current_database() AS db,
                       current_user AS db_user,
                       current_schema() AS schema_name,
                       (
                           SELECT COUNT(*)
                           FROM pg_class c
                           JOIN pg_namespace n ON n.oid = c.relnamespace
                           WHERE n.nspname = 'public'
                       ) AS object_count
                """;

            try (ResultSet rs = statement.executeQuery(sql)) {
                if (rs.next()) {
                    System.out.println("Database: " + rs.getString("db"));
                    System.out.println("User: " + rs.getString("db_user"));
                    System.out.println("Schema: " + rs.getString("schema_name"));
                    System.out.println("Objects: " + rs.getInt("object_count"));
                }
            }
        }
    }
}