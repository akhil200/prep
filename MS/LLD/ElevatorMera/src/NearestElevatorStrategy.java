import java.util.List;

/**
 * Selects the nearest elevator that can efficiently serve the request.
 * Implements SSTF (Shortest Seek Time First) approach.
 *
 * Priority:
 * 1. Elevator moving towards request floor in same direction
 * 2. Idle elevator closest to request floor
 * 3. Any elevator with lowest cost
 */
public class NearestElevatorStrategy implements ElevatorSelectionStrategy {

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
            int cost = elevator.calculateCost(requestFloor, requestDirection);

            // Prefer elevators that can serve efficiently
            if (elevator.canServeEfficiently(requestFloor, requestDirection)) {
                cost -= 1; // Small bonus for efficient service
            }

            // Prefer idle elevators when distance is same
            if (elevator.getState() == ElevatorState.IDLE) {
                cost -= 1;
            }

            if (cost < minCost) {
                minCost = cost;
                bestElevator = elevator;
            }
        }

        return bestElevator;
    }
}
