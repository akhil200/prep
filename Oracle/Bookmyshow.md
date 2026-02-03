Bookmyshow
FRs
List theaters by location, movies/shows.
view event details and available seats for a show/theatre.
book seat(s) and complete payments.

NFRs
consistent - two  users should not be able to book a single seat.
scalable - 10M users/day
low latency - order of ms.
read:write ratio - 100:1.

Entities 
theatre
movie
show
seat
booking
user
system

APIs
GET v1/shows/{showid} - {"time", seats,price, moviename}
Get v1/shows?address=""?movie=""?date=""? - {showid}
POST v1/booking 
{
    "movie":
    seats:
    "show
    "time"
}

DB 
schema - 
Movie - Name,id. indexing based on name.
Show - time,moviename,movieid,audi,capacity,seats - index based on movieid/moviename for search service.
seat -id, x,y, status(available/booked) 
Theatre - list<shows>, address/location - geospatial index on location healps in search service.
booking - id, amount, seats, status(started/completed/failed), ticketid, userid.
Tickets - id, list<seats>, audi id, theatre id, customer, time, amount.

dynamodb - fault tolerant and consistent, scalable ,read heavy ,low latency.
sharded based on .. indexing on ..

Component diagram
User -  service - db

Functionalities/Flows-:
#1.Get list of shows and details of shows.
User - [API gateway] - show service - DB 
cache based on frequently accessed location/shows in redis.

#2.Search service 
This search will be parameterized based on any combination of keywords, artists/teams, location, date, or event type.

Query shows db based on filters and return the response.
details later on..
caching can be done on most frequent filters.
elastic search DB - text based filtering and spatial indexing based on location.

#3. Booking
POST v1/booking 
{
    "movie":
    seats:
    "show
    "time"
}
Workflow-:
users get list of available seats for a show, chooses desired seats.
Initiate booking/create reservation -
system checks if those seats are not already reserved/locked in redis then creates lock in redis and creates a ticket
(those seats are temporarily reserved by the server/ticket is created.)
user completes payment,(10 minutes)
if done, confirm the reservation and create entry in booking table and update status in DB to booked.
if not release the reservation/lock.


new table - booking - id, amount, seats, status(started/completed/failed).
new service - booking service, payment service.

distributed lock with TTL - redis - lock on ticket/seats.  - optimistic lock.
ticketid(seats info) , userid, ttl(10 minutes).

approach to change status of seat to reserved in DB is not feasible since DB updates are often slower.


distributed - any instance of service must see the locks on seats.
TTL significance - timeout so that any delay dont affect subsequent users.
optimistic - create lock only for duration of payment. (other approach is to create lock when user chooses the seats)..

scenarios ->
when other user comes and select the same seats - system checks redis and says reserved by user A.
payments success - seats are booked.
payment fails - seats are released.
timeout happens  - seats are released.



NFRs
scale -  load balancing and horizontal scaling, indexing, read replicas, caching.
low latency - elastic search DB , cache for search service, connection pooling.
consistency - done.



LLD


theatre
movie
seat
booking
user
system
payment

Flows


Show - list<seat>
seat - x,y
User - id, name.
System 
create shows();
filtershows(criteria);
getavailableseats();
bookseats(){lock - payment - sucess - create and return reservation}



Booking
reservation/ticket 


Main
system.addshows()
system.displayshows()
system.getseats();
system.bookseats(seats,paymentmethod)





airline management- 
requirements
search flight by src,destination and date.
get flight details.
complete booking for x seats.
choose additional paramters like baggage,food etc.
cancel/reschedule booking.

entities
flight 
seat
booking
ticket
AirlineManagementSystem
Main - flow: search flights by location and date, get available seats, choose seats, complete payment and booking.

apis
Get v1/flights/{flight_id} - {json details}
Get 

implementation
searchservice
public List<Flight> searchFlights(String source, String destination, LocalDate date) {
        return flights.stream()
                .filter(flight -> flight.getSource().equalsIgnoreCase(source)
                        && flight.getDestination().equalsIgnoreCase(destination)
                        && flight.getDepartureTime().toLocalDate().equals(date))
                .collect(Collectors.toList());
}

