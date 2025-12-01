package com.example.bajaj.bajaj_challenge;

import com.example.bajaj.bajaj_challenge.service.WebhookService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class BajajChallengeApplication {

    public static void main(String[] args) {
        SpringApplication.run(BajajChallengeApplication.class, args);
    }

    @Bean
    CommandLineRunner run(WebhookService service) {
        return args -> {
            service.startProcess();
        };
    }
}
