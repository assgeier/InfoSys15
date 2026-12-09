package ru.edu.pr12;

import java.util.Objects;

public class NotificationService {
    private final ChannelFactory factory;

    public NotificationService(ChannelFactory factory) {
        this.factory = Objects.requireNonNull(factory, "factory");
    }

    public NotificationResult notify(NotificationRequest r) {
        String error = checkRequest(r);
        if (error != null) {
            return new NotificationResult(false, error);
        }
        NotificationChannel channel = factory.get(r.type());
        if (!channel.supports(r)) {
            return new NotificationResult(false, "invalid recipient");
        }
        return channel.send(r);
    }

    private String checkRequest(NotificationRequest r) {
        if (r == null) {
            return "request is null";
        }
        if (r.type() == null) {
            return "channel type is null";
        }
        if (r.message() == null || r.message().isBlank()) {
            return "empty message";
        }
        return null;
    }
}
