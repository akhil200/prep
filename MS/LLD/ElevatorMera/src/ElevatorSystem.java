/**
 * Facade class providing a simplified interface for the elevator system.
 * Entry point for all elevator operations.
 */
public class ElevatorSystem {
    private final ElevatorController controller;
    private final int totalFloors;
    private final int minFloor;

    public ElevatorSystem(int minFloor, int maxFloor, int numberOfElevators) {
        this.controller = new ElevatorController();
        this.totalFloors = maxFloor;
        this.minFloor = minFloor;

        // Initialize elevators with names A, B, C, ...
        for (int i = 0; i < numberOfElevators; i++) {
            String name = String.valueOf((char) ('A' + i));
            ElevatorCar elevator = new ElevatorCar(i, name, minFloor, maxFloor);
            controller.addElevator(elevator);
        }

        System.out.println("Elevator System initialized with " + numberOfElevators +
                          " elevators, Floors: " + minFloor + " to " + maxFloor);
    }

    /**
     * Request elevator from a floor (external hallway button)
     */
    public void requestElevator(int floor, Direction direction) {
        validateFloor(floor);
        controller.addExternalRequest(floor, direction);
    }

    /**
     * Select destination floor from inside an elevator
     */
    public void selectFloor(String elevatorName, int destinationFloor) {
        validateFloor(destinationFloor);
        ElevatorCar elevator = controller.findElevatorByName(elevatorName);
        if (elevator != null) {
            controller.addInternalRequest(elevator.getId(), destinationFloor);
        } else {
            System.out.println("Elevator " + elevatorName + " not found!");
        }
    }

    /**
     * Set initial position of an elevator (for testing/setup)
     */
    public void setElevatorPosition(String elevatorName, int floor, Direction direction) {
        ElevatorCar elevator = controller.findElevatorByName(elevatorName);
        if (elevator != null) {
            elevator.setCurrentFloor(floor);
            elevator.setDirection(direction);
            System.out.println("Set Elevator " + elevatorName + " at floor " + floor +
                             ", direction: " + direction);
        }
    }

    /**
     * Step the simulation (move all elevators one floor)
     */
    public void step() {
        controller.step();
    }

    /**
     * Run simulation until all elevators are idle
     */
    public void run() {
        controller.runUntilIdle();
    }

    /**
     * Print current status of all elevators
     */
    public void printStatus() {
        controller.printStatus();
    }

    /**
     * Set a custom elevator selection strategy
     */
    public void setSelectionStrategy(ElevatorSelectionStrategy strategy) {
        controller.setStrategy(strategy);
    }

    private void validateFloor(int floor) {
        if (floor < minFloor || floor > totalFloors) {
            throw new IllegalArgumentException(
                "Invalid floor: " + floor + ". Must be between " + minFloor + " and " + totalFloors);
        }
    }

    public ElevatorController getController() {
        return controller;
    }
}
