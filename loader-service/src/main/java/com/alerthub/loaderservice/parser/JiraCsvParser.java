package com.alerthub.loaderservice.parser;

import com.alerthub.loaderservice.entity.PlatformInformation;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.FileReader;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class JiraCsvParser {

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

                p.setOwnerId(v[1]);        // manager / reporter
                p.setTaskNumber(v[2]);     // issue key
                p.setLabel(v[3]);           // label
                p.setDeveloperId(v[4]);    // developer_id
                p.setTaskPoint(v[5]);      // story points
                p.setSprint(v[6]);          // sprint
                p.setTag(v[7]);             // type
                p.setEnvironment(v[8]);     // environment
                p.setUserStory(v[9]);      // user story

                results.add(p);
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to parse Jira CSV", e);
        }

        return results;
    }
}
