package com.alerthub.loaderservice.service;

import com.alerthub.loaderservice.config.LoaderConfig;
import com.alerthub.loaderservice.entity.PlatformInformation;
import com.alerthub.loaderservice.parser.ClickupCsvParser;
import com.alerthub.loaderservice.parser.GithubCsvParser;
import com.alerthub.loaderservice.parser.JiraCsvParser;
import com.alerthub.loaderservice.repository.PlatformInformationRepository;
import com.alerthub.loaderservice.util.GithubDirectoryReader;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.BufferedInputStream;
import java.io.FileOutputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class LoaderService {

    private final GithubCsvParser githubParser;
    private final ClickupCsvParser clickupParser;
    private final JiraCsvParser jiraParser;
    private final PlatformInformationRepository repository;
    private final LoaderConfig config;

    private static final DateTimeFormatter FILE_TS_FORMAT =
            DateTimeFormatter.ofPattern("yyyy_MM_dd'T'HH_mm_ss");

    // ======================================================
    // LOAD ALL PLATFORMS
    // ======================================================
    public void loadAllPlatforms() {
        loadPlatform("github", config.getGithubUrl());
        loadPlatform("jira", config.getJiraUrl());
        loadPlatform("clickup", config.getClickupUrl());
    }

    // ======================================================
    // LOAD A SINGLE PLATFORM (WITH TIMESTAMP FILTER)
    // ======================================================
    public void loadPlatform(String platform, String folderUrl) {
        Path tempDir = null;

        try {
            log.info("🔍 Loading files for platform: {}", platform);

            LocalDateTime lastProcessed =
                    repository.findTopByOrderByTimestampDesc()
                            .map(PlatformInformation::getTimestamp)
                            .orElse(LocalDateTime.MIN);

            log.info("⏱ Last processed timestamp for {}: {}", platform, lastProcessed);

            tempDir = Files.createTempDirectory("csv_downloads");

            List<String> csvFiles = GithubDirectoryReader.fetchCsvFiles(folderUrl);

            for (String fileName : csvFiles) {

                LocalDateTime fileTimestamp = extractTimestamp(fileName);

                if (fileTimestamp.isBefore(lastProcessed) || fileTimestamp.isEqual(lastProcessed)) {
                    log.info("⏭ Skipping already processed file: {}", fileName);
                    continue;
                }

                String fileUrl = fileName.startsWith("http")
                        ? fileName
                        : folderUrl + fileName;

                log.info("⬇ Downloading from: {}", fileUrl);

                Path downloaded = downloadFile(fileUrl, tempDir);

                List<PlatformInformation> parsed =
                        parseFileByPlatform(platform, downloaded.toString());

                // ✅ Enforce scan timestamp = now
                LocalDateTime scanTime = LocalDateTime.now();
                parsed.forEach(p -> p.setTimestamp(scanTime));

                repository.saveAll(parsed);

                log.info("✅ Saved {} rows from {}", parsed.size(), fileName);

                Files.deleteIfExists(downloaded);
            }

        } catch (Exception e) {
            log.error("❌ Failed loading platform {}: {}", platform, e.getMessage(), e);
        } finally {
            if (tempDir != null) {
                try {
                    Files.deleteIfExists(tempDir);
                } catch (Exception ignored) {}
            }
        }
    }

    // ======================================================
    // DOWNLOAD FILE
    // ======================================================
    private Path downloadFile(String fileUrl, Path tempDir) throws Exception {
        String fileName = fileUrl.substring(fileUrl.lastIndexOf("/") + 1);
        Path outputPath = tempDir.resolve(fileName);

        try (BufferedInputStream in = new BufferedInputStream(new URL(fileUrl).openStream());
             FileOutputStream out = new FileOutputStream(outputPath.toFile())) {

            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = in.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
            }
        }
        return outputPath;
    }

    // ======================================================
    // PARSER ROUTER
    // ======================================================
    private List<PlatformInformation> parseFileByPlatform(String platform, String filePath) {
        return switch (platform.toLowerCase()) {
            case "github" -> githubParser.parse(filePath);
            case "clickup" -> clickupParser.parse(filePath);
            case "jira" -> jiraParser.parse(filePath);
            default -> throw new IllegalArgumentException("Unknown platform: " + platform);
        };
    }

    // ======================================================
    // TIMESTAMP EXTRACTION FROM FILENAME
    // ======================================================
    private LocalDateTime extractTimestamp(String filePathOrUrl) {
        try {
            // 1️⃣ Keep only the file name
            String fileName =
                    filePathOrUrl.substring(filePathOrUrl.lastIndexOf('/') + 1);

            // example: github_2025_11_03T19_30_00.csv

            // 2️⃣ Extract timestamp part
            String tsPart = fileName.substring(
                    fileName.indexOf('_') + 1,
                    fileName.lastIndexOf('.')
            );

            return LocalDateTime.parse(tsPart, FILE_TS_FORMAT);

        } catch (Exception e) {
            throw new RuntimeException("Invalid filename format: " + filePathOrUrl);
        }
    }
}
