Amazon Locker
Customers can see neary lockers, book locker,open and close it.
Delivery guy can see locker where to place the delivery items.

same locker cant be booked by multiple persons.
Fault tolerance 
Availability.
Consistency.

Entities - locker,customer,delivery guy,pin.

Customer - Name, address, location ,list<orders>,list<lockers>
Locker - id,key,location,size,access time, state,pin.
Delivery person - order,id.

DB schema - 
Semi structured,
SQL for locker- Postgresql - Reason - acid , scale not required as it is area specific.
GEOHash based redis for locker,location.
Customer

Services 

Locker service -
APIs
Get Nearby Lockers
get locker details
Reserve a locker.
Generate a PIN.
Access a locker.
Free up a locker.

in case of LLD,
System 
Observer pattern to update delivery guy about the locker.

Flow 
GET v1/lockers/location=<lat,longitude>
Customer requests to see list of nearby lockers - sends location
locker location in either geohash of redis or mongodb with geo spatial index.
helps to determine via geosearch operation.


get locker details Simple read from DB.

Reserve a locker - 
POST v1/createReservation/{locker_id}
    Check avaialability, -DB call
    create reservation based on distributed locks with TTL.
    generate a pin via 
    and return the lockerid.

Reservation DB - time,location,pin,locker,customerid.


Access a locker 
POST v1/openLocker/{customer_id}/{encrypted_pin}
check in DB and return status acordingly.
by customer - 
by delivery agent.

ensure it is accessed by legitmate customer.

Locker DB.

Free up a locker - after 1 hour of customer access via separate microservices.
POST v1/freeLocker/{locker id}
Customer 


DB performance = 


Standout - 
Cache frequently accessed <location,lockers>
Bloom filter to determine locker does not exist in this radius,.
consistent hashing/Load balancer.
DB indexing
Monitoring dashboards.

Scenarios - 
double booking, far away locker etc.

NFRs 
Fault tolerance - health checks, autoscaling, graceful degradation
Availability- replicas 

Followups 

