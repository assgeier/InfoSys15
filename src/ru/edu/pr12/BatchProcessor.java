package ru.edu.pr12;

import java.util.ArrayList;
import java.util.List;

public class BatchProcessor {
    private static final String HEADER = "type;recipient;message";

    private final NotificationService service;
    private final NotificationRequestParser parser;

    public BatchProcessor(NotificationService service, NotificationRequestParser parser) {
        this.service = service;
        this.parser = parser;
    }

    public List<String> process(List<String> lines) {
        List<String> report = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.isBlank() || HEADER.equals(line.trim())) {
                continue;
            }
            report.add(processLine(i + 1, line));
        }
        return report;
    }

    private String processLine(int number, String line) {
        try {
            NotificationResult result = service.notify(parser.parse(line));
            return "line " + number + ": " + result.success() + " " + result.details();
        } catch (IllegalArgumentException e) {
            return "line " + number + ": ERROR " + e.getMessage();
        }
    }
}
