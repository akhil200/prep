https://www.youtube.com/watch?v=l6uKzV7yZzM
https://github.com/ninjakx/Low-Level-Design/blob/main/LLD_Java/JobScheduler/src/main/service/SchedulerService.java

Requirements
#1.CRUD a job schedule-one time/recurring.
#2.Get the job result and status.
#3.The system should support running multiple jobs simultaneously using multi-threading

The scheduling and execution should happen without blocking the main flow - Async fashion.

managing them efficiently across multiple worker threads.
Multiple threads might try to schedule tasks concurrently.
The system must support running multiple jobs on the same cluster at the same time, ensuring resource contention is managed.
Resource allocation should be thread-safe to prevent over-allocation.
scheduling is done based on available resources.


Entities
#1.Job - Runnable task, schedule details.
#2.SchedulerService
#3.Executor
#4.System - JobQueue - Priority queue based on time for execution of job/task. - Scheduler service is producer and Executor in consumer.

Main driver

Approach 

Scheduler service is producer for jobqueue and 
executor service polls from priority queue and executes the task.
JobExecutor Thread: The core of the concurrency lies in the JobExecutor. This component runs in its own dedicated thread (42:53). Its sole purpose is to continuously monitor the priority queue, pull jobs that are due, and initiate their execution.

execution should be handled asynchronously, potentially by delegating it to an ExecutorService or a thread pool (10:53, 44:32). This is vital because if a job's execution blocks the JobExecutor thread, the entire scheduler would stall, preventing other jobs from being picked up.

SchedulerService (producer) and JobExecutor (consumer) operate concurrently on a shared PriorityQueue. To prevent race conditions and ensure data integrity, synchronization mechanisms are used
lock the priority queue so that at a time only one thread can add/remove the job from it else it could lead to data corruption.

main 
create task, schedule it and observe logs/output.



Implementation details


The SchedulerService is coded as the main entry point and public interface for users to schedule jobs (5:08, 13:42).

Here's what is coded for the SchedulerService:

Interface Definition: An ISchedulerService interface is defined, outlining the contract for scheduling various types of tasks (13:42).

schedule(Runnable task, int initialDelay): For one-time (ad hoc) tasks with an initial delay (14:43).
scheduleAtFixedRate(Runnable task, int initialDelay, int recurringDelay): For tasks that repeat at a fixed interval (15:39).
scheduleWithFixedDelay(Runnable task, int initialDelay, int recurringDelay): For tasks that repeat after a fixed delay following the completion of the previous task (16:06).
Singleton Implementation: The concrete implementation of ISchedulerService is designed as a Singleton (7:54, 22:55). This ensures that only one instance of the scheduler service exists throughout the application, providing a centralized control point for all scheduling operations. The video shows an "eager singleton" approach where the instance is created upfront (23:19).

Job Creation and Queueing:

When any of the schedule methods are called, the SchedulerService creates a new Job object (41:50). This Job object encapsulates the Runnable task, its unique ID, its calculated next execution timestamp, its task type (e.g., ONE_TIME, FIXED_RATE), and its recurring delay parameters.
It then adds this Job to the shared PriorityQueue (41:06, 46:08) that the JobExecutor monitors.
After adding a job, the SchedulerService notifies the JobExecutor (via a condition.signal()) to potentially wake it up if it's currently waiting (45:54, 1:05:06).
Essentially, the SchedulerService acts as the "producer" in the producer-consumer model, taking scheduling requests and preparing them for the "consumer" (JobExecutor) to execute.




The JobExecutor is a critical component that acts as the "consumer" in the producer-consumer model, responsible for actually running the scheduled jobs (35:10, 42:53).

Here's how its implementation is described:

Dedicated Thread: The JobExecutor runs in its own continuous loop within a dedicated thread (43:07). This allows it to constantly monitor and process the job queue without blocking other parts of the system.

Priority Queue Interaction:

It holds a reference to the shared priority queue where all scheduled Job objects are stored (43:07).
It uses peek() to inspect the earliest job in the queue (the one with the lowest next execution timestamp) without removing it (43:09).
When a job's execution time arrives, it poll()s (removes) the job from the queue (44:19).
Intelligent Waiting (Avoiding Busy-Looping):

To prevent wasting CPU cycles by constantly checking an empty or future-dated queue (busy-looping), the JobExecutor employs a smart waiting mechanism.
If the earliest job in the queue is scheduled for a future time, the executor calculates the duration until that job is due (e.g., current time - start time of earliest job) (57:59, 1:02:06).
It then enters a wait() state (using a ReentrantLock and Condition variable like entryAdded.await()) for that calculated duration (45:28, 1:02:06, 1:15:30).
Wake-Up Conditions: The executor's wait can be interrupted and it can wake up under two conditions:

Timeout: If the calculated wait time expires, meaning the earliest job in the queue is now due (1:03:07).
Notification: If a new, earlier-scheduled job is added to the queue by the SchedulerService (producer), the producer sends a signal() to the condition variable, waking up the executor (1:05:06). The executor then re-evaluates the queue to find the new earliest job.
Job Execution:

Once a job is polled from the queue, its run() method (which contains the actual business logic) is triggered (48:29). This execution might happen in a separate thread from a thread pool to avoid blocking the JobExecutor itself.
Error Handling: The JobExecutor wraps the job's execution in a try-catch-finally block (54:29). This ensures that even if an exception occurs during a job's execution, the finally block runs, allowing the logic for rescheduling recurring jobs to proceed (54:45).
Rescheduling Recurring Jobs: After a recurring job (fixed rate or fixed delay) is executed, the JobExecutor (or the job itself during its execution) instructs the SchedulerService to schedule the job's next occurrence. This involves creating a new Job instance with an updated timestamp and adding it back to the priority queue (49:02, 53:21).

In essence, the JobExecutor orchestrates the timing and execution of all scheduled tasks, making sure they run when they are supposed to while efficiently managing system resources through intelligent waiting and concurrency.






The Driver Program, also referred to as the Scheduler Demo, is essentially the main class or entry point used for testing and demonstrating the functionality of the Job Scheduler (4:56, 34:29).

Its logic primarily involves:

Getting the Scheduler Service Instance: It obtains the single instance of the ISchedulerService (since it's a Singleton) (40:37).
Creating Tasks: It defines Runnable tasks (e.g., simple print statements or mock operations) that represent the work to be done.
Scheduling Tasks: It calls the schedule methods on the SchedulerService instance to schedule these created tasks with various delays and rates to test all the required functionalities (37:35, 38:20, 39:08). For example:
Scheduling a one-time task after a specific delay.
Scheduling tasks to run at a fixed rate.
Scheduling tasks to run with a fixed delay (after completion of the previous run).
Observing Output: It runs the program and observes the console output (or logs) to verify that the tasks are executing at the correct times and in the expected order, demonstrating that the scheduler works as intended (37:47).
It's typically a simple class designed to simulate how an actual application would interact with the Job Scheduler to set up and manage tasks.