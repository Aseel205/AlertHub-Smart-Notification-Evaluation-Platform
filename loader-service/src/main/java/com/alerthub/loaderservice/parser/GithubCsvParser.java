package com.alerthub.loaderservice.parser;

import com.alerthub.loaderservice.entity.PlatformInformation;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.FileReader;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class GithubCsvParser {

    public List<PlatformInformation> parse(String filePath) {
        List<PlatformInformation> results = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {

            String line;
            br.readLine(); // skip header

            while ((line = br.readLine()) != null) {
                String[] v = line.split(",");

                PlatformInformation p = new PlatformInformation();

                // CSV "day" column → days ago → LocalDateTime
                int daysAgo = Integer.parseInt(v[0]);
                p.setTimestamp(LocalDateTime.now().minusDays(daysAgo));

                p.setOwnerId(v[1]);        // owner / manager
                p.setProject(v[2]);
                p.setTag(v[3]);
                p.setLabel(v[4]);
                p.setDeveloperId(v[5]);
                p.setTaskNumber(v[6]);
                p.setEnvironment(v[7]);
                p.setUserStory(v[8]);
                p.setTaskPoint(v[9]);
                p.setSprint(v[10]);

                results.add(p);
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to parse GitHub CSV", e);
        }

        return results;
    }
}
