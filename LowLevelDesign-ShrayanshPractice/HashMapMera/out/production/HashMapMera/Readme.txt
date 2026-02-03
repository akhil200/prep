HashMap
array of linked list.
generic
basic operations like put, get
terms like load factor etc.
allow/handle null keys?
how to choose hash functions to minimize - Collisions.
closed chaining(array of linked list) etc.


class - HashMap

inner static class - Entry<K,V> {K key,V value}
static so that does not need to depend on outer class for initialization.
K,V so as to allow generic entities
Can use object,Object as well but it is not type safe.

structure - 
LInkedList<Entry<K,V>>[] buckets
operations - get put remove containskey 
resize/rehashing - 
loadfactor - how much is hashmap allowed to fill - 75% = size/capcaity.
theshold = loadfactor*size.
if(size>threshold) rehash all the keys.

Hash function used - .hashcode()%capacity - points to memory address.
other functions which can be used - (ax+b)%capacity = high collisions.
(ax^2+bx+c)% capacity - overflow.

key - string - ascii value - integer - convert to binary -
binary instead of decimal
1.2^2+2*2^1+3*2^0...
This is recommended hash function.

extensions 
thread safety 
null values
ordered etc.