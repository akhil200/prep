import java.util.TreeSet;

public class ElevatorCar {
    private final int id;
    private final String name;
    private int currentFloor;
    private Direction direction;
    private ElevatorState state;
    private final Door door;
    private final Display display;
    private final int minFloor;
    private final int maxFloor;

    // TreeSet for efficient floor ordering
    private final TreeSet<Integer> upStops;    // Floors to stop when going UP
    private final TreeSet<Integer> downStops;  // Floors to stop when going DOWN

    public ElevatorCar(int id, String name, int minFloor, int maxFloor) {
        this.id = id;
        this.name = name;
        this.currentFloor = minFloor;
        this.direction = Direction.IDLE;
        this.state = ElevatorState.IDLE;
        this.door = new Door();
        this.display = new Display();
        this.minFloor = minFloor;
        this.maxFloor = maxFloor;
        this.upStops = new TreeSet<>();
        this.downStops = new TreeSet<>();
    }

    // Add a stop to appropriate queue based on direction
    public void addStop(int floor, Direction requestDirection) {
        if (floor < minFloor || floor > maxFloor) {
            System.out.println("Invalid floor: " + floor);
            return;
        }

        if (requestDirection == Direction.UP) {
            upStops.add(floor);
        } else if (requestDirection == Direction.DOWN) {
            downStops.add(floor);
        } else {
            // For internal requests or IDLE, add based on relative position
            if (floor >= currentFloor) {
                upStops.add(floor);
            } else {
                downStops.add(floor);
            }
        }

        // If elevator was idle, set direction
        if (state == ElevatorState.IDLE && direction == Direction.IDLE) {
            if (floor > currentFloor) {
                direction = Direction.UP;
            } else if (floor < currentFloor) {
                direction = Direction.DOWN;
            }
            state = ElevatorState.MOVING;
        }

        System.out.println("  Elevator " + name + ": Added stop at floor " + floor);
    }

    // Add destination floor (internal button press)
    public void addDestination(int floor) {
        if (floor < minFloor || floor > maxFloor) {
            System.out.println("Invalid floor: " + floor);
            return;
        }

        if (floor > currentFloor) {
            upStops.add(floor);
        } else if (floor < currentFloor) {
            downStops.add(floor);
        }
        // If same floor, do nothing

        System.out.println("  Elevator " + name + ": Destination floor " + floor + " added");
    }

    // Move elevator one floor in current direction
    public void move() {
        if (door.isOpen()) {
            door.close();
        }

        if (direction == Direction.UP) {
            moveUp();
        } else if (direction == Direction.DOWN) {
            moveDown();
        } else {
            // Check if there are pending stops
            decideNextDirection();
        }

        display.update(currentFloor, direction);
    }

    private void moveUp() {
        Integer nextStop = upStops.ceiling(currentFloor);

        if (nextStop == null) {
            // No more stops upward, switch direction
            direction = Direction.DOWN;
            state = downStops.isEmpty() ? ElevatorState.IDLE : ElevatorState.MOVING;
            if (state == ElevatorState.IDLE) {
                direction = Direction.IDLE;
            }
            return;
        }

        if (currentFloor < nextStop) {
            currentFloor++;
            state = ElevatorState.MOVING;
            System.out.println("  Elevator " + name + ": Moving UP to floor " + currentFloor);
        }

        // Check if we've reached a stop
        if (upStops.contains(currentFloor)) {
            arriveAtFloor();
            upStops.remove(currentFloor);
        }
    }

    private void moveDown() {
        Integer nextStop = downStops.floor(currentFloor);

        if (nextStop == null) {
            // No more stops downward, switch direction
            direction = Direction.UP;
            state = upStops.isEmpty() ? ElevatorState.IDLE : ElevatorState.MOVING;
            if (state == ElevatorState.IDLE) {
                direction = Direction.IDLE;
            }
            return;
        }

        if (currentFloor > nextStop) {
            currentFloor--;
            state = ElevatorState.MOVING;
            System.out.println("  Elevator " + name + ": Moving DOWN to floor " + currentFloor);
        }

        // Check if we've reached a stop
        if (downStops.contains(currentFloor)) {
            arriveAtFloor();
            downStops.remove(currentFloor);
        }
    }

    private void decideNextDirection() {
        if (!upStops.isEmpty()) {
            direction = Direction.UP;
            state = ElevatorState.MOVING;
        } else if (!downStops.isEmpty()) {
            direction = Direction.DOWN;
            state = ElevatorState.MOVING;
        } else {
            direction = Direction.IDLE;
            state = ElevatorState.IDLE;
        }
    }

    private void arriveAtFloor() {
        state = ElevatorState.DOOR_OPEN;
        System.out.println("  Elevator " + name + ": Arrived at floor " + currentFloor);
        door.open();
        // Simulate door open time - in real system this would be async
        door.close();
        state = ElevatorState.MOVING;
    }

    // Check if elevator can efficiently serve a request
    public boolean canServeEfficiently(int floor, Direction requestDirection) {
        if (state == ElevatorState.IDLE) {
            return true;
        }

        // Can serve if moving towards the floor in same direction
        if (direction == Direction.UP && requestDirection == Direction.UP) {
            return floor >= currentFloor;
        }
        if (direction == Direction.DOWN && requestDirection == Direction.DOWN) {
            return floor <= currentFloor;
        }

        return false;
    }

    // Calculate cost to serve a request (lower is better)
    public int calculateCost(int floor, Direction requestDirection) {
        int distance = Math.abs(currentFloor - floor);

        if (state == ElevatorState.IDLE) {
            return distance;
        }

        // Same direction and can pick up on the way
        if (canServeEfficiently(floor, requestDirection)) {
            return distance;
        }

        // Need to reverse or serve after current path - add penalty
        return distance + maxFloor * 2;
    }

    public boolean hasStops() {
        return !upStops.isEmpty() || !downStops.isEmpty();
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getCurrentFloor() {
        return currentFloor;
    }

    public Direction getDirection() {
        return direction;
    }

    public ElevatorState getState() {
        return state;
    }

    public Display getDisplay() {
        return display;
    }

    // For testing/initialization
    public void setCurrentFloor(int floor) {
        this.currentFloor = floor;
        this.display.update(floor, direction);
    }

    public void setDirection(Direction direction) {
        this.direction = direction;
        if (direction != Direction.IDLE) {
            this.state = ElevatorState.MOVING;
        }
    }

    @Override
    public String toString() {
        return "Elevator " + name + " [Floor=" + currentFloor +
               ", Direction=" + direction +
               ", State=" + state +
               ", UpStops=" + upStops +
               ", DownStops=" + downStops + "]";
    }
}
