Low-Level Design (LLD) (60 minutes): This round focused on Low-Level Design, specifically designing an elevator system. The discussion included creating a UML diagram, implementing assignment logic, defining scheduling strategies, and ensuring a clean Object-Oriented Programming (OOP) design.

You need to design the classes and logic for an elevator system. Instead of drawing diagrams, write the class structures and methods that capture the behavior.

Requirements:

Add requests from users.
Assign a request to the most suitable elevator.
Move the elevator floor by floor while updating its state.
Open/close doors when reaching requested floors.
Example:

Building has 3 elevators:
Elevator A: at 2nd floor, moving up.
Elevator B: at 5th floor, idle.
Elevator C: at 8th floor, moving down.
Request comes from 4th floor (up).
System should allocate Elevator B as it is idle and closest.


 Elevator System - LLD Data Model & Approach

  Problem Summary

  Design an elevator system that:
  1. Accepts user requests (floor + direction)
  2. Assigns requests to the most suitable elevator
  3. Moves elevators floor-by-floor, updating state
  4. Opens/closes doors at requested floors

  ---
  Core Entities & Responsibilities

  ┌─────────────────────────────────────────────────────────────────┐
  │                      ELEVATOR SYSTEM                            │
  ├─────────────────────────────────────────────────────────────────┤
  │  ElevatorSystem (Orchestrator)                                  │
  │       │                                                         │
  │       ├── ElevatorController (Dispatcher/Scheduler)             │
  │       │       └── ElevatorSelectionStrategy (Strategy Pattern)  │
  │       │                                                         │
  │       └── List<ElevatorCar> (Actual Elevators)                  │
  │               ├── Door                                          │
  │               ├── Display                                       │
  │               └── InternalButtons                               │
  │                                                                 │
  │  Request (External & Internal)                                  │
  └─────────────────────────────────────────────────────────────────┘

  ---
  1. Enums

  | Enum          | Values                  | Purpose                     |
  |---------------|-------------------------|-----------------------------|
  | Direction     | UP, DOWN, IDLE          | Elevator movement direction |
  | ElevatorState | MOVING, IDLE, DOOR_OPEN | Current state of elevator   |
  | DoorState     | OPEN, CLOSED            | Door status                 |

  ---
  2. Core Classes & Responsibilities

  Request

  class Request {
      int sourceFloor;       // Where request originated
      int destinationFloor;  // Where user wants to go (optional for external)
      Direction direction;   // UP or DOWN
      long timestamp;        // For FCFS or priority
  }
  Responsibility: Represents a user's request (external button press or internal floor selection)

  ---
  ElevatorCar

  class ElevatorCar {
      int id;
      int currentFloor;
      Direction direction;
      ElevatorState state;
      Door door;
      Display display;
      TreeSet<Integer> upStops;    // Floors to stop going UP
      TreeSet<Integer> downStops;  // Floors to stop going DOWN

      void addStop(int floor, Direction dir);
      void moveOneFloor();
      void openDoor();
      void closeDoor();
      boolean canServe(Request request);  // Check if elevator can serve
  }
  Responsibility: Represents physical elevator - manages its stops, movement, door operations

  ---
  Door

  class Door {
      DoorState state;

      void open();
      void close();
  }
  Responsibility: Door open/close operations

  ---
  Display

  class Display {
      int floor;
      Direction direction;

      void update(int floor, Direction dir);
  }
  Responsibility: Shows current floor and direction to passengers

  ---
  ElevatorController

  class ElevatorController {
      List<ElevatorCar> elevators;
      ElevatorSelectionStrategy strategy;

      void addExternalRequest(int floor, Direction direction);
      void addInternalRequest(int elevatorId, int floor);
      ElevatorCar selectElevator(Request request);
      void step();  // Move all elevators one step (simulation)
  }
  Responsibility: Central dispatcher - receives requests, delegates to strategy, coordinates elevators

  ---
  ElevatorSelectionStrategy (Strategy Pattern)

  interface ElevatorSelectionStrategy {
      ElevatorCar selectElevator(Request request, List<ElevatorCar> elevators);
  }

  Implementations:

  | Strategy                | Logic                                         |
  |-------------------------|-----------------------------------------------|
  | NearestElevatorStrategy | Select closest elevator considering direction |
  | ZoneBasedStrategy       | Each elevator serves specific floor ranges    |
  | LeastLoadedStrategy     | Select elevator with fewest pending stops     |

  ---
  ElevatorSystem (Facade)

  class ElevatorSystem {
      ElevatorController controller;
      int totalFloors;
      int totalElevators;

      void initialize(int floors, int elevators);
      void requestElevator(int floor, Direction dir);  // External request
      void selectFloor(int elevatorId, int floor);     // Internal request
      void run();  // Simulation loop
  }
  Responsibility: Entry point / Facade - simplifies interaction with the system

  ---
  3. Selection Algorithm (SSTF - Shortest Seek Time First)

  For a request at floor F with direction D:

  1. PRIORITY 1: Elevator moving TOWARDS F in SAME direction
     - Example: Request UP at floor 4, Elevator at floor 2 moving UP → BEST

  2. PRIORITY 2: IDLE elevator closest to F
     - Example: Request at floor 4, Idle elevator at floor 5 → GOOD

  3. PRIORITY 3: Elevator moving AWAY but will reverse
     - Example: Request UP at 4, Elevator at 6 moving UP (will reverse) → OK

  4. Calculate cost = |currentFloor - requestedFloor| + directionPenalty
  5. Select elevator with MINIMUM cost

  ---
  4. Class Diagram (Simplified)

                      ┌──────────────────┐
                      │  ElevatorSystem  │
                      │    (Facade)      │
                      └────────┬─────────┘
                               │
                      ┌────────▼─────────┐
                      │ElevatorController│
                      │   (Dispatcher)   │
                      └────────┬─────────┘
                               │
           ┌───────────────────┼───────────────────┐
           │                   │                   │
           ▼                   ▼                   ▼
     ┌───────────┐    ┌────────────────┐    ┌───────────┐
     │ElevatorCar│    │ElevatorCar     │    │ElevatorCar│
     │    (A)    │    │     (B)        │    │    (C)    │
     └─────┬─────┘    └───────┬────────┘    └─────┬─────┘
           │                  │                   │
      ┌────┴────┐        ┌────┴────┐         ┌────┴────┐
      │Door     │        │Door     │         │Door     │
      │Display  │        │Display  │         │Display  │
      └─────────┘        └─────────┘         └─────────┘

     ┌─────────────────────────────────────┐
     │    ElevatorSelectionStrategy        │
     │         <<interface>>               │
     └───────────────┬─────────────────────┘
                     │
       ┌─────────────┼─────────────┐
       ▼             ▼             ▼
   Nearest       ZoneBased    LeastLoaded
   Strategy      Strategy      Strategy

  ---
  5. Flow Example

  Building: 3 elevators
  - Elevator A: Floor 2, Moving UP
  - Elevator B: Floor 5, IDLE
  - Elevator C: Floor 8, Moving DOWN

  Request: Floor 4, Direction UP

  Step 1: Controller receives request
  Step 2: Strategy evaluates:
     - A: at 2, moving UP → cost = |4-2| = 2 (same direction bonus)
     - B: at 5, IDLE → cost = |4-5| = 1 (idle is good)
     - C: at 8, moving DOWN → cost = |4-8| + penalty = 4+ (wrong direction)

  Step 3: Select B (closest idle)
  Step 4: B adds floor 4 to its stops
  Step 5: B moves: 5 → 4, opens door, closes door

  ---
  6. Key Design Patterns Used

  | Pattern             | Where                     | Why                                                    |
  |---------------------|---------------------------|--------------------------------------------------------|
  | Strategy            | ElevatorSelectionStrategy | Swap scheduling algorithms without changing controller |
  | Facade              | ElevatorSystem            | Simple API for external callers                        |
  | State               | ElevatorState/DoorState   | Clean state transitions                                |
  | Observer (optional) | Display updates           | Notify display when floor changes                      |

  ---
  7. Extension Points

  1. Emergency Mode - Override all elevators to ground floor
  2. VIP Elevator - Dedicated elevator for certain floors
  3. Load Sensor - Skip if elevator is full
  4. Maintenance Mode - Take elevator out of service

  This design is modular, testable, and follows SOLID principles. Want me to implement any specific component?


