stock broker system HLD
FRs
place an order and cancel an order for stock(limit per order and during trading hours only).
user should be able to add the funds.
Matching of the trades - Maintain order book.
Execute and confirm trade - Update order status.
publish data to market regarding volume of stock etc.
get historical prices of stocks.
Get order history/ current portfolio.


NFRs
scale - no of users - 10k, no of stock entities - 10k, no of transactions- 1B/day.
Low latency
Availability.
Fault tolerance


Entities 

Order
Stock 
User
Payment
Holdings
orderbook
trade
market data



APIs
Post v1/order {stock ,buy/sell,price,quantity} - {id, time,status(created/completed)}
Get v1/order/{order_id} - {}
Get v1/portfolio/{user_id} - {[list of holdings]}

Get v1/prices/{stock_id}?startTime=?endTime= - {}

Post v1/cancelOrder {} - {}

endpoint for add funds.

Component diagram

User - Api GATEWAY - order service - DB 
matching engine - confirmation - users.
                -> Market data publisher.


DB schema - 

Stock - symbol, id, price.
Order - Map<stock,quantity>
User - holdings.
Payment 
Holdings - 
orderbook - 
trade
market data


market historical prices = time series DB.

dynamo DB - scalable, fault tolerant and atomic transactions upto 200 operations,
read heavy, low latency.




Flows-:


order placement
order book matching - redis sorted sets/ max heap ,min heap - real time updates , lighting fast.
trade execution
market data publisher - real time stream from trade service pushed to queue which then updates time series DB - through put is higher


Ensuring Real-Time Updates/low latency
A. In-Memory Processing
Order books and matching engines run in memory (not on disk) for ultra-fast reads/writes.
Use lock-free/concurrent data structures for microsecond operations.

B. Fast, Efficient Networking
UDP Multicast for market data: One-to-many, sub-millisecond fanout.
WebSocket/TCP for order entry and retail market data.

Keep network stack close to the hardware (colocated/colocation facilities for HFTs)



protocols 
Excellent question! The **choice of protocol** for market data and order entry in a stock exchange system is driven by **latency, reliability, scalability, and ecosystem integration**. Here’s a breakdown for both **order entry/matching** and **market data dissemination**:

---

## **1. Order Entry / Trade Confirmation (Client ↔ Exchange)**

### **Protocols Used:**

* **FIX (Financial Information Exchange) Protocol**

  * **Industry standard** for electronic trading (global adoption: equities, futures, FX, etc.)
  * Text-based, reliable, supports session management, acks, and order types.
  * **TCP-based** (ensures order, reliability).
  * Good for brokers, institutions, and exchange integration.

* **WebSocket/REST**

  * For modern web/mobile APIs or retail clients.
  * WebSocket enables real-time bidirectional comms over TCP, suitable for <100ms latencies.
  * REST for less latency-sensitive, ad-hoc interactions.

* **Custom Binary Protocols**

  * Some exchanges (e.g., for HFT, colocated clients) use ultra-fast, proprietary, binary protocols over TCP/UDP for lowest possible latency.

---

## **2. Market Data Dissemination (Exchange → Many Clients)**

### **Protocols Used:**

* **UDP Multicast (often with FAST/FIX/SBE encoding)**

  * For **ultra-low latency, one-to-many broadcast** to hundreds/thousands of clients.
  * Used by most major exchanges for market data feeds.
  * **No retransmission:** Clients must detect packet loss and use recovery feeds if needed.
  * Examples: NYSE OpenBook, CME MDP, NASDAQ ITCH, etc.

* **TCP (Unicast or Multicast)**

  * More reliable, but slightly higher latency and less scalable for thousands of recipients.

* **WebSocket**

  * Used by many broker APIs, fintechs, and for web/mobile platforms.
  * Runs over TCP, easy to use, bi-directional, supports subscription models.
  * Ideal for terminals, dashboards, less latency-critical apps.

* **Kafka/NATS/Pulsar Streams**

  * For downstream services, analytics, or vendor integrations (cloud-native, scalable, internal use).

* **FIX/FAST Protocol**

  * Standard encoding for both TCP and UDP feeds (low-latency, compact, with field-based encoding).

---

## **Comparison Table**

| Use Case             | Protocol(s)        | Why                                           |
| -------------------- | ------------------ | --------------------------------------------- |
| Order Entry/Confirm  | FIX/TCP, WebSocket | Reliable, acks, order, rich semantics         |
| Market Data (Pro)    | UDP Multicast+FAST | Ultra-fast, many-to-many, low overhead        |
| Market Data (Retail) | WebSocket/TCP      | Real-time, easier integration, cross-platform |
| Internal Streams     | Kafka/NATS/Pulsar  | Reliable, scalable, async, pub/sub            |

---

## **Recommendation:**

* **Order Entry/Confirm:**

  * **FIX over TCP** for brokers, institutions, and algo traders.
  * **WebSocket** for retail/API trading.

* **Market Data:**

  * **UDP Multicast (FAST/SBE/ITCH)** for professional/HFT, institutional clients.
  * **WebSocket** (or REST polling) for terminals/web/mobile.
  * **Kafka/Pulsar** internally for data distribution and downstream consumers.

---

## **Summary**

* **FIX/TCP** (order entry, confirmations)
* **UDP Multicast + FAST/ITCH/SBE** (market data, pro feeds)
* **WebSocket/TCP** (web/retail clients, APIs)
* **Kafka/NATS/Pulsar** (internal scaling, reliability, async)

---

**Want a sample message format, or deep dive into FIX or UDP multicast recovery?**
Let me know what you’d like next!


NFRs


Matching algo?
