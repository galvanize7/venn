package ca.venn.hometask;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the velocity-limiter Spring Boot command-line application.
 */
@SpringBootApplication
public class Main {

    /**
     * Starts the Spring Boot CLI application context.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
    }

}
