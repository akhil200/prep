
Design a thread‑safe, topic‑based message broker that supports publish‑subscribe semantics. The broker should allow multiple publishers and subscribers to operate concurrently and enable subscribers to replay messages by resetting their offset.

Maintain a separate queue for each topic.
Publishers can publish a message to a specific topic.
Subscribers can subscribe to one or more topics and should receive every message published to those topics after they subscribe.
When a message is published to a topic, all active subscribers of that topic must receive the message.
Each subscriber tracks its own offset per topic; the broker must provide an operation to reset a subscriber’s offset to any previous position so the subscriber can re‑read messages.
The system must handle concurrent publish and subscribe operations safely, ensuring no race conditions or data corruption.
Subscribers should be able to consume messages in parallel without blocking each other.
Assume messages are simple strings; persistence, replication, and fault tolerance are out of scope.



Components
Producer, message, broker(manager server software that receives messages from producers and manages their storage and delivery),
channel/buffer, Consumer.

  ---
  Quick Mental Model

  Publisher --> Topic --> [Message List]
                                |
                      [TopicSubscriber1 (offset=5)]  --> SubscriberWorker1 (thread)
                      [TopicSubscriber2 (offset=3)]  --> SubscriberWorker2 (thread)

  Each subscriber has independent offset, enabling replay and parallel consumption.

basic class structure

 Class Structure

  ├── Broker (main entry point)
  │   ├── createTopic()
  │   ├── publish()
  │   ├── subscribe()
  │   └── resetOffset()
  │
  ├── Topic
  │   ├── id, name
  │   ├── List<Message> messages
  │   └── List<TopicSubscriber> subscribers
  │
  ├── Message
  │   └── id, content, timestamp
  │
  ├── ISubscriber (interface)
  │   ├── getId()
  │   └── consume(Message msg)
  │
  ├── TopicSubscriber
  │   ├── ISubscriber subscriber
  │   └── AtomicInteger offset
  │
  └── SubscriberWorker (Runnable)
      ├── TopicSubscriber
      ├── Topic
      └── run() → consume loop with wait/notify

  ---
  Sample Flow to Walk Through

  1. broker.createTopic("orders")           → Topic created
  2. broker.subscribe("orders", subA)       → TopicSubscriber created, offset=0
  3. broker.subscribe("orders", subB)       → Another TopicSubscriber, offset=0
  4. broker.publish("orders", "msg1")       → Message added, workers notified
  5. subA consumes msg1, offset → 1
  6. subB consumes msg1, offset → 1
  7. broker.resetOffset("orders", subA, 0)  → subA replays from beginning

  ---

  ---
  Wait/Notify for Thread Communication

  What: Worker threads sleep when no messages available, wake up when new message published.

  Worker Thread                    Publisher Thread
  ─────────────                    ────────────────
       │                                  │
       ▼                                  │
  offset >= size?                         │
       │ Yes                              │
       ▼                                  │
    wait() ◄──────────────────────── notify()
       │                                  ▲
       │                                  │
       └────────────────────────── publish(msg)

  Why It Matters:
  - CPU efficient - no busy waiting/polling
  - Threads only run when work exists
  - Classic producer-consumer synchronization

 Core Components
  ┌──────────────────┬─────────────────────────────────────────────────────────────────────────────────┐
  │    Component     │                                 Responsibility                                  │
  ├──────────────────┼─────────────────────────────────────────────────────────────────────────────────┤
  │ Broker/Queue     │ Central coordinator exposing APIs: createTopic, publish, subscribe, resetOffset │
  ├──────────────────┼─────────────────────────────────────────────────────────────────────────────────┤
  │ Topic            │ Logical channel holding messages + list of subscribers                          │
  ├──────────────────┼─────────────────────────────────────────────────────────────────────────────────┤
  │ Message          │ Payload (string/object) published to a topic                                    │
  ├──────────────────┼─────────────────────────────────────────────────────────────────────────────────┤
  │ TopicSubscriber  │ Wrapper binding a subscriber to a topic with its own offset                     │
  ├──────────────────┼─────────────────────────────────────────────────────────────────────────────────┤
  │ SubscriberWorker │ Dedicated thread per subscriber for parallel consumption                        │


  tradeoffs
  ---
 Message Storage: In-Memory List

  - Pro: Simple, enables offset reset/replay
  - Con: Memory grows unbounded; no persistence

  Production consideration: Use log-structured storage (append-only file), retention policies, or compaction.

  ---

  Push vs Pull Model
  ┌────────────────────┬───────────────────────────────────┬──────────────────────────────────────────────────────┐
  │       Model        │           How it works            │                       Tradeoff                       │
  ├────────────────────┼───────────────────────────────────┼──────────────────────────────────────────────────────┤
  │ Push (this design) │ Broker wakes workers via notify() │ Low latency, but broker manages all state            │
  ├────────────────────┼───────────────────────────────────┼──────────────────────────────────────────────────────┤
  │ Pull (Kafka-like)  │ Consumer polls for new messages   │ Consumer controls pace, easier backpressure handling │
  └────────────────────┴───────────────────────────────────┴──────────────────────────────────────────────────────┘
  ---

 ---
  3. Wait/Notify vs BlockingQueue
  ┌────────────────┬───────────────────────────────────┬─────────────────────────────────┐
  │     Aspect     │          wait()/notify()          │          BlockingQueue          │
  ├────────────────┼───────────────────────────────────┼─────────────────────────────────┤
  │ API            │ Low-level, manual sync            │ High-level, clean API           │
  ├────────────────┼───────────────────────────────────┼─────────────────────────────────┤
  │ Error Prone    │ Yes (spurious wakeups, lock mgmt) │ No, handles internally          │
  ├────────────────┼───────────────────────────────────┼─────────────────────────────────┤
  │ Flexibility    │ Full control over behavior        │ Less flexible                   │
  ├────────────────┼───────────────────────────────────┼─────────────────────────────────┤
  │ Offset Reset   │ Easy - just set offset, notify    │ Harder - queue already consumed │
  ├────────────────┼───────────────────────────────────┼─────────────────────────────────┤
  │ Message Replay │ Supported via offset              │ Not natural fit                 │
  └────────────────┴───────────────────────────────────┴─────────────────────────────────┘
  Recommendation: Use wait/notify for this design because offset-based replay is required.

  ------


