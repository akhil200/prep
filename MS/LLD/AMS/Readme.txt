Design a sophisticated Alert Monitoring System capable of receiving and processing alerts from various services within an ecosystem. The system should analyze these alerts based on predefined rules, which include sliding windows, tumbling windows, thresholds, and time constraints. Upon matching specific conditions, the system must trigger corresponding actions such as sending emails, SMS, or other notifications.

The primary focus will be on illustrating your design approach, highlighting the application of SOLID principles and other design patterns to justify your choices. The designed system should emphasize extensibility, allowing for easy adaptation to new requirements or changes in the environment. Testability is another critical aspect, with the expectation that the system can be validated against a set of test cases provided during the review. Additionally, the design should facilitate ease of use, ensuring that new users can efficiently interact with the system without a steep learning curve.

## Functional Requirements

1. System shall ingest alerts from multiple services via a unified interface
2. System shall support defining rules with sliding window (e.g., 5 alerts in last 10 mins)
3. System shall support defining rules with tumbling window (e.g., 5 alerts per 10-min bucket)
4. System shall support threshold-based conditions (count >= N, rate > X/min)
5. System shall trigger configurable actions (Email, SMS, Webhook) when rules match

## Data Model & Entity Responsibilities

### Data Flow
```
[Services] --> Alert --> AlertIngestionService --> RuleEngine --> [Rule + Window + Condition]
                                                        |
                                                        v (if matched)
                                                   ActionExecutor --> [EmailAction / SMSAction / WebhookAction]
```

### Core Entities

1. **Alert** (Immutable Value Object)
   - Responsibility: Represents a single event from a service
   - Fields: id, serviceId, alertType, severity, message, timestamp, metadata (Map)

2. **Rule** (Configuration Entity)
   - Responsibility: Defines WHAT to monitor and WHAT action to take
   - Fields: id, name, alertType, window, condition, actions (List)
   - Owns: Window (composition), Condition, Actions

3. **Window** (Strategy - Interface)
   - Responsibility: Manages time-based alert aggregation
   - Implementations:
     a) SlidingWindow - continuous rolling window (last N minutes)
     b) TumblingWindow - fixed non-overlapping buckets
   - Methods: addAlert(), getAlertCount(), getAlertsInWindow()

4. **Condition** (Strategy - Interface)
   - Responsibility: Evaluates if threshold is breached
   - Implementations:
     a) CountCondition - count >= threshold
     b) RateCondition - alerts/min > threshold
   - Method: evaluate(Window) -> boolean

5. **Action** (Strategy - Interface)
   - Responsibility: Executes notification when rule triggers
   - Implementations: EmailAction, SMSAction, WebhookAction
   - Method: execute(Alert, Rule)

### Orchestration Entities

6. **AlertIngestionService** (Entry Point)
   - Responsibility: Receives alerts, validates, routes to RuleEngine
   - Method: ingest(Alert)

7. **RuleEngine** (Core Processor)
   - Responsibility: Evaluates alerts against all registered rules
   - Holds: List<Rule>
   - Method: process(Alert) -> evaluates each rule's window + condition

8. **ActionExecutor** (Dispatcher)
   - Responsibility: Executes actions with rate-limiting/deduplication
   - Method: execute(List<Action>, Alert, Rule)


Alert - metric,time range,window type,threshold.


System - IngestionService, List<Alert> , Map<metrics,Policy>,
         ingestData() - calls capture data,
Evaluation Engine

Notification Service.

IngestionService - captureData() - based on data, creates an alert and returns it.


Main - ingestData(serviceName,metricName,value, startTime,endTime)