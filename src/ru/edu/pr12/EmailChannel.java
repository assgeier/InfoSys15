package ru.edu.pr12;

import java.util.regex.Pattern;

public class EmailChannel implements NotificationChannel {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    public boolean supports(NotificationRequest r) {
        return r.recipient() != null && EMAIL_PATTERN.matcher(r.recipient()).matches();
    }

    public NotificationResult send(NotificationRequest r) {
        if (!supports(r)) {
            return new NotificationResult(false, "invalid recipient");
        }
        return new NotificationResult(true, "email");
    }
}
