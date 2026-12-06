package ca.venn.hometask.runner;

import ca.venn.hometask.model.LoadAttemptRequest;
import ca.venn.hometask.model.LoadAttemptResponse;
import ca.venn.hometask.service.VelocityLimitService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

/**
 * Command-line runner that streams NDJSON load attempts and writes accepted or declined results.
 */
@Component
@ConditionalOnProperty(name = "app.runner.enabled", havingValue = "true", matchIfMissing = true)
public class FileProcessorRunner implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(FileProcessorRunner.class);

    private final VelocityLimitService service;
    private final ObjectMapper objectMapper;
    private final Resource inputResource;
    private final Path outputPath;

    public FileProcessorRunner(
            VelocityLimitService service,
            ObjectMapper objectMapper,
            @Value("${app.input-file:classpath:input.txt}") Resource inputResource,
            @Value("${app.output-file:output.txt}") String outputFile
    ) {
        this.service = service;
        this.objectMapper = objectMapper;
        this.inputResource = inputResource;
        this.outputPath = Path.of(outputFile);
    }

    /**
     * Streams JSON load attempts from the input resource and writes results to the output file.
     *
     * @param args command-line arguments passed to the application
     * @throws Exception if opening or writing input/output streams fails
     */
    @Override
    public void run(String... args) throws Exception {
        if (!inputResource.exists()) {
            logger.error("Input resource not found at {}. Skipping file processing.", inputResource.getDescription());
            return;
        }
        logger.info("Started processing file at {}.", inputResource.getDescription());
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(inputResource.getInputStream(), StandardCharsets.UTF_8));
             BufferedWriter writer = Files.newBufferedWriter(outputPath, StandardCharsets.UTF_8)) {

            String currentLine;
            int lineNumber = 0;
            while ((currentLine = reader.readLine()) != null) {
                lineNumber++;
                if (currentLine.isBlank()) continue;

                try {
                    LoadAttemptRequest request = objectMapper.readValue(currentLine, LoadAttemptRequest.class);
                    Optional<LoadAttemptResponse> response = service.processLoadAttempt(request);

                    if (response.isPresent()) {
                        String jsonOut = objectMapper.writeValueAsString(response.get());
                        writer.write(jsonOut);
                        writer.newLine();
                    }
                } catch (Exception e) {
                    logger.error("Failed to process currentLine {}: {}", lineNumber, currentLine, e);
                }
            }
            logger.info("Completed processed {} lines. Results are available in output.txt file", lineNumber);
        }
    }
}