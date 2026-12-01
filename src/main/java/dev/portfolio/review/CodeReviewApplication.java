package dev.portfolio.review;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class CodeReviewApplication {

    private static final int MAX_DIFF_BYTES = 8_000;
    private static final String USAGE = "Usage: java -jar <agent.jar> <diff-file|->";

    public static void main(String[] args) {
        int exitCode = run(args);
        if (exitCode != 0) {
            System.exit(exitCode);
        }
    }

    private static int run(String[] args) {
        if (args.length == 1 && "--help".equals(args[0])) {
            System.out.println(USAGE);
            return 0;
        }
        if (args.length != 1) {
            System.err.println(USAGE);
            return 2;
        }

        String diff;
        try (InputStream input = "-".equals(args[0]) ? System.in : Files.newInputStream(Path.of(args[0]))) {
            byte[] bytes = input.readNBytes(MAX_DIFF_BYTES + 1);
            if (bytes.length > MAX_DIFF_BYTES) {
                System.err.printf("Diff exceeds %,d bytes. Select fewer changed files and try again.%n", MAX_DIFF_BYTES);
                return 2;
            }
            diff = new String(bytes, StandardCharsets.UTF_8);
        }
        catch (IOException | IllegalArgumentException error) {
            System.err.println("Could not read the diff: " + error.getMessage());
            return 2;
        }

        if (diff.isBlank()) {
            return print(new Review("No changes to review.", List.of()));
        }
        if (!diff.startsWith("diff --git ") || diff.lines().noneMatch(line -> line.startsWith("@@ "))) {
            System.err.println("Expected a text patch in unified Git diff format.");
            return 2;
        }

        try (ConfigurableApplicationContext context = SpringApplication.run(
                CodeReviewApplication.class, "--debug=false", "--trace=false")) {
            return print(context.getBean(DiffReviewer.class).review(diff));
        }
        catch (RuntimeException error) {
            System.err.println("Review failed. Check that Ollama is running and the configured model is installed.");
            System.err.println("Error type: " + error.getClass().getSimpleName());
            return 1;
        }
    }

    private static int print(Review review) {
        try {
            System.out.println(new ObjectMapper().writerWithDefaultPrettyPrinter().writeValueAsString(review));
            return 0;
        }
        catch (IOException error) {
            System.err.println("Could not serialize the review.");
            return 1;
        }
    }
}
