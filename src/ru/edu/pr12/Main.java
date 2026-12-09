package ru.edu.pr12;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class Main {
    public static void main(String[] args) throws IOException {
        Path file = Path.of(args.length > 0 ? args[0] : "data/sample.csv");
        BatchProcessor processor = new BatchProcessor(
                new NotificationService(new ChannelFactory()),
                new NotificationRequestParser());
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        processor.process(lines).forEach(System.out::println);
    }
}
