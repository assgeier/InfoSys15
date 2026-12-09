package ru.edu.pr12;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class BoundaryChecks {
    private static int failures;

    public static void main(String[] args) throws IOException {
        runAll();
        System.out.println(failures == 0 ? "ALL CHECKS PASS" : "FAILED: " + failures);
        System.exit(failures == 0 ? 0 : 1);
    }

    private static void runAll() throws IOException {
        NotificationService service = new NotificationService(new ChannelFactory());
        NotificationRequestParser parser = new NotificationRequestParser();

        expectSuccess("typical email", service, parser, "EMAIL;user@example.com;Meeting moved", true);
        expectSuccess("typical sms", service, parser, "SMS;+79990000000;Code 1234", true);
        expectSuccess("typical internal", service, parser, "INTERNAL;u-100;Task updated", true);
        expectSuccess("sms lower bound +1", service, parser, "SMS;+1;Code", true);
        expectSuccess("sms upper bound 15 digits", service, parser, "SMS;+123456789012345;Code", true);
        expectSuccess("sms above bound 16 digits", service, parser, "SMS;+1234567890123456;Code", false);
        expectSuccess("sms leading zero", service, parser, "SMS;+0123456;Code", false);
        expectSuccess("sms without plus", service, parser, "SMS;79990000000;Code", false);
        expectSuccess("email minimal valid", service, parser, "EMAIL;a@b.c;Hi", true);
        expectSuccess("email without dot in domain", service, parser, "EMAIL;a@b;Hi", false);
        expectSuccess("empty internal recipient", service, parser, "INTERNAL;;Hi", false);
        expectSuccess("blank message", service, parser, "INTERNAL;u-100;   ", false);
        expectDirect("null type", service, new NotificationRequest(null, "u-100", "Hi"), false);
        expectParseError("missing message field", parser, "EMAIL;user@example.com");
        expectParseError("unknown channel type", parser, "FAX;u-100;Hi");
        expectDuplicates("duplicate lines are sent independently", service, parser);
        expectFileRun("sample.csv: every row succeeds", service, parser);
    }

    private static void expectSuccess(String name, NotificationService service, NotificationRequestParser parser, String line, boolean expected) {
        NotificationResult result = service.notify(parser.parse(line));
        report(name, result.success() == expected, line + " -> " + result.success() + " (" + result.details() + ")");
    }

    private static void expectDirect(String name, NotificationService service, NotificationRequest request, boolean expected) {
        NotificationResult result = service.notify(request);
        report(name, result.success() == expected, result.success() + " (" + result.details() + ")");
    }

    private static void expectParseError(String name, NotificationRequestParser parser, String line) {
        try {
            parser.parse(line);
            report(name, false, line + " -> parsed without error");
        } catch (IllegalArgumentException e) {
            report(name, true, line + " -> " + e.getMessage());
        }
    }

    private static void expectDuplicates(String name, NotificationService service, NotificationRequestParser parser) {
        BatchProcessor processor = new BatchProcessor(service, parser);
        List<String> report = processor.process(List.of("SMS;+79990000000;Code 1", "SMS;+79990000000;Code 1"));
        boolean ok = report.size() == 2 && report.stream().allMatch(line -> line.endsWith("true sms"));
        report(name, ok, String.join(" | ", report));
    }

    private static void expectFileRun(String name, NotificationService service, NotificationRequestParser parser) throws IOException {
        List<String> lines = Files.readAllLines(Path.of("data/sample.csv"), StandardCharsets.UTF_8);
        List<String> report = new BatchProcessor(service, parser).process(lines);
        boolean ok = report.size() == 3 && report.stream().allMatch(line -> line.contains(": true "));
        report(name, ok, String.join(" | ", report));
    }

    private static void report(String name, boolean ok, String details) {
        if (!ok) {
            failures++;
        }
        System.out.println((ok ? "PASS " : "FAIL ") + name + ": " + details);
    }
}
