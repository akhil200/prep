package src;

import java.time.Duration;
import java.time.Instant;
import java.util.LinkedList;
import java.util.List;

public class Rule {
    public enum WindowType { SLIDING, TUMBLING }
    public enum ActionType { EMAIL, SMS, WEBHOOK }

    private final String name;
    private final String alertType;
    private final WindowType windowType;
    private final Duration windowSize;
    private final int threshold;
    private final List<ActionType> actions;

    private final LinkedList<Alert> alerts = new LinkedList<>();
    private Instant windowStart = Instant.now();

    public Rule(String name, String alertType, WindowType windowType, Duration windowSize, int threshold) {
        this.name = name;
        this.alertType = alertType;
        this.windowType = windowType;
        this.windowSize = windowSize;
        this.threshold = threshold;
        this.actions = new LinkedList<>();
    }

    public Rule addAction(ActionType action) {
        actions.add(action);
        return this;
    }

    public boolean matches(Alert alert) {
        return alertType.equals(alert.getAlertType());
    }

    public void record(Alert alert) {
        cleanup();
        alerts.add(alert);
    }

    public boolean isTriggered() {
        return alerts.size() >= threshold;
    }

    public void executeActions(Alert alert) {
        for (ActionType action : actions) {
            System.out.println("[" + action + "] Rule '" + name + "' triggered by: " + alert);
        }
    }

    private void cleanup() {
        Instant now = Instant.now();
        if (windowType == WindowType.SLIDING) {
            Instant cutoff = now.minus(windowSize);
            while (!alerts.isEmpty() && alerts.peekFirst().getTimestamp().isBefore(cutoff)) {
                alerts.pollFirst();
            }
        } else { // TUMBLING
            if (now.isAfter(windowStart.plus(windowSize))) {
                alerts.clear();
                windowStart = now;
            }
        }
    }
}
