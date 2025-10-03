TDP architecture.

quality gate checks like oss scan, ft pass rate, coverage threshold,active deployment, keymaker validation,sq validation before production relerase of a component.

Listeners - capture test execution metadata like status,count,failure reason,execution time,correlation id,ci details, gitdetails,execution parameters, flakiness score etc.
cataloging is done.
publisher apis are called.


microservice based architecture.
publisher apis.
data persisted into GCP datastore.
queried by ui and release checklist.

manifest, summary , rundetails etc.

publisher/query service.
rdconsumer daemon.
abortexecution daemon
analytics microservice.
coverage daemon.

async flows via pubsub like code coverage.
logging is done to stackdriver and monitoring is done on datadog.

Jaws architecture

backend component for synthetic data generation, 
,,,
Projects-:

#1.Analytics microservices
#2. Archival
#3.api integration and caching
#4.features like integration with ict data and jacoco coverage.

hackathon 
small examples like
migration of cron jobs to gke schedulers - impact
testrail binary,junior standup story.

theme - deadline,conflict, tricky situation.

Example 1-:
Details of analytics microservices-:
Page 98 

metrics
top 5 longest running test cases.
top 5 failed test cases.
top 5 failure reasons.
trends of pass rate and coverage for the component.

Result/Impact -
leaders could track heath of the component releases,
developers could identify bottlenecks in testing phase faster like idenitfying the most time consuming and flaky test cases and work on them accordingly.
led to foundation of smart test case selector.

Story - Situation/Task.
300 components were having unreasonably higher times for their release cycles
and testing phase was the main bottleneck - it was taking 80% of the release time.
so leaders wanted to know the reason and fix that.


began the analysis of the task.
possibilities like infra reasons etc were ruled out in the initial analysis.
customer syncs to understand their pain point.
observed a gap - system was displaying all the other metadata of the executions but execution time was missing.
so the initial task was to capture the execution time and display it to the users.
slowly the task was enhanced with analytics based features as well to include the metrics as well.
top 5 longest running test cases.
top 5 failed test cases.
top 5 failure reasons.
trends of pass rate and coverage for the component.
trends of test execution status and execution time.
tests that frequently failed and frequently got skipped.



flakiness score of testcase

Action - technical workflow
requirement gathering and fine tuning,planning, designing and implementation.
release and then monitoring the feature.

datastore  - daemon scanning every 1 hour and putting the aggregated result into bq.
analytics api pulling data from bigquery and supporting tdp ui.
bq tables also power the powerbi dashboards.


Impact/result - already covered.

learnings - feel about the developing a sevice end to end..
challenges - coming up with the criterias/requirement gathering , knowledge gap wrt powerbi, finalising the metrics, coming up with the design.



Example 2-:
APi integration and most common user request.

exposes endpoint for functionality like below
depends on domain services.

abstracts the implementation logic for users they dont have to bother about workflows and domain integrations.

end users are paypal developers.

user creation 
adding financial instruments like banks and cards,
kyc details, compliance details - ...
documents like tax forms - ...
disputes and case managements - ...
different type of transactions and payment services.

downloading files from containers.
database connections.
financial reports for different types of customers.
world ready 
different types of accounts.



jaws cache.

3M user creation calls/day.
caching the top 500 frequently requested user data.

latency decrease for user api endpoint from 4s to 3s.


coverage flow
run level coverage.
execution happens in container. 
raptor app generates jacoco.exec file in container.
on execution completion,publish api are called to persist the execution metadata.
so a request is triggered in coverage daemon wrt jacoco coverage.
daemon - fetches the file from container.
sends it to jacoco microservice for parsing and persistence in nfs mount for human readable format - csv.
get the result stats and persists coverage metrics in datastore.

manifest level coverage.
fetch the runids associated with a manifest.
fetch the jacoco file for those runids from NFS mounts.
calls jacoco ms api for merging those jacoco files and get the coverage stats for merged file and stats are persisted and returned to the user.

inclusion and exclusion functionality.

requirement gathering,

designing the logic for microservices.