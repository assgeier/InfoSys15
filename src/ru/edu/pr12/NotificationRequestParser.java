package ru.edu.pr12;

import java.util.Locale;

public class NotificationRequestParser {
    private static final int FIELD_COUNT = 3;

    public NotificationRequest parse(String line) {
        if (line == null || line.isBlank()) {
            throw new IllegalArgumentException("empty line");
        }
        String[] parts = line.split(";", FIELD_COUNT);
        if (parts.length < FIELD_COUNT) {
            throw new IllegalArgumentException("expected 3 fields: type;recipient;message");
        }
        return new NotificationRequest(parseType(parts[0].trim()), parts[1].trim(), parts[2]);
    }

    private ChannelType parseType(String value) {
        try {
            return ChannelType.valueOf(value.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("unknown channel type: " + value);
        }
    }
}