Message Queue - Core Functionalities & Implementation

  ---
  1. Create Topic

  What: Create a new topic where messages can be published.

  Implementation:
  // Broker.java
  Map<String, Topic> topics = new ConcurrentHashMap<>();

  public Topic createTopic(String topicName) {
      String topicId = UUID.randomUUID().toString();
      Topic topic = new Topic(topicId, topicName);
      topics.put(topicId, topic);
      return topic;
  }

  Key Points:
  - Use ConcurrentHashMap for thread-safe topic storage
  - Generate unique ID for each topic

  ---
  2. Subscribe to Topic

  What: Register a subscriber to receive messages from a topic.

  Implementation:
  // Broker.java
  public void subscribe(String topicId, ISubscriber subscriber) {
      Topic topic = topics.get(topicId);
      TopicSubscriber topicSubscriber = new TopicSubscriber(subscriber);
      topic.addSubscriber(topicSubscriber);

      // Create and start worker thread for this subscriber
      SubscriberWorker worker = new SubscriberWorker(topic, topicSubscriber);
      new Thread(worker).start();
  }

  // TopicSubscriber.java
  public class TopicSubscriber {
      private final ISubscriber subscriber;
      private final AtomicInteger offset = new AtomicInteger(0);

      // getters, constructor
  }

  Key Points:
  - Wrap subscriber in TopicSubscriber to track offset independently
  - Start a dedicated worker thread per subscriber
  - AtomicInteger for thread-safe offset management

  ---
  3. Publish Message

  What: Add a message to a topic and notify all subscribers.

  Implementation:
  // Broker.java
  public void publish(String topicId, String content) {
      Topic topic = topics.get(topicId);
      Message message = new Message(content);
      topic.addMessage(message);

      // Wake up all subscriber workers
      for (TopicSubscriber ts : topic.getSubscribers()) {
          synchronized (ts) {
              ts.notify();  // wake sleeping worker
          }
      }
  }

  // Topic.java
  private final List<Message> messages = new ArrayList<>();

  public synchronized void addMessage(Message msg) {
      messages.add(msg);
  }

  public synchronized List<Message> getMessages() {
      return Collections.unmodifiableList(messages);
  }

  Key Points:
  - Synchronize message list modifications
  - Notify all workers after adding message
  - Return unmodifiable list to prevent external mutation

  ---
  4. Consume Messages (Worker Thread)

  What: Each subscriber consumes messages independently in its own thread.

  Implementation:
  // SubscriberWorker.java
  public class SubscriberWorker implements Runnable {
      private final Topic topic;
      private final TopicSubscriber topicSubscriber;

      @Override
      public void run() {
          while (true) {
              int currentOffset = topicSubscriber.getOffset().get();

              // Wait if no new messages
              while (currentOffset >= topic.getMessages().size()) {
                  synchronized (topicSubscriber) {
                      try {
                          topicSubscriber.wait();
                      } catch (InterruptedException e) {
                          Thread.currentThread().interrupt();
                          return;
                      }
                  }
                  currentOffset = topicSubscriber.getOffset().get();
              }

              // Consume message
              Message msg = topic.getMessages().get(currentOffset);
              topicSubscriber.getSubscriber().consume(msg);

              // Increment offset using CAS
              topicSubscriber.getOffset().compareAndSet(currentOffset, currentOffset + 1);
          }
      }
  }

  Key Points:
  - wait() when offset >= message count (no new messages)
  - notify() from publish wakes this thread
  - compareAndSet ensures offset only advances if not reset concurrently

  ---
  5. Reset Offset (Replay)

  What: Allow subscriber to re-consume messages from a specific position.

  Implementation:
  // Broker.java
  public void resetOffset(String topicId, String subscriberId, int newOffset) {
      Topic topic = topics.get(topicId);

      for (TopicSubscriber ts : topic.getSubscribers()) {
          if (ts.getSubscriber().getId().equals(subscriberId)) {
              ts.getOffset().set(newOffset);

              // Wake worker to start consuming from new offset
              synchronized (ts) {
                  ts.notify();
              }
              break;
          }
      }
  }

  Key Points:
  - Directly set new offset value
  - Notify worker to wake up and consume from new position
  - CAS in worker ensures old consume doesn't overwrite reset

  ---

  Mechanism
  wait and notify()

   What wait() Does Internally

    1. Releases the lock (so others can acquire it)
    2. Sleeps until notify() is called
    3. Re-acquires the lock before returning

    synchronized (topicSubscriber) {      // acquire lock
        topicSubscriber.wait();           // release lock + sleep + re-acquire
        // continues here with lock held
    }

    ---
    The Matching notify() in Broker

    // Broker.java - publish()
    synchronized (ts) {      // must hold same lock
        ts.notify();         // wakes one waiting thread
    }

    Both wait() and notify() must synchronize on the same object.

    ---
    Summary
    ┌─────────────────────────────────────┬────────────────────────────────────────────────────┐
    │             Requirement             │                       Reason                       │
    ├─────────────────────────────────────┼────────────────────────────────────────────────────┤
    │ synchronized before wait()          │ Java language rule                                 │
    ├─────────────────────────────────────┼────────────────────────────────────────────────────┤
    │ Same object for wait() and notify() │ They share the same monitor                        │
    ├─────────────────────────────────────┼────────────────────────────────────────────────────┤
    │ Lock released during wait()         │ Allows publisher to acquire lock and call notify() │
    ├─────────────────────────────────────┼────────────────────────────────────────────────────┤
    │ Lock re-acquired after wakeup       │ Thread continues safely                            │
    └─────────────────────────────────────┴────────────────────────────────────────────────────┘

    other mechanism
    locks and conditions
    semaphore
 Implementation Comparison: wait/notify vs Lock/Condition vs Semaphore

  ---
  TopicSubscriber Changes

  // ═══════════════════════════════════════════════════════════════
  // WAIT/NOTIFY - No extra fields needed
  // ═══════════════════════════════════════════════════════════════
  public class TopicSubscriber {
      private final String id;
      private final AtomicInteger offset;
      // Uses object's intrinsic lock (every Java object has one)
  }

  // ═══════════════════════════════════════════════════════════════
  // LOCK/CONDITION - Add Lock + Condition
  // ═══════════════════════════════════════════════════════════════
  public class TopicSubscriber {
      private final String id;
      private final AtomicInteger offset;
      private final Lock lock = new ReentrantLock();
      private final Condition condition = lock.newCondition();
  }

  // ═══════════════════════════════════════════════════════════════
  // SEMAPHORE - Add Semaphore
  // ═══════════════════════════════════════════════════════════════
  public class TopicSubscriber {
      private final String id;
      private final AtomicInteger offset;
      private final Semaphore semaphore = new Semaphore(0);
  }

  ---
  SubscriberWorker - Waiting for Messages

  // ═══════════════════════════════════════════════════════════════
  // WAIT/NOTIFY
  // ═══════════════════════════════════════════════════════════════
  while (currentOffset >= topic.getMessages().size()) {
      synchronized (topicSubscriber) {
          topicSubscriber.wait();
      }
      currentOffset = topicSubscriber.getOffset().get();
  }

  // ═══════════════════════════════════════════════════════════════
  // LOCK/CONDITION
  // ═══════════════════════════════════════════════════════════════
  while (currentOffset >= topic.getMessages().size()) {
      topicSubscriber.getLock().lock();
      try {
          topicSubscriber.getCondition().await();
      } finally {
          topicSubscriber.getLock().unlock();
      }
      currentOffset = topicSubscriber.getOffset().get();
  }

  // ═══════════════════════════════════════════════════════════════
  // SEMAPHORE
  // ═══════════════════════════════════════════════════════════════
  while (currentOffset >= topic.getMessages().size()) {
      topicSubscriber.getSemaphore().acquire();
      currentOffset = topicSubscriber.getOffset().get();
  }

  ---
  Broker - Signaling Subscribers

  // ═══════════════════════════════════════════════════════════════
  // WAIT/NOTIFY
  // ═══════════════════════════════════════════════════════════════
  for (TopicSubscriber ts : topic.getSubscribers()) {
      synchronized (ts) {
          ts.notify();
      }
  }

  // ═══════════════════════════════════════════════════════════════
  // LOCK/CONDITION
  // ═══════════════════════════════════════════════════════════════
  for (TopicSubscriber ts : topic.getSubscribers()) {
      ts.getLock().lock();
      try {
          ts.getCondition().signal();
      } finally {
          ts.getLock().unlock();
      }
  }

  // ═══════════════════════════════════════════════════════════════
  // SEMAPHORE
  // ═══════════════════════════════════════════════════════════════
  for (TopicSubscriber ts : topic.getSubscribers()) {
      ts.getSemaphore().release();
  }

  ---
  Side-by-Side Summary
  ┌────────────────────┬─────────────────────────┬──────────────────────────────┬───────────┐
  │       Aspect       │       wait/notify       │        Lock/Condition        │ Semaphore │
  ├────────────────────┼─────────────────────────┼──────────────────────────────┼───────────┤
  │ Extra fields       │ None                    │ Lock + Condition             │ Semaphore │
  ├────────────────────┼─────────────────────────┼──────────────────────────────┼───────────┤
  │ Wait syntax        │ synchronized + wait()   │ lock() + await() + unlock()  │ acquire() │
  ├────────────────────┼─────────────────────────┼──────────────────────────────┼───────────┤
  │ Signal syntax      │ synchronized + notify() │ lock() + signal() + unlock() │ release() │
  ├────────────────────┼─────────────────────────┼──────────────────────────────┼───────────┤
  │ Lines of code      │ 3                       │ 5                            │ 1         │
  ├────────────────────┼─────────────────────────┼──────────────────────────────┼───────────┤
  │ try/finally needed │ No                      │ Yes                          │ No        │
  ├────────────────────┼─────────────────────────┼──────────────────────────────┼───────────┤
  │ Lock management    │ Implicit                │ Explicit                     │ None      │
  ├────────────────────┼─────────────────────────┼──────────────────────────────┼───────────┤
  │ Error prone        │ Medium                  │ Higher (forget unlock)       │ Low       │
  └────────────────────┴─────────────────────────┴──────────────────────────────┴───────────┘
  ---
  Code Verbosity Comparison

  WAIT/NOTIFY:     ████████░░░░░░  (Medium)
  LOCK/CONDITION:  ████████████░░  (Verbose)
  SEMAPHORE:       ████░░░░░░░░░░  (Minimal)

  ---
  Recommendation for Interview
  ┌───────────────────────────────┬────────────────┐
  │           Situation           │      Use       │
  ├───────────────────────────────┼────────────────┤
  │ Default / most common         │ wait/notify    │
  ├───────────────────────────────┼────────────────┤
  │ Asked about modern Java       │ Lock/Condition │
  ├───────────────────────────────┼────────────────┤
  │ Asked for simplest solution   │ Semaphore      │
  ├───────────────────────────────┼────────────────┤
  │ Need multiple wait conditions │ Lock/Condition │
  └───────────────────────────────┴────────────────┘



