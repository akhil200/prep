https://p.ip.fi/xoD5

search for a ride - source,destination,time.
give a ride - 
view upcoming rides/ride details
complete,cancel,payment - 

Vehichle - car/bike extends Vehichle
User -  rider/ridee
Ride - source,destination,time,User
System - matching system/assign ride - List<schedule>, MatchingStragy,List<User>,
RideSchedule - source,destination,time,status(Available/Booked)
Main - 

APIs
offerRide - rider adds a RideSchedule to system.
getRide - system searches for a matching request
viewRideDetails - 

matchingstrategy - 
matchschedule - 
strategy pattern.

Flow-

Concurrency - RideSchedule.lock() and RideSchedule.unlock().