workflow for System.run() - while(any elevator have stops) { for each elevator having stops - move that elevator by 1 step.}

Scan algo -
request comes for particular floor -:


---
theory 
You need to design the classes and logic for an elevator system. Instead of drawing diagrams, write the class structures and methods that capture the behavior.



Requirements:

Add requests from users.
Assign a request to the most suitable elevator.
Move the elevator floor by floor while updating its state.
Open/close doors when reaching requested floors.
Example:

Building has 3 elevators:
Elevator A: at 2nd floor, moving up.
Elevator B: at 5th floor, idle.
Elevator C: at 8th floor, moving down.
Request comes from 4th floor (up).
System should allocate Elevator B as it is idle and closest.


--
Requirements

x number of elevators inside a building of m floors.
choose the elevator requested at particular floor f.
once elevator is chosen, it should stop at the specified floor and take people to the target floor.

States: The elevator car must be able to go up, go down, or be at a stop position (1:04).
Passenger Transfer: It must transfer passengers from one floor to another (1:16).
Capacity: It must have a defined maximum weight and number of passengers it can carry (1:28).
Doors: The doors must open only when the elevator is at a stop position (2:12).
Buttons: There should be buttons inside to select floors and outside to call the elevator, as well as emergency buttons (2:23).
Display: Both inside and outside, there should be a display showing the current floor and direction (

Entities

Elevator - Button, Screen, id, capacity,direction, currentFloor, open/close(), stop(),  move(), state - moving/idle.
System - List<Floor>,List<Elevator>, chooseElevator()
Main -

Elevator selection strategy -
Strategy 1 - nearest elevator in requested direction, if not available simply the nearest elevator.
strategy2 - based on target floor- currentfloor.


FCFS (First-Come, First-Served): The simplest strategy where the elevator is assigned to the request in the order it was received, regardless of the destination.

Shortest Seek Time First: The elevator that can reach the requested floor with the least amount of travel time is assigned the request.
min(nearest idle elevator,nearest moving elevator in that direction)
if no such elevator, then elevator whose final destination is closest to the requested floor.
time wise efficient.


SCAN (or Elevator Algorithm): The elevator moves in one direction (e.g., up) and services all requests in that direction before reversing. It then services requests in the other direction.

LOOK: A variant of SCAN where the elevator only travels to the last request in a given direction, rather than to the last floor of the building, which optimizes travel time by avoiding unnecessary movement.

enery wise efficient since direction switch is costly energy wise.


C-SCAN (Circular SCAN): The elevator moves in one direction and, once it reaches the end, immediately returns to the beginning without servicing requests on the return trip, and then repeats the process. This avoids long waiting times for requests at the other end of the building.

Zonal Selection: Elevators are assigned to specific zones or floors within a building and are responsible for handling all requests within that zone.

Then the inteviewer asked to design an elevator system (more on the logic side rather than high level design) which is time efficient as well as energy efficient. I gathered the requirements. Wrote downt the use cases/scenarios. Explained them.


So overall, I’d use a cost-based scheduler that assigns each hall call to the most suitable elevator based on distance, direction, and load, and each elevator would run a SCAN-like strategy in one direction, then reverse. On top of that, I’d add policies for idle parking and peak/off-peak modes to trade off between time efficiency and energy consumption.


Here is a clean, interview-ready comparison of **pros and cons** for each elevator scheduling algorithm you listed.
These apply directly to both OS disk scheduling (where many originate) *and* elevator dispatching logic.

---

# ✅ **1. FCFS (First-Come, First-Served)**

### **Pros**

* Very simple to implement.
* Fair in terms of order — no starvation.
* Predictable behavior.

### **Cons**

* Very **inefficient** in high-traffic buildings.
* Can cause **long travel times** and zig-zag motion.
* Requests far apart cause excessive energy use.
* Poor average wait time.

---

# ✅ **2. SSTF (Shortest Seek Time First)**

(*Closest-elevator-first*)

### **Pros**

* Reduces average response time.
* Minimizes unnecessary travel.
* More energy-efficient than FCFS.
* Good for typical mid-rise traffic.

### **Cons**

* Can cause **starvation**: far-away requests may be delayed indefinitely.
* System can get stuck oscillating between nearby floors.
* If multiple requests come from one region, others wait a long time.

---

# ✅ **3. SCAN (Elevator Algorithm)**

(*Serve everything going UP, then everything going DOWN*)

### **Pros**

* Smooth, predictable movement.
* Great for heavy load — reduces random oscillations.
* Minimizes direction changes (energy efficient).
* No starvation.

### **Cons**

* Requests in the **opposite direction** wait longer.
* End floors get served more predictably but mid-floor up/down requests may wait longer.
* May travel to floors without passengers (if using simple SCAN).

---

# ✅ **4. LOOK**

### **Pros**

* More efficient than SCAN because the elevator only travels **up to the last request**, not to the top/bottom floor.
* Reduces unnecessary motion → saves time & energy.
* No starvation.
* Good balance between fairness and efficiency.

### **Cons**

* Still biased by direction (up-moving requests get service before down-moving ones).
* Might still cause longer waits if traffic is highly unbalanced.

---

# ✅ **5. C-SCAN (Circular SCAN)**

### **Pros**

* Very fair: all requests waiting in one direction get similar response times.
* Avoids long delays for requests arriving far from elevator's current direction.
* Great for buildings with heavy **uniform traffic**.
* Predictable and stable.

### **Cons**

* Elevator travels a **full loop**, skipping servicing in return direction → longer total travel distance.
* Higher energy consumption.
* Requests behind the elevator may wait an entire cycle.

---

# ✅ **6. Zonal Selection**

### **Pros**

* Reduces congestion — each elevator handles a region.
* Excellent for **skyscrapers** (common in real-world elevator systems).
* Improves predictability: people know which elevator typically serves their region.
* Reduces waiting time during peak hours.
* Elevators avoid long-distance cross-zone travel → more energy efficient.

### **Cons**

* If traffic load is uneven (e.g., many calls in one zone), that zone’s elevator may be overloaded.
* Inflexibility — a lightly used elevator in a quiet zone can’t help a busy zone.
* Harder to design optimal zones; dynamic load changes make tuning difficult.

---

# 📌 Summary Table

| Algorithm  | Pros                                            | Cons                             |
| ---------- | ----------------------------------------------- | -------------------------------- |
| **FCFS**   | Simple, fair                                    | Very inefficient, long waits     |
| **SSTF**   | Minimal travel, fast avg response               | Starvation, oscillation          |
| **SCAN**   | Predictable, no starvation, energy-efficient    | Slow reverse-direction service   |
| **LOOK**   | Optimized SCAN, less travel                     | Direction-biased delays          |
| **C-SCAN** | Fair, uniform waiting time                      | More total travel, higher energy |
| **Zonal**  | Great for high-rise traffic, efficient in zones | Load imbalance, inflexible       |

---

# Want me to tie this to your **elevator system interview question**?

I can summarize which algorithm:

* Minimizes **max wait time**
* Minimizes **average wait time**
* Minimizes **energy**
* Works best under peak traffic
* Works best under bursty/unpredictable loads

Just tell me — I can craft the perfect interview-ready explanation.



