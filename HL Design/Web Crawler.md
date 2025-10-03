Web Crawler

Crawl 10B pages in 5 days  
Given list of Seed URLs, visit the URL,
parse the content,store the content,
and visit the unvisited URLs.


Parameters -Tech, DB,Scenarios.
understand the high-level data flow and implent a simple system (like our high-level design) which can effectively crawl the web.
discuss the basics of how to handle politeness and adhere to robots.txt
some idea of how to scale the system, but and depth on queueing technologies and rate limiting is not necessarily expected.

Architecture Diagram.


HTML - parse.


DNS resolution -Have a DNS cache for quick lookup of <URL,IP>.
CDNs to store the media in nearby servers.


Scenarios 
Prohibited content/Malicious -Follow rules in Robot.txt  
Timeouts/Not able to get the proper response/Moved URls - Crawler puts such URLs in pubsub, separate daemon to retry moved URLs after certain time(exponential backoff) for 10 times.
Crawler instance goes down?? - Route it to another server, Since Pubsub - URL/message is acked only if it is completely visited else it remains in queue.
Scale 10 B pages in 5 days - 2 MB/page??
Worker instance Bandwidth - 400Gbps - 25000 pages/second - only 30% effective(network bandwidth) - 7500 pages/second  - 15 days in case of 1 machine.
Scale it to 4 Machines for URL fetcher.
For parser workers scales as required.

Visit only unvisited - Either check visited URL db or 
Store hash(HTML content) in bloom filter to identify if the page is not visited.
it also handles the case when 2 pages point to same HTML content.

What if the content of page is updated = recrawl via separate services based on factors like last visited time,popularity etc. after 10 days.


Out of scope 
Generate list of seed URLs
Some URLs might need auth login.

