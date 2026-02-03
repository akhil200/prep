FRs
User can search for restraunt/dishes as per location,food item.
User can add food item to cart and order from the restraunt by completing the payment.
Users can track and confirm food delivery.

NFRs
Scalable = 10 M orders/day.
Available.

Entities
Food item
Menu
Restaurant
Users
order
payment


API contracts

GET v1/restaurant/?fooditem="",location="" - {list of restaurants}
GET v1/fooddetails/{fooditem} - {}
GET v1/restaurantdetails/{restauratid} - {}

POST v1/order - {list of food items}.
GET v1/orderstatus/{orderid} - {}

DB schema
Food item - name,id,price,category,size.
Menu - fooditemid.
Restaurant - location,name,id,menu.
Users - id,name,email,
order - id, map<fooditems,quantity>,ordervalue,status(delivered,packed,deliveryinprogress,prerparing,confirmed).
payment - id,orderid,status,amount.
cart 

inventory management is left to restaurant and out of scope.

DynamoDB - Scalable, fault tolerant, highly available.
indexing and sharding.

Component diagram - 

USER -> LB -> Services -> DB

Search service - geospatial indexes on location field for restaurants and indexing on fooditem field for restaurant.
Cache based on frequently accessed filters in redis, popular restaurant details.

Order service - create order after payment, notifies restaurant, 
idempotency.

payment service - 


delivery service - track delivery/order status.
Users can track their order's journey from preparation to delivery via GPS data provided by the Delivery Service.

notification services.

Flows - User searches for a dish, adds to cart, review order, complete payment-> order is created -> restaurant is notified and prepares dish -> delivery agent is assigned ->
order is delivered.

Deep dives, NFRs.
two users should not be able to order same fooditem instance -
distributed lock with TTL in redis.