Concurrency aspect

Multi-threading: Each subscriber runs in its own SubscriberWorker thread to allow parallel processing of messages across different subscribers (16:19). The system uses AtomicInteger for offsets and Java's wait() and notify() methods to manage when SubscriberWorker threads sleep (when no messages are available) and wake up (when new messages arrive) (18:09, 21:49).

 The system must handle concurrent publish and subscribe operations safely, ensuring no race conditions or data corruption.

  1. Concurrent Publish - Message List

  Problem:
  Thread A: publish("msg1")          Thread B: publish("msg2")
           │                                  │
           ▼                                  ▼
      messages.add("msg1")              messages.add("msg2")
           │                                  │
           └──────── RACE ──────────────────┘
                ArrayList corrupted!

  Solution: synchronized on Topic methods

  // Topic.java
  public synchronized void addMessage(Message message) {
      messages.add(message);
  }

  public synchronized List<Message> getMessages() {
      return messages;
  }

 2. Publish + Consume - Read While Write - not applicable for the current implementation since messages are not removed(only get is called to consume) from the data structure.
but if messages were removed, it would lead to race condition.

  Problem:
  Publisher                         Worker
  ─────────                         ──────
  addMessage(msg5)                  getMessages().get(4)
      │                                  │
      └──── size changing during read ───┘

 The Solution

  // Topic.java
  public synchronized void addMessage(Message message) {
      messages.add(message);
  }

  public synchronized List<Message> getMessages() {
      return messages;
  }

  How it works:

  Publisher Thread                    Worker Thread
  ────────────────                    ─────────────
  synchronized(topic) {              synchronized(topic) {
      addMessage(msg)                    getMessages()
  }                                  }
      │                                    │
      ▼                                    ▼
  ┌────────────────┐                 ┌────────────────┐
  │ HOLDS LOCK     │                 │ WAITS FOR LOCK │
  │ adds message   │                 │     ...        │
  │ releases lock  │────────────────►│ GETS LOCK      │
  └────────────────┘                 │ reads messages │
                                     └────────────────┘

  Guarantees:
  - Only one thread modifies/reads at a time
  - No partial reads during resize
  - Happens-before relationship ensures visibility

  ---
  Alternative: Use Thread-Safe Collection

  // Option 1: CopyOnWriteArrayList (good for read-heavy)
  private List<Message> messages = new CopyOnWriteArrayList<>();

  // Option 2: Collections.synchronizedList
  private List<Message> messages = Collections.synchronizedList(new ArrayList<>());

  // Then no need for synchronized methods
  public void addMessage(Message message) {
      messages.add(message);  // internally synchronized
  }

  ---
  3. Consume + ResetOffset - Offset Race

       Problem:
       Worker Thread                    Main Thread
       ─────────────                    ───────────
       read offset = 2
       consume(msg[2])
                                        resetOffset(0)  // sets to 0
       offset = 3                       // LOST! Should be 1

       Solution: AtomicInteger + compareAndSet

       // Worker only increments if offset unchanged
       topicSubscriber.getOffset().compareAndSet(currentOffset, currentOffset + 1);
       //                          ▲                    ▲
       //                    expected value      if match, set to this
       //                    (fails if reset happened)

       Worker Thread                    Main Thread
       ─────────────                    ───────────
       read offset = 2
       consume(msg[2])
                                        resetOffset(0)  // offset now 0
       CAS(2, 3) → FAILS!
       // offset stays 0, worker re-reads


  "We handle concurrency at three levels:
  1. Topic level - synchronized methods protect message and subscriber lists from concurrent modification
  2. Offset level - AtomicInteger with CAS prevents race between consume and resetOffset
  3. Thread coordination - wait/notify with synchronized blocks for worker sleep/wake
  4. Topic registry - ConcurrentHashMap for thread-safe topic storage"

  Visual: Thread Safety Flow

  ┌─────────────────────────────────────────────────────────────────┐
  │                         BROKER                                  │
  │                    ConcurrentHashMap<topics>                    │
  └─────────────────────────────────────────────────────────────────┘
                                │
                                ▼
  ┌─────────────────────────────────────────────────────────────────┐
  │                          TOPIC                                  │
  │          synchronized addMessage() / getMessages()              │
  │          synchronized addSubscriber() / getSubscribers()        │
  └─────────────────────────────────────────────────────────────────┘
                                │
                                ▼
  ┌─────────────────────────────────────────────────────────────────┐
  │                     TOPIC SUBSCRIBER                            │
  │                AtomicInteger offset (CAS)                       │
  │             synchronized for wait/notify                        │



  ---
  Common Follow-up Questions


  ┌─────────────────────┬───────────────────────────────────────────────────────────────────────────────┐
  │      Question       │                                  Key Points                                   │
  ├─────────────────────┼───────────────────────────────────────────────────────────────────────────────┤
  │ Consumer Groups     │ Partition messages across consumers; only one consumer per partition consumes │
  ├─────────────────────┼───────────────────────────────────────────────────────────────────────────────┤
  │ Acknowledgments     │ Offset advances only after ACK; enables at-least-once delivery                │
  ├─────────────────────┼───────────────────────────────────────────────────────────────────────────────┤
  │ Dead Letter Queue   │ Failed messages after N retries go to DLQ for later inspection                │
  ├─────────────────────┼───────────────────────────────────────────────────────────────────────────────┤
  │ Ordering Guarantees │ Per-partition ordering (Kafka model) vs global ordering                       │
  ├─────────────────────┼───────────────────────────────────────────────────────────────────────────────┤
  │ Backpressure        │ Pull model + bounded queues; or rate limiting on publisher                    │
  └─────────────────────┴───────────────────────────────────────────────────────────────────────────────┘



