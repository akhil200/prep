package src;

import java.util.ArrayList;
import java.util.List;

public class AlertMonitoringSystem {
    private final List<Rule> rules = new ArrayList<>();

    public void addRule(Rule rule) {
        rules.add(rule);
    }

    public void ingest(Alert alert) {
        System.out.println("Ingesting: " + alert);
        for (Rule rule : rules) {
            if (rule.matches(alert)) {
                rule.record(alert);
                if (rule.isTriggered()) {
                    rule.executeActions(alert);
                }
            }
        }
    }
}
