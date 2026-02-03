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
#1.Job
#2.SchedulerService
#3.Executor
#4.JobQueue - Priority queue based on time for execution of job/task. - Scheduler service is producer and Executor in consumer.

Main driver

