Users can place order(buy/sell)
order can be executed - users can see the status
users can see their holdings and transactions/orders
user can see the stock prices

Bonus Feature (It's optional only If you get time solve)
1.) Elimainate all the orders after their expiry date.



Entities
User - id,name,emailid,List<Holding>
Order - id,type,quantity,price,stock,status
Stock - id,name,price
Holding - stock,quantity,totalPrice
OrderMatchingEngine
OrderBook - SellOrder,BuyOrder
System - List<Stock>, List<Order>
Main - createSellOrder,createBuyOrder,viewStockPrice, getHoldings.


Flow 
User creates order,
orderbook have buyorder and sellorder.
whenever order is placed,
check if matching trade found using ordermatchingengine
if yes, then well and good - update holdings of users and status of order as executed.
if no, simply add to orderbook and print - order taken, will be executedlater.


matching engine logic.
order - id,type,quantity,price,stock,status
list<order> buyorder
list<order> sellorder


A trade can only be made when selling price is greater than or equal to buying price. If a there are multiple ways then choose the order with older rank.


Concurrency - Order have reentrant lock and lock()/unlock() methods.
while iterating orders inside matching engine, order is locked first, then condition check is done , then order is unlocked.

Actual question
Implement an order matching system for a stock exchange. Traders place Buy and Sell orders for a stock indicating the price and quantity. Each order gets entered into the exchange’s order-book and remains there until it is matched. Order matching is attempted whenever a new order is added.

The exchange follows a FirstInFirstOut Price-Time order-matching rule, which states that: "The first order in the order-book at a price level is the first order matched. All orders at the same price level are filled according to time priority." The exchange works like a market where lower selling prices and higher buying prices get priority.

A trade is executed when a buy price is greater than or equal to a sell price. The trade is recorded at the price of the sell order regardless of the price of the buy order.

Your program should take as input:

Order ID.
Time.
Stock.
Buy/Sell.
Price.
Quantity.
The output should be

Buy Order ID
Sell Price
Quantity
Sell Order ID
Input format: <buy/sell>
Output format:

SAMPLE INPUT-OUTPUT

INPUT:
#1 09:45 BAC sell 240.12 100
#2 09:46 BAC sell 237.45 90
#3 09:47 BAC buy 238.10 110
#4 09:48 BAC buy 237.80 10
#5 09:49 BAC buy 237.80 40
#6 09:50 BAC sell 236.00 50

OUTPUT:
#3 237.45 90 #2
#3 236.00 20 #6
#4 236.00 10 #6
#5 236.00 20 #6

Input needs to be read from a text file, and output should be printed to console. Your program should execute and take the location to the test file as parameter.


https://leetcode.com/discuss/post/2079858/stock-exchange-lld-by-anonymous_user-mayb/


There exist a stock/Trading System.
1.) Users can place/modify/cancel Orders.
2.) A trade can only be made when selling price is greater than or equal to buying price. If a there are multiple ways then choose the order with older rank.
3.) Maintain a OrderBook which will keep track of unexecuted Orders.
4.) Maintain state for a trade.

-->Maintain Concurrency & thread safety, deal with Exceptions as well.
-->Input/Output are not given, you can create urself.

example he gave me to understand (i dont remember correctly but similar to this)
user1 buys abc order.
user2 sells abc order.

Bonus Feature (It's optional only If you get time solve)
1.) Elimainate all the orders after their expiry date.

User will be able to buy/sell stocks
User can make transactions
User can check list of stock they bought
If price of stock goes up/down then it should also reflect in the users account