package src;

import java.time.Instant;

public class Alert {
    private final String serviceId;
    private final String alertType;
    private final String message;
    private final Instant timestamp;

    public Alert(String serviceId, String alertType, String message) {
        this.serviceId = serviceId;
        this.alertType = alertType;
        this.message = message;
        this.timestamp = Instant.now();
    }

    public String getAlertType() { return alertType; }
    public Instant getTimestamp() { return timestamp; }

    @Override
    public String toString() {
        return String.format("[%s] %s: %s", serviceId, alertType, message);
    }
}
