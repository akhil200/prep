R2: Low Level/Machine Coding
Youtube Notifications (Observer Pattern) (working code required)


Channel - List<Subscriber>,lIST<VIDEOS> create video(){subscriber.notify()}
Subscriber - notify(String message,video){}
Video - title,name,viewcount.
NotificationService - 
YouTubePlatform - create cahnnel create subscribers, channel.createvideo
Main - ytp = new YTP();

------
Design a system that delivers the campaign emails. There could be upto 100K emails to be sent per campaign. There could be millions of campaigns in total.

FRs
Create campaigns(1M) and deliver emails(100k emails/campaign) for those campaigns to the users.

NFRs
Scale
latency
fault tolerance
avaialability


Entities
users
Campaigns
Emails
Admin

Worker nodes

APIs
POST v1/campaign
{} - {}
POST v1/triggerEmail
{campaignid,Email data,all/targetted} - 201 {}
All the users, targetted users.

Get v1/users/{campaign_id}
paginated response.

add user to the campaign.


Diagram/Workflow

Admin ->(instructs to publish email for campaign to the server) Campaign Service(fetches users from DB, creates queue message and publishes to the queue.) ->
Kafka(to handle uneven load request and not overwhelm worker nodes) ->
worker node(SMTP server)[Horizontal scaling]  -> Clients.
   |
   > query from DB.

worker nodes-  
delivered/read signal after delivery. if not delivered after a certain interval retry the message in queue.
If connection / receiver online, email pushed to real-time servers
offline users will grab when they come online



email sending flow - 
We use basic email validation on the web servers and put in error queue

Outgoing Message Queue
SMTP Outgoing Serbvice
checks message spam / viruses
Moves to SENT folder for user
Sends to the user via internet

email receiving flow - 
1 -> Incoming emails at SMTP Load balancer 2 -> Distributes traffic among SMTP servers
Email acceptance policy
Invalid emails can be bounced to avoid unnecessary processing 3 -> If attachment on email is too large, we can put in S3 bucket 4 -> Emails are put into the incoming email queue
Serve as buffer, pub/sub can help reduce volume 5 -> Mail Processing workers
Filtering spam and viruses, etc.
Valid 6 -> Email stored into databases
7 -> If connection / receiver online, email pushed to real-time servers
9 -> offline users will grab when they come online
10 -> Web servers pull new emails from storage and send to client



DB 
User - userid, campaignid, ..  indexed on campaignid. 
Campaign - id, message,date,venue,
EmailHistory - title,body,recepient,sender.

DynamoDB - Scalable, fault tolerant, Low latency.

NFRs
Scale- horizontal scaling of worker nodes, kafka handles loads, read replica for DBs,sharding.
Low latency - connection pooling.
Fault tolerance and availability - 

load/scale/latency.
redis,kafka,archival,pagination, lb, read replica, sharding, cp.
fault tolerance and availability - server replicas deployed in multiple az's health check framework  auto scaling of resources, failures handle garcefully, avoid spof.

reliabiltiy?? retry mechanism?
The system must deliver emails reliably and report success or failure for each message

----
Round-2 (virtual) Design splitwise LLD, write the entities, db schema , entity relationships and implemenation of classes as well. this round went very well, just the db schema part I messed up a little.
Got a positive feedback so hiring manager round was scheduled which was in person at hyd/blr office.

create/edit,settle expense.
user/group creation.
--- comments/ activity logs.

Expense - id, amount, list<User>, type(group/p2p), paidby.
ExpenseDTO - Map<String,Expense>,Map<String,Map<String,Integer>> oweMap
ExpenseService - create eXPENSE, split expense
oweservice - owes() = map<string A,pair<string B,int x>> A owes B x amount.
SettleService -  PAYMENt - strategy.
user management/groups creation etc.

splitwise platform - all the services and DTO.

main - 
create user,
create expense,
get owed amount.

flows=


DB - 
Expense  - id, paidby, list<participants>
owe - userid, map<owees,amount>
User - id, name etc.
Group 


DynamoDB - 

algo 
owe 


creditors -payment lene wala
debitors  -payment dene wala

simplify debt
sort both list by descending order of values and settle entry wise.

HLD pending ....

---

BMS




