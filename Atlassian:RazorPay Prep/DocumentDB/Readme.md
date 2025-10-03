Implement a simplified, in-memory version of a NoSQL document database like MongoDB.

Document - Map<String,Object> - Value can be primitive or array/list or nested documents.Lets assume JSON style.
Collection - Set of documents
Database has Collection(s)?
logical grouping?

CRUD on documents.
Create / Insert: Add a document to a collection/table - DONE.
Read / Get: Fetch a document by ID or query based on field values. - DONE.
Update: Modify an existing document partially or fully. - DONE.
Delete: Remove a document by ID or based on query - DONE.

Filtering / Querying
Support filtering documents using field-value conditions:
Equality (field == value)
Range (for numbers/dates)
Nested fields (e.g., user.address.city == "Delhi")
Array contains (e.g., tags contains "urgent")

--
Indexes (Optional/Bonus)
Support indexes on fields to speed up queries.
Update indexes on insert/update/delete.

Sample -
// Create a collection
db.createCollection("users");

// Insert a document
Map<String, Object> user1 = Map.of(
"id", "u1",
"name", "Alice",
"age", 30,
"address", Map.of("city", "Bangalore", "zip", "560001")
);
db.insert("users", user1);

// Query by nested field
db.find("users", "address.city", "Bangalore"); // returns user1

// Update a field
db.update("users", "id", "u1", Map.of("age", 31));

// Delete
db.delete("users", "id", "u1");



Document - ID,Map<String,Object>
Collection - Map<String,Document>
Database - Map<String,Collection> - createCollection.

Query - keyType(Simple/Nested) , Key, value, result- Document, Filter type - and/or;
         List<Filter>/Filter - result - Document  , 

Filter - strategy pattern.  - key,value.

QueryEngine - executequery();


Enhancement/optimisation of query by filter.
Indexing.