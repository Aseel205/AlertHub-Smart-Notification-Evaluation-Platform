package com.alerthub.loaderservice.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;



/*
    LoaderConfig is a configuration class that stores values you put inside application.properties
    Config ios spring boot means :  A class that stores settings, URLs, constants, or environment values so you don’t hardcode them inside your logic
 */



@Configuration
@Data
public class LoaderConfig {

    @Value("${loader.github.url}")
    private String githubUrl;

    @Value("${loader.jira.url}")
    private String jiraUrl;

    @Value("${loader.clickup.url}")
    private String clickupUrl;
}
