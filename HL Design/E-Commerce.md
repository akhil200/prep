E-Commerce 
Users can browse the items,search based on keywords, 
add items to cart,order items,make Payments and do return, access order history,
System should accept orders,accept returns, manage users,manage inventory.

Extras - Notifications,
Scalability,Latency,Fault tolerance and availability.

Focus/Discussion topics 
Search/Filter
Checkout flow with details.
2 users are trying to order same instances of a product - Reserve part of inventory.
failure scenarios etc.


Concurrency - same item cant be ordered by multiple customers
#1. DB level (optimistic)locks  - wrong.
Flow =
User -> Proceed to buy items in cart -> 
System receives the request,validate it and intiates payment -> 
Customer completes Payment -> 
System gets Payment Status -> 
System updates inventory(atomic updates via lock on DB row),creates order and release the lock.
Return failure in case payment is not done.

#2. Atomic updates= Club DB operations in a single Transaction(upto 500 in GCP DataStore) and perform it atomically - i.e, - either Fully or rollback in case of partial operations/failure.  - not practical - other user will die waiting.

#3. Distributed locks(in multi-instance ecosystem) with TTL(so that 1 server instance crash does not make it wait indefinitely for other server instances). 
Via Redis for lock management(Productid,lock) - Faster since in-memory,reduces load on DB.
storing only 2 fields instead of multiple fields to process large volume of data.

not suggested for ecommerce scenario, can be good for bookmyshow, 
hotel booking where instances of product/entity are not greater than 1.

#4. Reserved inventory concept = Keep Total and reserved stock.
“We keep inventory as total_stock and reserved_stock, treating available as a derived value. Reserving increments reserved_stock, payment success consumes the reservation, and payment failure or TTL expiration decrements reserved_stock. This guarantees correctness without ever manually modifying an available column, avoids double sells, and makes rollback trivial.”

When user clicks on place order/buy, 
check inventory(total-reserved) if not available return failure
if available,
Add to reserved(along with a TTL), then payment flow via third party app, 
if success then clear reserved inventory (and reduce total inventory) and create an order.
if payment failure, retry for 3 times, and if failed then
order wont be created. due to ttl value reserved inventory would be updated.

detailed flow-:
Here is a **crisp, high-level summary** of the **Option A inventory reservation flow**, suitable for interviews and documentation.

---

# ✅ **Summary: Inventory Reservation Flow (Option A)**

### **Core Idea**

Inventory is stored as:

* `total_stock` — physical stock
* `reserved_stock` — temporarily held for in-progress checkouts
* **Available stock = `total_stock – reserved_stock`** (derived, not stored)

This removes the need to manually “add back” available stock and avoids inconsistencies.

---

# 1. **User Clicks “Place Order” → Reserve Stock**

1. Checkout Service calls Inventory Service:
   **Reserve(sku, qty, order_id)**.

2. Inventory performs an **atomic conditional update**:

   ```sql
   UPDATE inventory
   SET reserved_stock = reserved_stock + qty
   WHERE sku = :sku AND (total_stock - reserved_stock) >= qty;
   ```

   * If it succeeds → stock reserved.
   * If it fails → out of stock → checkout fails.

3. Inventory creates a **reservation record** with TTL (`expires_at`) and status `ACTIVE`.

---

# 2. **Payment Processing**

* Checkout Service calls Payment Service → 3rd-party gateway.
* If **payment succeeds** → proceed.
* If **payment fails** → release reservation.

---

# 3. **If Payment Succeeds: Consume Reservation**

1. Checkout Service marks reservation `CONSUMED`.
2. Order is created → `CONFIRMED`.
3. No inventory adjustment needed:

   * The inventory was already reserved.
   * Real decrement (if any) happens at fulfillment.

---

# 4. **If Payment Fails or User Abandons Checkout**

1. Checkout Service or TTL process marks reservation `EXPIRED`.

2. Inventory Service releases stock via:

   ```sql
   UPDATE inventory
   SET reserved_stock = reserved_stock - qty
   WHERE sku = :sku;
   ```

3. Because available stock is derived:
   **available stock automatically increases**.
   (No separate “available” field to update.)

---

# 5. **TTL Expiration (Auto-Release)**

A background reaper job or Redis keyspace notifications:

* Finds reservations past `expires_at`
* Marks them `EXPIRED`
* Decrements `reserved_stock`

This automatically returns the stock to sellable inventory.

---

# 🎯 **Why This Works Well**

* No risk of stock “leaking” due to mismatched available/reserved fields.
* Atomic DB operations prevent overselling.
* Payment and inventory are idempotent, so retries are safe.
* TTL expiration gracefully handles abandoned checkouts.
* Derived availability keeps the model consistent and simple.

---

If you want, I can also create a **diagram**, **sequence chart**, or a **2-sentence version** for quick interview answers.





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

Types of DBs 

I’ll stick to the ecommerce architecture we discussed and map **flows → services → DB choices** with reasons.

---

## 1. Product Browsing (Catalog)

**Flow:** user browses product list, filters, searches, views product details.

**Services & DBs:**

1. **Product Catalog Service**

   * **Primary DB:**

     * ✅ **Relational DB** (Postgres/MySQL) *or* **document store** (MongoDB)
   * Why:

     * Product data is structured but somewhat flexible (attributes, variants, metadata).
     * Need transactions for admin updates, but not crazy high write volume.

2. **Search / Listing**

   * **Search Index:**

     * ✅ **Elasticsearch / OpenSearch / Solr**
   * Why:

     * Full-text search, faceting (price ranges, categories), relevance ranking.
   * Flow:

     * Writes: from Product Catalog into search index (async).
     * Reads: user search → hits search index, not main DB.

