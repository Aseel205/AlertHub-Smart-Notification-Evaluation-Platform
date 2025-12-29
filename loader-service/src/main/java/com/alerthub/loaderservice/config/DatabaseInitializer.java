package com.alerthub.loaderservice.config;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

@Slf4j
@Component
public class DatabaseInitializer {

    @Value("${spring.datasource.username}")
    private String dbUser;

    @Value("${spring.datasource.password}")
    private String dbPassword;

    @Value("${spring.datasource.url}")
    private String fullUrl;

    @PostConstruct
    public void init() {
        try {
            // Extract the DB name from the URL
            String dbName = fullUrl.substring(fullUrl.lastIndexOf("/") + 1)
                    .split("\\?")[0];

            // Build a URL WITHOUT database name
            String baseUrl = fullUrl.substring(0, fullUrl.lastIndexOf("/"))
                    + "/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

            log.info("🔍 Checking if database '{}' exists...", dbName);

            // Connect to MySQL server (no DB)
            Connection conn = DriverManager.getConnection(baseUrl, dbUser, dbPassword);
            Statement stmt = conn.createStatement();

            // Create DB if missing
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + dbName);
            log.info("✅ Database '{}' is ready!", dbName);

            stmt.close();
            conn.close();

        } catch (Exception e) {
            log.error("❌ Failed to create database automatically: {}", e.getMessage());
        }
    }
}
