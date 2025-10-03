Theory
Java Syntax - Slides and Doc go through and practice - write code in different folder before 1 day.
OOP 
Design Pattern - singleton,factory,strategy,observer,command.
Multithreading and concurrency concepts - Bookmyshow etc.
SOLID.
-- Class diagram 


bottom left corner of the ship, left half for a right half for b, 0 based indexing.

Player - name, Ships, check overlapping ships.
Ship - id,size,position,occupied. check overlap.
Battlefield - tracks fired coordinates. validates out of bounds and out of territory constraints.
// can be 2d grid as well..

  Pure data objects with minimal business logic:
  - Player.java:6-49 - Manages player state and ship collections
  - Battlefield.java:6-60 - Handles grid state and territory validation
  - Position.java - Represents coordinates
  - Ship.java - Encapsulates ship properties and state

Service - 
init game - O(1)
add ship = create position, ship, perform validation for out of bounds/out of territory/overlapping ships.  O(no of ships*size)
can be done via separate service but that would increase the no of classes unnecessarily.

start game - validate fields , while(game is over){play turn}
play turn - choose a random target in opponents territory which is not fired previously.
fire the target 
determine if the target has ship, accorindgly if game is over then update winner, else print shot missed and switch turn/continue the game.

#1. functionality done - alternatives/ modifications which could be done?
#2. Separation of concerns - 

  - model/ - Data representation (Player, Ship, Battlefield, Position)
  - service/ - Business logic (BattleshipGameService)
  - strategy/ - Firing algorithms (FiringStrategy interface, implementations)
  - util/ - Validation utilities (GameValidator)
  - exception/ - Error handling (custom exceptions)
above model description.

#3. testing  - 6 test cases. base case/edge case/error case all handled.

#4. Abstraction, object oriented concpets, design pattern.

Abstraction instance - Client just calls game.startgame() 
internal implementation details are hidden and kept as part of battleship game service.
hiding internal implementation and showing only the required features or set of services that are offered
Encapsulation - hiding the data of the class and restricting access to the outside world.
fields of All the model classes are kept as private.
Inheritance - execption classes.
Polymorphism - Same(whenever the excpetions are created by the code).

Strategy pattern - 
Multiple strategies for slecting target for firing - 
#1.Random manner
#2.Smart manner 
etc.
Class pattern - Battleship game service has a firing strategy which have concrete implementations. 
depending on the preferred firing strategy user creates instance of battleship game and proceeds further.


We can easily add/modify strategy without modifying old code -  Open/Closed Principle — add new strategies without modifying old code.
Game logic remains unchanged when strategy changes.
loose coupling b/w ... and ... /Separation of concerns.

Runtime flexibility: strategies can change during execution.

Singleton pattern 
Battleship game service has only one instance so as to avoid any duplicates.
Prevents multiple conflicting game states.


remove double locking and make it simple synchronized method / one version without singleton(easier for testing).

Double-checked locking prevents race conditions (SingletonExample.java:49-92)
Multiple threads get same instance safely
// Thread-safe singleton instance getter
    public static BattleshipGameService getInstance() {
        if (instance == null) {
            synchronized (lock) {
                if (instance == null) {
                    instance = new BattleshipGameService();
                }
            }
        }
        return instance;
    }

testing difficulty
 Test 1 affects Test 2 because they share the same instance
 Must call resetInstance() between tests manually.
concurrency issues.
 Only one game can exist at a time
 Cannot support multiple simultaneous games
 Problematic for multiplayer scenarios or parallel tournaments


Flow : 30-45 minutes. 
requirement and assumption
model and functionalities.
strategy and singleton.
testing and exception handling.
abstract and object oriented.
what could be done differently?
extensions and followups.

Discuss the implementation(Reason behind choice/approach, Mention 2 design pattern - 
demonstrate understanding of requirement and handle ambiguity and mention assumptions)
Modification of requirement and implement on spot.


Mock 
Discussion -:
Problem statement - understanding and assumption.
Model and flow/functionalities.
following
ut/concurrency etc.
extension - GPT. - 
Solution discussion of machine coding round. 
Added functionality that there should be two modes automatic fire and manual fire. 
create enum class, use enum in main method, create game instance based on enum,
while game instance creation/constructor initialise firing strategy accordingly. 
and add one more class wrt manaul firing strategy where inside select target - take input from user, validate the input, and continue the game - Done.

Follow up question what if missile has a range and it can destroy all the blocks in its range in all 8 directions.

done.

This was essentially a code walkthrough with two engineers from the team. Using the example they'd provided, I explained the flow and logic across each function.

They asked questions around concurrency and thread safety. My code was not thread safe and I told them in the interest of velocity I have written this, but ya i would introduce locks otherwise. They also asked some questions around different scenarios and how I would implement that.

It felt more like a peer review than a grilling interview, and overall, the round went smoothly.

Discussion with interviewer on solution
Used multiple design patterns and all
Intervewer was Lead and seemed impressed with solution and explanation
Asked me to tweak the code and run it, did it easily
Key: Spend enough time with code, solve all requirements even bonus, be ready for tweaks

briefly exaplin how it can be Solved using binary search on 2D plane


different type of ships(inheritance). multiple games online(map , gameid, factory pattern).

Real-Time Multiplayer

  // What if players made moves simultaneously:
  class MultiplayerGame {
      void processPlayerMove(Player player, Position target) {
          // Multiple players could fire at same time
          // Need thread-safe game state updates
      }
  }
Current Problem: Game is turn-based, not real-time.


what are problems in your code? how it can be optimised?


Parameters - 
● Code Should be working
● Code readability and testability
● Separation Of Concerns
● Abstraction
● Object-Oriented concepts.
● Language proficiency.
● Exception Handling
● Scalability
● Test Coverage (Bonus Points)

Your code should cover all the mandatory functionalities explained above.
● Your code should be executable and clean.
● Your code should be properly refactored, and exceptions should be gracefully handled.
● Appropriate errors should be displayed on console when user input violates the rules of
the game.


OOP

SOLID 
Separation of concerns - 
Each ..


Concurrency 



