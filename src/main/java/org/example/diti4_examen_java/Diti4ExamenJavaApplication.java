package org.example.diti4_examen_java;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = {"org.example"})
@EnableScheduling
@EntityScan(basePackages = {"org.example.model", "org.example.diti4_examen_java.model"})
@EnableJpaRepositories(basePackages = {"org.example.repository", "org.example.diti4_examen_java.repository"})
public class Diti4ExamenJavaApplication {

    public static void main(String[] args) {
        SpringApplication.run(Diti4ExamenJavaApplication.class, args);
    }

}
