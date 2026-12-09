package ru.edu.pr12;

import java.util.regex.Pattern;

public class SmsChannel implements NotificationChannel {
    private static final int MAX_DIGITS = 15;
    private static final Pattern E164_PATTERN = Pattern.compile("^\\+[1-9]\\d{0," + (MAX_DIGITS - 1) + "}$");

    public boolean supports(NotificationRequest r) {
        return r.recipient() != null && E164_PATTERN.matcher(r.recipient()).matches();
    }

    public NotificationResult send(NotificationRequest r) {
        if (!supports(r)) {
            return new NotificationResult(false, "invalid recipient");
        }
        return new NotificationResult(true, "sms");
    }
}
