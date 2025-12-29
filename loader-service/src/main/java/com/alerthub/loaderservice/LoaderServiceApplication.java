package com.alerthub.loaderservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling   // ✅ enables scheduler support
public class LoaderServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(LoaderServiceApplication.class, args);
    }


}
