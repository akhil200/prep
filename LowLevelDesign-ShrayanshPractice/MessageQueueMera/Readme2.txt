Requirements
It should support multiple topics where messages can be published.
Publisher should be able to publish a message to a particular topic.
Subscribers should be able to subscribe to a topic.
Whenever a message is published to a topic, all the subscribers, who are subscribed to that topic, should receive the message.
Subscribers should be able to run in parallel

Implementation
createTopic(topicName) -> topicId
subscribe(topicId, subscriber) -> boolean
publish(topicId, message) -> boolean
readOffset(topidId, subscriber, offset) -> boolean



Problem Statement: The goal is to build a queue where publishers can send messages to topics, and multiple subscribers can receive these messages in parallel. A key feature is the ability to reset a subscriber's offset to re-process past messages (0:39).
Core Classes: The design includes a Queue class (the main interface), a Topic class (to store messages and subscribers for a specific topic), an ISubscriber interface (defining how subscribers consume messages), a TopicSubscriber class (to track a subscriber's offset within a topic), and a SubscriberWorker (a thread responsible for processing messages for a single subscriber on a given topic) (6:48).
Multi-threading: Each subscriber runs in its own SubscriberWorker thread to allow parallel processing of messages across different subscribers (16:19). The system uses AtomicInteger for offsets and Java's wait() and notify() methods to manage when SubscriberWorker threads sleep (when no messages are available) and wake up (when new messages arrive) (18:09, 21:49).
Offset Reset: The resetOffset functionality allows a subscriber to go back and re-consume messages from a specific point in the past, which is supported by storing all messages in the Topic and using compareAndSet in the AtomicInteger for the offset to handle concurrent updates (4:44, 19:43).


The video discusses several key entities and their data models for building the message queue:

Queue: This is the top-level class that exposes the main APIs for the message queue system. It manages a collection of TopicHandler (or TopicProcessor) objects, one for each topic (6:53, 13:06).
Topic: Represents a specific channel where messages are published. It has:
topicName (String)
id (String, for unique identification)
messages (List of Message, to store all published messages for replayability)
subscribers (List of ISubscriber, indicating who is subscribed to this topic) (9:30).
ISubscriber: An interface that defines the contract for any subscriber. It includes methods like getId() and consume(Message message) (8:19).
Message: A simple data object representing the content published to a topic. (Its specific fields aren't detailed but implied to be a String or similar payload).
TopicSubscriber: This is a wrapper class that combines an ISubscriber with its offset within a specific topic. The offset is an AtomicInteger to handle multi-threading safely (15:11, 15:49).
TopicHandler / TopicProcessor: An internal class responsible for managing a single Topic (12:18). It contains SubscriberWorker objects for each subscriber on its topic (16:06).
SubscriberWorker: This class encapsulates the logic for an individual subscriber consuming messages from a topic in its own thread. It maintains the TopicSubscriber and the Topic itself (18:24).


The video follows a multi-threaded publish-subscribe (pub-sub) model approach to design the message queue. Here's a breakdown of the key aspects:

Centralized Queue with Topics: The system is built around a main Queue object that allows the creation of distinct topics (2:15). Publishers send messages to specific topics (2:43), and subscribers register for particular topics to receive messages (3:09).
Persistence of Messages: All messages published to a topic are stored (e.g., in a list within the Topic class) (9:53). This is crucial to support the "reset offset" functionality, allowing subscribers to re-process historical messages from any point (4:44).
Parallel Subscriber Processing: To achieve high performance and concurrency, each subscriber on a topic is assigned its own dedicated SubscriberWorker thread (16:19). This ensures that multiple subscribers can consume messages in parallel, rather than waiting for each other (6:23).
Thread Synchronization and Communication:
Offset Management: Each TopicSubscriber maintains its own offset using an AtomicInteger to track the last message it processed. This ensures thread-safe updates to the offset, especially when dealing with concurrent reads and writes or offset resets (15:49, 19:43).
Producer-Consumer Pattern (Wait/Notify): SubscriberWorker threads use Java's wait() and notify() mechanisms (21:11, 21:49). A worker thread will wait() (sleep) if there are no new messages to process and will be notified() (woken up) by the TopicHandler when a new message arrives.
Lazy Worker Creation: SubscriberWorker instances are created only when a subscriber first needs to process a message (17:27), optimizing resource usage.

The video details the implementation through several classes and their interactions:

Queue Class (6:53): This is the main entry point, exposing APIs like:

createTopic(String topicName): Creates a new Topic and an associated TopicHandler (renamed from TopicProcessor by the speaker at 13:02) to manage it. These handlers are stored in a map.
subscribe(ISubscriber subscriber, Topic topic): Adds a subscriber to a topic's list of subscribers and initializes a TopicSubscriber object for it with an initial offset of 0.
publish(Topic topic, Message message): Adds the message to the Topic's message list. It then spawns a new thread to tell the TopicHandler to start publishing this message to all its subscribers (14:23).
resetOffset(Topic topic, ISubscriber subscriber, Integer offset): Allows changing a subscriber's current offset within a specific topic.
Topic Class (9:30):

Stores topicName, id, a List (all messages published to it), and a List.
Methods like addMessage() and addSubscriber() control modifications to its internal lists (11:14). (The video notes a TODO for making the message list immutable when exposed via a getter at 11:46).
ISubscriber Interface (8:19): Defines two methods that concrete subscriber implementations must provide:

getId(): Returns the unique ID of the subscriber.
consume(Message message): The method where the subscriber processes a received message. The example uses a SleepingSubscriber that just logs and sleeps (23:52).
TopicSubscriber Class (15:11):

Wraps an ISubscriber instance.
Holds an AtomicInteger offset to keep track of the next message index the subscriber needs to process for that specific topic (15:49). This atomic integer helps manage concurrency safely.
TopicHandler Class (12:18):

Responsible for a single topic. It manages the SubscriberWorker for each subscriber on that topic.
Its startPublishing() method iterates through all TopicSubscriber objects for its topic and calls startWorker() on each.
SubscriberWorker Class (18:24):

Each instance runs in its own dedicated thread, processing messages for a single TopicSubscriber on a specific Topic.
It contains a continuous run() loop (implied to be in a Thread or Runnable).
Consumption Logic: It fetches the current offset from TopicSubscriber. If offset is greater than or equal to the total messages in the Topic, it calls wait() to put the thread to sleep (19:00). Otherwise, it retrieves the message at the current offset from the Topic and calls the ISubscriber's consume() method.
Offset Increment: After consuming a message, it attempts to increment the TopicSubscriber's offset using compareAndSet() (19:43). This is crucial: it only increments if the offset hasn't been changed by another operation (like a resetOffset) in the meantime.
wakeIfNeeded() (21:42): This method (called by TopicHandler when new messages arrive) calls notify() on the SubscriberWorker object to wake up its sleeping thread.


Based on the video's discussion of a multi-threaded message queue, here are some common follow-up considerations or potential next steps for development:

Error Handling and Retries: How would the system handle cases where a subscriber fails to process a message? Would there be a retry mechanism, a dead-letter queue, or error logging?
Message Acknowledgement: Currently, message consumption is assumed successful. How would an explicit acknowledgment (ACK) mechanism be implemented, ensuring a message is only marked as processed after successful consumption?
Scalability Beyond a Single JVM: The current design is in-memory and within a single Java Virtual Machine. How would you scale this system across multiple machines or introduce distributed persistence for messages?
Load Balancing and Consumer Groups: If multiple instances of the same subscriber are consuming from a topic, how would you ensure messages are distributed among them without duplication (i.e., consumer groups)?
Security: How would you implement authentication and authorization for publishers and subscribers accessing topics?

Monitoring and Metrics: What kind of metrics would you collect (e.g., messages published, messages consumed, latency, error rates) to monitor the queue's health and performance?

Message Ordering Guarantees: Does the system guarantee strict message order for a single subscriber? (The current design implies it does, but it's a good point to confirm or elaborate on).

Resources - 
https://github.com/anomaly2104/low-level-design-messaging-queue-pub-sub/blob/main/problem-statement.md
https://www.youtube.com/watch?v=4BEzgPlLKTo


https://www.youtube.com/watch?v=rhybuOqsbD8
https://github.com/ninjakx/LLD-kafka


