import java.util.*;

/**
 * Binary Search based elevator selection strategy.
 *
 * Maintains sorted lists of elevators by floor:
 * - upgoing: elevators moving UP, sorted by floor ascending
 * - downgoing: elevators moving DOWN, sorted by floor descending
 * - idle: idle elevators, sorted by floor ascending
 *
 * Uses binary search to find optimal elevator in O(log n) instead of O(n).
 */
public class BinarySearchElevatorStrategy implements ElevatorSelectionStrategy {

    @Override
    public ElevatorCar selectElevator(Request request, List<ElevatorCar> elevators) {
        if (elevators == null || elevators.isEmpty()) {
            return null;
        }

        int requestFloor = request.getSourceFloor();
        Direction requestDirection = request.getDirection();

        // Partition elevators into three sorted lists
        List<ElevatorCar> upgoing = new ArrayList<>();
        List<ElevatorCar> downgoing = new ArrayList<>();
        List<ElevatorCar> idle = new ArrayList<>();

        for (ElevatorCar e : elevators) {
            if (e.getDirection() == Direction.UP) {
                upgoing.add(e);
            } else if (e.getDirection() == Direction.DOWN) {
                downgoing.add(e);
            } else {
                idle.add(e);
            }
        }

        // Sort by current floor
        upgoing.sort(Comparator.comparingInt(ElevatorCar::getCurrentFloor));
        downgoing.sort(Comparator.comparingInt(ElevatorCar::getCurrentFloor).reversed());
        idle.sort(Comparator.comparingInt(ElevatorCar::getCurrentFloor));

        ElevatorCar best = null;
        int minCost = Integer.MAX_VALUE;

        // Case 1: Request wants to go UP
        if (requestDirection == Direction.UP) {
            // Find upgoing elevator below or at request floor (can pick up on the way)
            ElevatorCar candidate = findFloorOrLower(upgoing, requestFloor);
            if (candidate != null) {
                int cost = requestFloor - candidate.getCurrentFloor();
                if (cost < minCost) {
                    minCost = cost;
                    best = candidate;
                }
            }
        }

        // Case 2: Request wants to go DOWN
        if (requestDirection == Direction.DOWN) {
            // Find downgoing elevator above or at request floor
            ElevatorCar candidate = findFloorOrHigher(downgoing, requestFloor);
            if (candidate != null) {
                int cost = candidate.getCurrentFloor() - requestFloor;
                if (cost < minCost) {
                    minCost = cost;
                    best = candidate;
                }
            }
        }

        // Case 3: Check idle elevators (closest one)
        ElevatorCar closestIdle = findClosest(idle, requestFloor);
        if (closestIdle != null) {
            int cost = Math.abs(closestIdle.getCurrentFloor() - requestFloor);
            if (cost < minCost) {
                minCost = cost;
                best = closestIdle;
            }
        }

        if (best != null) {
            System.out.println("  [BinarySearch] Selected Elevator " + best.getName() +
                             " at floor " + best.getCurrentFloor() + " (cost=" + minCost + ")");
        }

        return best;
    }

    /**
     * Binary search: Find elevator at or below target floor.
     * For upgoing elevators - they can pick up requests above them.
     */
    private ElevatorCar findFloorOrLower(List<ElevatorCar> sortedAsc, int targetFloor) {
        if (sortedAsc.isEmpty()) return null;

        int left = 0, right = sortedAsc.size() - 1;
        ElevatorCar result = null;

        while (left <= right) {
            int mid = left + (right - left) / 2;
            int midFloor = sortedAsc.get(mid).getCurrentFloor();

            if (midFloor <= targetFloor) {
                result = sortedAsc.get(mid);  // Candidate found
                left = mid + 1;  // Look for closer (higher floor but still ≤ target)
            } else {
                right = mid - 1;
            }
        }

        return result;
    }

    /**
     * Binary search: Find elevator at or above target floor.
     * For downgoing elevators - they can pick up requests below them.
     * Note: List is sorted descending by floor.
     */
    private ElevatorCar findFloorOrHigher(List<ElevatorCar> sortedDesc, int targetFloor) {
        if (sortedDesc.isEmpty()) return null;

        int left = 0, right = sortedDesc.size() - 1;
        ElevatorCar result = null;

        while (left <= right) {
            int mid = left + (right - left) / 2;
            int midFloor = sortedDesc.get(mid).getCurrentFloor();

            if (midFloor >= targetFloor) {
                result = sortedDesc.get(mid);  // Candidate found
                left = mid + 1;  // Look for closer (lower floor but still ≥ target)
            } else {
                right = mid - 1;
            }
        }

        return result;
    }

    /**
     * Binary search: Find closest idle elevator to target floor.
     */
    private ElevatorCar findClosest(List<ElevatorCar> sortedAsc, int targetFloor) {
        if (sortedAsc.isEmpty()) return null;

        int left = 0, right = sortedAsc.size() - 1;

        // Binary search for insertion point
        while (left < right) {
            int mid = left + (right - left) / 2;
            if (sortedAsc.get(mid).getCurrentFloor() < targetFloor) {
                left = mid + 1;
            } else {
                right = mid;
            }
        }

        // Check neighbors for closest
        ElevatorCar closest = sortedAsc.get(left);
        int minDist = Math.abs(closest.getCurrentFloor() - targetFloor);

        // Check left neighbor
        if (left > 0) {
            ElevatorCar leftNeighbor = sortedAsc.get(left - 1);
            int leftDist = Math.abs(leftNeighbor.getCurrentFloor() - targetFloor);
            if (leftDist < minDist) {
                closest = leftNeighbor;
                minDist = leftDist;
            }
        }

        // Check right neighbor
        if (left < sortedAsc.size() - 1) {
            ElevatorCar rightNeighbor = sortedAsc.get(left + 1);
            int rightDist = Math.abs(rightNeighbor.getCurrentFloor() - targetFloor);
            if (rightDist < minDist) {
                closest = rightNeighbor;
            }
        }

        return closest;
    }
}
