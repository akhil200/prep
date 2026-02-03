There was hackerrank link, however I was allowed to use my own IDE. I choose hackerrank only but it cost me some time in boilerplate.
Question: Desing order management system for ecommerce.
Basically 4 main functions were to be implemented.

addProduct(productid, quantity)
createOrder(orderid, list of product ids and their corresponding quantities)
confirmOrder(orderid)
getStock(productid)
It was quite easy and straightforward question, however interviewer mentioned that we want to block the inventory of a product when createOrder is called, and reduce the stock when confirmOrder is called. 
I was a bit confused in this and was only able to understand partially. The interviewer left the call and replaced themself with HR for proctoring, saying they will join just before completion of interview. I implemented properly, however for the locking part of inventory, I created cancelOrder function which can be used to cancelOrder and thus at create order the inventory would be reduced, but if cancelOrder is called, it would then again be refilled. The interviewer wasn't happy with the approach so after some thinking, I came with the approach of having two variables being (fully available product count and not yet confirmed but in order product count). I discussed the approach and changes that would be required, the interviewer was happy with my approach but as the time ran out, I was not allowed to make any changes or even run a single test case. Got the feedback that the interviewer was happy with my overall LLD, but I can improve upon clarifying the requirements and time management.

I think this could have been avoided supposed I used my IDE as quite a lot of time went in manually coding getters, setters and constructors.

I recently interviewed at Meesho for the SDE-1 role, and one of the most interesting parts of the process was the machine coding round. The challenge was to build a small but realistic inventory management system for an e-commerce platform within 60 minutes.

The requirements included:

• Creating products with an initial inventory
• Fetching available inventory
• Blocking inventory when a user initiates payment
• Permanently reducing inventory once the payment is confirmed

All data had to be managed using in-memory structures like Maps or Lists, and a driver class was required to demonstrate all functionalities.

There was also a bonus requirement: if an order wasn’t confirmed within five minutes, the blocked inventory should automatically be restored. Implementing this timeout logic added an interesting layer of thought around state management and time-based rollbacks.

Overall, it was a good blend of system design, clean coding, and real-world scenario handling under time constraints. Happy to discuss my approach or share how I structured the solution if it helps anyone preparing for similar interviews.

YOE - 1.2,
Currently working in product based startup