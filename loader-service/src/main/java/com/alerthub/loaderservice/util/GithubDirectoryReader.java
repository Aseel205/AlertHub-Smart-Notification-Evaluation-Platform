package com.alerthub.loaderservice.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
public class GithubDirectoryReader {

    public static List<String> fetchCsvFiles(String apiUrl) {
        List<String> fileUrls = new ArrayList<>();

        try {
            InputStream is = new URL(apiUrl).openStream();
            String json = new String(is.readAllBytes(), StandardCharsets.UTF_8);

            JSONArray files = new JSONArray(json);

            for (int i = 0; i < files.length(); i++) {
                JSONObject file = files.getJSONObject(i);

                if (file.getString("name").endsWith(".csv")) {
                    fileUrls.add(file.getString("download_url"));
                }
            }

        } catch (Exception e) {
            log.error("❌ Error fetching CSV files from GitHub API: {}", e.getMessage());
        }

        return fileUrls;
    }
}
