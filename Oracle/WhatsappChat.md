Send messages p2p.
see status - offline/online of person
extend the functionality to group as well.
message delivery - received, failed,read.
access chat history.

availability.
latency.
scale 

500 million daily active users sending 10 messages per day - 5B messages/day.


Entities

user, chat server,
messages.

APIs 
create chat - {reciever, sender} -> {chat id}
send message - {chatid, message} -> Success/failure.
new message received/chat update - {chatid, participants[]} -> received/failed.

DB schema 
chat - id, sender,Participants[], type(Group/P2P) - index on participantid(find out all the chats which i am part of), index on id, retrieve participants for chatid.
Message - messageid, chatid, sender, reciever,content,time. index of sender,reciever,status.
Last seen - user, time. index on user.

casssandra for near real updates in message table.
dynamoDB - fault tolerance, scalable, low latency, highly available.
 

component diagram


client device A -> 
lB(chooses appropriate server for client A among pool of servers
as per factors like proximity etc - mapping can be cached as well in Redis to reduce the time)
 -> chat server for A( handling interactions for particular client.
    get the recepient name, figure out appropriate chat server for recepient, if it does not exist, then assign one chat server for the recepient.) 

-> connection is created with chat server for B(recieves message and delivers it to client B)
scnearios -> B is offline? 
A1 ->retain messages till B comes online - push the message to queue and deliver once user connects to network/Notification service.
A2 ->deliver to client device, when user turns data on, it is accessed by the user.
-> client B.



first http request from client device A to chat server for A to establish websocket connection(for bidirectional communication, persistent connection with low latency).Once websocket connection is established, message are delivered to and fro.

track online/offline status?? 
hearbeat mechanism from client device to chat server stored in DB table last seen(user name,device info,last seen time) - Separate service Presence Service.


message delivery semantics-
failed - any problem at any stage.
delivered - after message delivery , client B sends an acknowledgement to chat server for B which then communicated to chat server for A which then sends to device A.
same for read reciept.

Where are the messages stored - chat server or client device?
chat history- ?? store in server.
stored at client end also.

figure out chatids for the particular user.
fetch last 1 month messages for chat ids and display to the user.
pagination. 
local caching at client devices.

till when the websocket connection is maintained? - destroy connection if last message time for chat is > 2 minutes before.
How can we handle billons of simultaneous users

group - create group.


user service,
group service
presence service 
chat service
notification service.
maintian mapping(client <-> server) in redis.

stateless services, deployed across regions, health check - remove faulty instances -
auto scaling , handle failures gracefully - fault tolerance -> ensure high availability.

scaling - horizontal scaling of chat servers - any problem?
shard db based on chat id.


Low Latency - WebSockets: Persistent connection, instant push from server to client.
Co-locate services and DBs (e.g., in same region/data center).
Cache presence and message metadata in Redis/memory.
Efficient partitioning: Partition message data by user/conversation for fast access.

users multiple devices??

real time messaging done
message delivery gaurantee.