package src;

import java.time.Duration;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        AlertMonitoringSystem ams = new AlertMonitoringSystem();

        // Rule: 3+ CPU_HIGH alerts in 1 min -> EMAIL + SMS
        ams.addRule(new Rule("High CPU", "CPU_HIGH", Rule.WindowType.SLIDING, Duration.ofMinutes(1), 3)
            .addAction(Rule.ActionType.EMAIL)
            .addAction(Rule.ActionType.SMS));

        // Rule: 5+ MEMORY_CRITICAL in 2 min tumbling -> WEBHOOK
        ams.addRule(new Rule("Memory Critical", "MEMORY_CRITICAL", Rule.WindowType.TUMBLING, Duration.ofMinutes(2), 5)
            .addAction(Rule.ActionType.WEBHOOK));

        // Simulate
        System.out.println("=== CPU Alerts ===");
        for (int i = 0; i < 4; i++) {
            ams.ingest(new Alert("service-A", "CPU_HIGH", "CPU at 90%"));
            Thread.sleep(100);
        }

        System.out.println("\n=== Memory Alerts ===");
        for (int i = 0; i < 6; i++) {
            ams.ingest(new Alert("service-B", "MEMORY_CRITICAL", "Memory at 95%"));
            Thread.sleep(50);
        }
    }
}
