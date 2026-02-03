import java.util.List;

/**
 * SCAN Algorithm (Elevator Algorithm / Look Algorithm)
 *
 * How it works:
 * - Elevator moves in one direction, serving ALL requests in that direction
 * - When no more requests in current direction, it REVERSES
 * - Like a disk arm: sweeps up, then sweeps down
 *
 * Selection criteria for incoming request:
 * 1. BEST: Elevator moving TOWARDS request in SAME direction (can pick up on the way)
 * 2. GOOD: Idle elevator (will start moving towards request)
 * 3. OK: Elevator moving AWAY but will eventually reverse (has to complete current sweep)
 *
 * Cost calculation:
 * - Same direction, ahead: direct distance
 * - Same direction, behind: must complete sweep + return (2 * remaining + distance)
 * - Opposite direction: must reverse first
 * - Idle: direct distance
 */
public class ScanElevatorStrategy implements ElevatorSelectionStrategy {

    private final int maxFloor;
    private final int minFloor;

    public ScanElevatorStrategy(int minFloor, int maxFloor) {
        this.minFloor = minFloor;
        this.maxFloor = maxFloor;
    }

    @Override
    public ElevatorCar selectElevator(Request request, List<ElevatorCar> elevators) {
        if (elevators == null || elevators.isEmpty()) {
            return null;
        }

        int requestFloor = request.getSourceFloor();
        Direction requestDirection = request.getDirection();

        ElevatorCar bestElevator = null;
        int minCost = Integer.MAX_VALUE;

        for (ElevatorCar elevator : elevators) {
            int cost = calculateScanCost(elevator, requestFloor, requestDirection);

            if (cost < minCost) {
                minCost = cost;
                bestElevator = elevator;
            }
        }

        if (bestElevator != null) {
            System.out.println("  [SCAN] Selected Elevator " + bestElevator.getName() +
                             " with cost " + minCost);
        }

        return bestElevator;
    }

    private int calculateScanCost(ElevatorCar elevator, int requestFloor, Direction requestDirection) {
        int currentFloor = elevator.getCurrentFloor();
        Direction elevatorDirection = elevator.getDirection();
        ElevatorState state = elevator.getState();

        // Case 1: Elevator is IDLE - direct distance
        if (state == ElevatorState.IDLE || elevatorDirection == Direction.IDLE) {
            return Math.abs(currentFloor - requestFloor);
        }

        int distance = Math.abs(currentFloor - requestFloor);

        // Case 2: Elevator moving UP
        if (elevatorDirection == Direction.UP) {
            if (requestDirection == Direction.UP && requestFloor >= currentFloor) {
                // Request is ahead in same direction - BEST case
                return distance;
            } else if (requestDirection == Direction.DOWN && requestFloor > currentFloor) {
                // Request is above but wants to go down - serve on the way up
                return distance;
            } else {
                // Request is behind or opposite direction
                // Cost = go to max floor + come back to request floor
                int toTop = maxFloor - currentFloor;
                int fromTopToRequest = maxFloor - requestFloor;
                return toTop + fromTopToRequest;
            }
        }

        // Case 3: Elevator moving DOWN
        if (elevatorDirection == Direction.DOWN) {
            if (requestDirection == Direction.DOWN && requestFloor <= currentFloor) {
                // Request is ahead (below) in same direction - BEST case
                return distance;
            } else if (requestDirection == Direction.UP && requestFloor < currentFloor) {
                // Request is below but wants to go up - serve on the way down
                return distance;
            } else {
                // Request is behind (above) or opposite direction
                // Cost = go to min floor + come back up to request floor
                int toBottom = currentFloor - minFloor;
                int fromBottomToRequest = requestFloor - minFloor;
                return toBottom + fromBottomToRequest;
            }
        }

        return distance;
    }
}