---

## 2. Cart Flow

**Flow:** user adds/removes items from cart, updates quantities, views cart.

**Cart Service**

* **DB options:**

  * ✅ **Key-value / document store** (Redis, DynamoDB, MongoDB), OR
  * Relational if you want simplicity.
* Why non-relational is common:

  * Access pattern is simple: `cart_id → cart blob`.
  * Data is ephemeral, not strictly transactional like money.
  * High read/write throughput, easy horizontal scaling.

**Typical pattern:**

* Primary: **NoSQL / key-value** (fast, scalable).
* Also cached in **Redis** if primary is something like DynamoDB.

---

## 3. Checkout & Orders

**Flow:** start checkout → confirm → order created → status transitions.

**Checkout / Order Service**

* **Primary DB:**

  * ✅ **Relational DB** (Postgres/MySQL)
* Why:

  * Orders are **financial records**.
  * Need strong consistency and transactions:

    * Orders, order_items, totals, taxes, shipping addresses.
  * Complex querying & reporting: by user, by time, by status, etc.

You want things like:

```text
orders
order_items
payments (or ref to Payment service)
shipments (or ref to Fulfillment)
```

This is classic OLTP relational territory.

---

## 4. Inventory Management

**Flow:** inventory adjustments from warehouse; reservation/deduction during checkout; prevent oversell when two users race.

**Inventory Service**

* **Primary DB:**

  * ✅ **Relational DB** *or* **Wide-column / KV** (Cassandra/DynamoDB)
* With requirements:

  * Atomic conditional updates:

    * `UPDATE ... SET available = available - ? WHERE sku = ? AND available >= ?`
  * Very fast, concurrent read/write.

**Design options:**

* **Relational (Postgres/MySQL)**

  * Use row-level locking or `UPDATE ... WHERE available >= qty`.
  * Good if scale is moderate and ops team is comfortable with SQL.

* **Wide-column / KV (Cassandra/DynamoDB)**

  * Better for very high scale, multi-region.
  * Use conditional writes for atomic decrement.

You can say:

> “Inventory is stored in a store that supports conditional updates / CAS, often a relational DB or a wide-column DB like DynamoDB or Cassandra, with Redis as a read cache.”

Also often:

* **Redis cache** for `sku → current_availability` used by product pages.
* Source of truth still lives in Inventory DB.

---

## 5. Payments

**Flow:** authorize / capture / refund via 3rd-party gateway.

**Payment Service**

* **Primary DB:**

  * ✅ **Relational DB** (Postgres/MySQL)
* Why:

  * Payment records must be **auditable & consistent**:

    * `payment_id`, `order_id`, `status`, `amount`, `gateway_reference`, `idempotency_key`.
  * You often need to reconcile with the provider; strong consistency & rich queries help.

**Plus:**

* **Secure key store / secrets manager** for API keys.
* No card storage—use gateway tokens.

---

## 6. User, Addresses, Profiles

**User / Identity Service**

* **Primary DB:**

  * ✅ **Relational DB** or **document store**.
* Why:

  * Users, roles, security constraints, login data → relational fits well.
  * Addresses & profile prefs might be JSON blobs.

Some orgs keep:

* Auth core in relational (e.g., email, hashes).
* Profile in separate document DB (e.g., MongoDB).

---

## 7. Fulfillment / OMS (Orders → Warehouse → Shipping)

**Flow:** confirmed order goes to warehouse, picks/pack/ship, track shipments.

**Fulfillment/OMS Service**

* **Primary DB:**

  * ✅ **Relational DB**
* Why:

  * Complex workflows, statuses, multi-step processes.
  * Need strong consistency around shipments, returns, etc.

---

## 8. Notifications (Emails/SMS/Push)

**Flow:** “Order confirmed”, “Shipped”, etc.

**Notification Service**

* **Primary store:**

  * ✅ Often **no heavy primary DB** needed, or
  * A simple **relational/NoSQL** DB to track notification logs.
* **Core pattern:**

  * Consume events from **message queue** (Kafka/SQS).
  * Send email/SMS via providers.
  * Log outcomes to DB (for “view notifications” in app).

---

## 9. Eventing, Logging, Analytics

* **Event bus:** Kafka / Pulsar / Kinesis for domain events:

  * `OrderConfirmed`, `InventoryAdjusted`, etc.
* **Analytics / BI:**

  * ✅ **Data Warehouse** (Snowflake/BigQuery/Redshift).
  * ETL/ELT from operational DBs into warehouse for reporting/dashboards.

---

## 10. How to summarize this in an interview

You might say:

> “I’d use **polyglot persistence**:
>
> * A **relational DB** (Postgres/MySQL) for Orders, Payments, Users, and Fulfillment because they’re financial and workflow-heavy domains that need strong consistency and rich queries.
> * A **NoSQL/key-value store** for Carts and maybe Inventory when scaling out, because access patterns are simple and we need high throughput.
> * A **search index** like Elasticsearch for product search and category browsing.
> * **Redis** as a cache in front of hot reads like product details, inventory snapshots, and session-like data.
> * A **data warehouse** for analytics and reporting.
>
> Each microservice owns its own DB: Catalog owns product data, Inventory owns stock, Orders owns order records, Payment owns payment records, etc. They communicate via synchronous APIs plus an event bus for async flows like notifications and fulfillment.”

If you’d like, I can help you craft a **1–2 minute “DBs and storage” segment** you can drop into any e-commerce system design answer.
