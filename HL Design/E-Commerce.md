E-Commerce 
Users can browse the items,search based on keywords, 
add items to cart,order items,make Payments and do return, access order history,
System should accept orders,accept returns, manage users,manage inventory.

Extras - Notifications,
Scalability,Latency,Fault tolerance and availability.

Concurrency - same item cant be ordered by multiple customers
DB level (optimistic)locks 
Flow =
User -> Proceed to buy items in cart -> 
System receives the request,validate it and intiates payment -> 
Customer completes Payment -> 
System gets Payment Status -> 
System updates inventory(atomic updates via lock on DB row),creates order and release the lock.
Return failure in case payment is not done.

Atomic updates= Club DB operations in a single Transaction(upto 500 in GCP DataStore) and perform it atomically - i.e, - either Fully or rollback in case of partial operations/failure. 

Distributed locks(in multi-instance ecosystem) with TTL(so that 1 server instance crash does not make it wait indefinitely for other server instances). 
Via Redis for lock management(Productid,lock) - Faster since in-memory,reduces load on DB.
storing only 2 fields instead of multiple fields to process large volume of data.



Entities

User,Inventory,Product,Order,Cart,Returns.


DB
Product = ID,name,quantity,seller.
User= Id,name,email,address.
Inventory - ID,address,supported products.

SemiStructed, Transactional updates.
Write and reads intensive.



Services

Search Service
APIs - 
    Get v1/products?FilterKeywords={filter value} - Filter keywords 
    Get v1/product/{productID}
    GET v1/customerFeed?customerID=123

Catalog - Elastic search  - Text based searching.
Cache frequently accessed products in Redis.
Customer Feed based on some mechanism - Trending, Access History etc.

CartService
--

OrderService
APIs
    POST v1/createOrder - {}
    GET v1/orderHistory?customerID=123
    GET v1/orderDetails?orderID=abc

interacts with Inventory Service and payment service for its execution.
Flow = 
User -> Proceed to buy items in cart -> 
System receives the Order request,validate it and intiates payment -> 
Customer completes Payment -> 
System gets Payment Status -> 
System updates inventory(atomic updates via lock on DB row),creates order,store in DB and release the lock.Return the order ID to customer.
Return failure in case payment is not done.



Dynamo DB/GCP dataStore - Order - Id,ETA,price,customer,itemList.

Inventory Service
APIs 
    CRUD items.
Dynamo DB/GCP DataStore - Item  - ID,quantity,description,image.
Image in GCS.

Atomic updates= Club DB operations in a single Transaction(upto 500 in GCP DataStore) and perform it atomically - i.e, - either Fully or rollback in case of partial operations/failure. 

Distributed locks(in multi-instance ecosystem) with TTL(so that 1 server instance crash does not make it wait indefinitely for other server instances). 
Via Redis for lock management(Productid,lock) - Faster since in-memory,reduces load on DB.
storing only 2 fields instead of multiple fields to process large volume of data.


Return Service
--


Standouts-
Add an API gateway since multiple services.
Handle scale via adding servers and load balancers - Consistent Hashing.
CDN for storing product images in a server nearby to users.
Bloom filter to check non existence of products in very less time.
Momitor the health and traffic of services and autoscale via GKE.
Limited retries with exponential backoff in case of failures/ensure order idempotency via hash(userid+timestamp+string concatenation of products)


DB performance/Scaling 
Caching for frequently accessed items.
Distribute read write load Read replicas via Master-Slave architecture,
Sharding based on proudct ID for Horizontal scaling.


Handle scale via adding servers and load balancers.

Latency -
CDN for storing product images in a server nearby to users.
Connection pooling
Indexing.

Fault tolerance - 
Deploy services in multiple zones.
Monitor the services, detect unhealthy instances and autoscale via GKE based platform.
Handle failure gracefully, make it stateless??, load testing.
limited retries with exponential backoff in case of failures/ensure idempotency via hash(userid+timestamp+string concatenation of products)

Increases avaialability by doing these.
