import java.util.PriorityQueue;
import java.util.Collections;

/**
 * Heap-based SCAN implementation for elevator stops.
 *
 * Uses two heaps:
 * - Min-Heap for UP direction: gives next closest floor above
 * - Max-Heap for DOWN direction: gives next closest floor below
 *
 * When direction changes, remaining requests from one heap
 * are transferred to the other.
 */
public class ElevatorCarHeapBased {
    private final int id;
    private final String name;
    private int currentFloor;
    private Direction direction;
    private ElevatorState state;
    private final Door door;
    private final Display display;
    private final int minFloor;
    private final int maxFloor;

    // Min-Heap: For floors to visit when going UP (smallest first)
    private PriorityQueue<Integer> upHeap;

    // Max-Heap: For floors to visit when going DOWN (largest first)
    private PriorityQueue<Integer> downHeap;

    public ElevatorCarHeapBased(int id, String name, int minFloor, int maxFloor) {
        this.id = id;
        this.name = name;
        this.currentFloor = minFloor;
        this.direction = Direction.IDLE;
        this.state = ElevatorState.IDLE;
        this.door = new Door();
        this.display = new Display();
        this.minFloor = minFloor;
        this.maxFloor = maxFloor;

        // Min-Heap for UP (natural ordering - smallest first)
        this.upHeap = new PriorityQueue<>();

        // Max-Heap for DOWN (reverse ordering - largest first)
        this.downHeap = new PriorityQueue<>(Collections.reverseOrder());
    }

    /**
     * Add a stop request.
     * Places in appropriate heap based on floor position relative to current.
     */
    public void addStop(int floor, Direction requestDirection) {
        if (floor < minFloor || floor > maxFloor) {
            System.out.println("Invalid floor: " + floor);
            return;
        }

        if (floor == currentFloor) {
            return; // Already here
        }

        // Add to appropriate heap based on position
        if (floor > currentFloor) {
            if (!upHeap.contains(floor)) {
                upHeap.offer(floor);
            }
        } else {
            if (!downHeap.contains(floor)) {
                downHeap.offer(floor);
            }
        }

        // If idle, start moving
        if (state == ElevatorState.IDLE) {
            if (floor > currentFloor) {
                direction = Direction.UP;
            } else {
                direction = Direction.DOWN;
            }
            state = ElevatorState.MOVING;
        }

        System.out.println("  Elevator " + name + ": Added stop at floor " + floor +
                          " (upHeap=" + upHeap + ", downHeap=" + downHeap + ")");
    }

    /**
     * Move elevator one floor using SCAN algorithm.
     */
    public void move() {
        if (door.isOpen()) {
            door.close();
        }

        if (direction == Direction.UP) {
            moveUp();
        } else if (direction == Direction.DOWN) {
            moveDown();
        } else {
            decideNextDirection();
        }

        display.update(currentFloor, direction);
    }

    private void moveUp() {
        if (upHeap.isEmpty()) {
            // No more stops upward - REVERSE (SCAN behavior)
            reverseDirection();
            return;
        }

        // Peek next stop (don't remove yet)
        int nextStop = upHeap.peek();

        if (currentFloor < nextStop) {
            currentFloor++;
            state = ElevatorState.MOVING;
            System.out.println("  Elevator " + name + ": Moving UP to floor " + currentFloor);
        }

        // Check if we've reached the next stop
        if (currentFloor == upHeap.peek()) {
            upHeap.poll(); // Remove from heap
            arriveAtFloor();
        }
    }

    private void moveDown() {
        if (downHeap.isEmpty()) {
            // No more stops downward - REVERSE (SCAN behavior)
            reverseDirection();
            return;
        }

        // Peek next stop (don't remove yet)
        int nextStop = downHeap.peek();

        if (currentFloor > nextStop) {
            currentFloor--;
            state = ElevatorState.MOVING;
            System.out.println("  Elevator " + name + ": Moving DOWN to floor " + currentFloor);
        }

        // Check if we've reached the next stop
        if (currentFloor == downHeap.peek()) {
            downHeap.poll(); // Remove from heap
            arriveAtFloor();
        }
    }

    /**
     * Reverse direction - core of SCAN algorithm.
     * Transfer remaining stops if needed.
     */
    private void reverseDirection() {
        if (direction == Direction.UP) {
            if (!downHeap.isEmpty()) {
                direction = Direction.DOWN;
                state = ElevatorState.MOVING;
                System.out.println("  Elevator " + name + ": Reversing to DOWN");
            } else {
                goIdle();
            }
        } else if (direction == Direction.DOWN) {
            if (!upHeap.isEmpty()) {
                direction = Direction.UP;
                state = ElevatorState.MOVING;
                System.out.println("  Elevator " + name + ": Reversing to UP");
            } else {
                goIdle();
            }
        }
    }

    private void decideNextDirection() {
        if (!upHeap.isEmpty()) {
            direction = Direction.UP;
            state = ElevatorState.MOVING;
        } else if (!downHeap.isEmpty()) {
            direction = Direction.DOWN;
            state = ElevatorState.MOVING;
        } else {
            goIdle();
        }
    }

    private void goIdle() {
        direction = Direction.IDLE;
        state = ElevatorState.IDLE;
        System.out.println("  Elevator " + name + ": Now IDLE");
    }

    private void arriveAtFloor() {
        state = ElevatorState.DOOR_OPEN;
        System.out.println("  Elevator " + name + ": *** ARRIVED at floor " + currentFloor + " ***");
        door.open();
        door.close();
        state = ElevatorState.MOVING;
    }

    public boolean hasStops() {
        return !upHeap.isEmpty() || !downHeap.isEmpty();
    }

    // Getters
    public int getId() { return id; }
    public String getName() { return name; }
    public int getCurrentFloor() { return currentFloor; }
    public Direction getDirection() { return direction; }
    public ElevatorState getState() { return state; }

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
               ", Dir=" + direction +
               ", upHeap=" + upHeap +
               ", downHeap=" + downHeap + "]";
    }
}
