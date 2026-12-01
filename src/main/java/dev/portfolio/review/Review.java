package dev.portfolio.review;

import java.util.List;
import java.util.Objects;

public record Review(String summary, List<Finding> findings) {

    public Review {
        requireText(summary);
        findings = List.copyOf(findings);
        if (findings.size() > 5) {
            throw new IllegalArgumentException("Expected at most five findings");
        }
    }

    public record Finding(Severity severity, String file, String issue, String suggestion) {
        public Finding {
            Objects.requireNonNull(severity);
            requireText(file);
            requireText(issue);
            requireText(suggestion);
        }
    }

    public enum Severity {
        HIGH, MEDIUM, LOW
    }

    private static void requireText(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Expected a non-blank string in the review");
        }
    }
}
