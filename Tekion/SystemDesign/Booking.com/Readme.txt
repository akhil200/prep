Question: Design a Booking.com-style hotel reservation system.
Result: Strong Hire

Covered:

High-Level Design (HLD): service boundaries, data flow, scaling strategies, component interactions (API Gateway, Search Service, Booking Service, Review Service, etc.)
Low-Level Design (LLD): detailed class/data models, DB schema, API contracts, concurrency control for bookings
Key Requirements:

Search & Filtering (location, dates, price, ratings, amenities)
Availability & Booking
Real-time room availability, concurrency control to prevent double-booking
Booking creation, modification, cancellation
User Reviews & Ratings
Scalability & Reliability
Caching, load balancing, DB sharding by region
High-QPS handling during peak seasons 
API Design & Data Model
Endpoints: /search, /book, /cancel, /reviews
Schema: Hotel, Room, Booking, User, Review tables


Entities