Message Acknowledgement: Currently, message consumption is assumed successful. How would an explicit acknowledgment (ACK) mechanism be implemented, ensuring a message is only marked as processed after successful consumption?

  "Wrap consume() in try-catch. On success, call ack() and increment offset. On failure, retry up to N times, then move to Dead Letter Queue. This ensures at-least-once delivery - offset only advances after confirmed processing."

SubscriberWorker.java - wrap consume() in try-catch:
  try {
      topicSubscriber.consume(message);
      topicSubscriber.getOffset().compareAndSet(currentOffset, currentOffset + 1);
      // ack
  } catch (Exception e) {
      // retry N times or send to DLQ
  }

Error Handling and Retries: How would the system handle cases where a subscriber fails to process a message? Would there be a retry mechanism, a dead-letter queue, or error logging?


Scalability Beyond a Single JVM: The current design is in-memory and within a single Java Virtual Machine. How would you scale this system across multiple machines or introduce distributed persistence for messages?

❯ Load Balancing and Consumer Groups: If multiple instances of the same subscriber are consuming from a topic, how would you ensure messages are distributed among them without duplication (i.e., consumer groups)?

⏺ Scaling Beyond Single JVM - Interview Answer

  "Three changes: (1) Replace in-memory list with distributed log storage like Kafka's append-only log or Redis Streams for persistence. (2) Partition topics across machines - each partition handled by one broker, enables horizontal scaling. (3) Use ZooKeeper/etcd for broker coordination, leader election, and offset storage. Consumers connect to any broker, get redirected to partition leader."


⏺ Consumer Groups - Interview Answer

  "Partition the topic into N partitions. Consumer group shares a groupId - each partition assigned to exactly one consumer in the group. Broker tracks partition→consumer mapping. When consumer joins/leaves, rebalance partitions. Each consumer only reads from its assigned partitions, no duplicates. More partitions = more parallelism."

In memory solution. What if the memory is full?

We haven't set any limit?
OOM in the current implementation fail fast.
Can we set a limit on number of messages the system take?
1M messages I can have in the queue.
Code update will be required for this.
TTL to old data?

As of now, it's not there.
We can design it.

LLD, Is it low latency or high throughput. Maybe like Active MQ.

very low latency - 10ns
on a single throughput depend on how big your personal computer.
100K QPS in memory.

NFR aspect
https://medium.com/@nvedansh/distributed-message-queue-16869bc947e9

  ---

