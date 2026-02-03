Notification System
FRs
- Send notifications to users via multiple channels like app,SMS,email etc.
- There is a categorisation of notification like P0,P1,P2 (Messages,Friend requests, alerts,events etc).
- User preferences need to be honoured and they can opt-out of the notifications.

- Multithreading solution for async Dispatching to handle scale efficiently.


Core Concepts/Tradeoffs.

- (Observer pattern v/s pubsub pattern),(Push v/s pull pattern) for notifications(triggered based on some event like youtube video upload).
- Respecting user preference and ability to opt-out?
- Notification types and channels - extensible design.
- Notification broker for async dispatch and routing.


🔹 Key Topics Covered:

* Users & Preferences – how users can subscribe/unsubscribe to notification types and manage preferences.
* Notification Types – handling messages, friend requests, system alerts, security alerts, and custom events.
* Notification Channels – designing Email, SMS, Push, and In-App channels with their own delivery logic.
* Publisher & NotificationBroker – using a central broker to manage subscriptions, dispatch notifications asynchronously, and route through correct channels.
* Personalization & Opt-out – customizing messages per user and respecting user opt-outs.
* Scalability & Extensibility – how the design supports new notification types and channels without major refactoring.

🔹 Entities we design:

* User – preferences, opt-out settings, delivery details
* Notification – type, content, metadata
* NotificationType & Enum – Message, FriendRequest, Alerts, Custom Events
* NotificationChannel – Email, SMS, Push, In-App
* Publisher & NotificationBroker – central dispatcher & lifecycle management

Discuss asynchronous dispatching using ExecutorService, retry handling, and future extensibility patterns.



