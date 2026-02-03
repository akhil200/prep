import java.util.ArrayList;
import java.util.List;

/**
 * Central dispatcher that manages all elevators.
 * Receives requests and delegates to the selection strategy.
 * Coordinates elevator movements.
 */
public class ElevatorController {
    private final List<ElevatorCar> elevators;
    private ElevatorSelectionStrategy strategy;

    public ElevatorController() {
        this.elevators = new ArrayList<>();
        this.strategy = new NearestElevatorStrategy(); // Default strategy
    }

    public void setStrategy(ElevatorSelectionStrategy strategy) {
        this.strategy = strategy;
    }

    public void addElevator(ElevatorCar elevator) {
        elevators.add(elevator);
        System.out.println("Added " + elevator.getName() + " to the system");
    }

    /**
     * Handle external request (hallway button press)
     */
    public void addExternalRequest(int floor, Direction direction) {
        System.out.println("\n>> External Request: Floor " + floor + ", Direction " + direction);

        Request request = new Request(floor, direction);
        ElevatorCar selectedElevator = strategy.selectElevator(request, elevators);

        if (selectedElevator != null) {
            System.out.println("  Selected: Elevator " + selectedElevator.getName());
            selectedElevator.addStop(floor, direction);
        } else {
            System.out.println("  No elevator available!");
        }
    }

    /**
     * Handle internal request (button press inside elevator)
     */
    public void addInternalRequest(int elevatorId, int destinationFloor) {
        System.out.println("\n>> Internal Request: Elevator ID " + elevatorId +
                          " -> Floor " + destinationFloor);

        ElevatorCar elevator = findElevatorById(elevatorId);
        if (elevator != null) {
            elevator.addDestination(destinationFloor);
        } else {
            System.out.println("  Elevator not found!");
        }
    }

    /**
     * Move all elevators one step (simulation tick)
     */
    public void step() {
        for (ElevatorCar elevator : elevators) {
            if (elevator.hasStops()) {
                elevator.move();
            }
        }
    }

    /**
     * Run simulation until all elevators are idle
     */
    public void runUntilIdle() {
        System.out.println("\n--- Running Simulation ---");
        int maxSteps = 100; // Safety limit
        int steps = 0;

        while (hasActiveElevators() && steps < maxSteps) {
            step();
            steps++;
        }

        System.out.println("--- Simulation Complete (Steps: " + steps + ") ---\n");
    }

    private boolean hasActiveElevators() {
        for (ElevatorCar elevator : elevators) {
            if (elevator.hasStops()) {
                return true;
            }
        }
        return false;
    }

    private ElevatorCar findElevatorById(int id) {
        for (ElevatorCar elevator : elevators) {
            if (elevator.getId() == id) {
                return elevator;
            }
        }
        return null;
    }

    public ElevatorCar findElevatorByName(String name) {
        for (ElevatorCar elevator : elevators) {
            if (elevator.getName().equals(name)) {
                return elevator;
            }
        }
        return null;
    }

    public void printStatus() {
        System.out.println("\n=== Elevator Status ===");
        for (ElevatorCar elevator : elevators) {
            System.out.println(elevator);
        }
        System.out.println("=======================\n");
    }

    public List<ElevatorCar> getElevators() {
        return new ArrayList<>(elevators);
    }
}
