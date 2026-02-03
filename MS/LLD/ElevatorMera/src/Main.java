/**
 * Demo class for Elevator System LLD
 *
 * Scenario from requirements:
 * - Building has 3 elevators (A, B, C)
 * - Elevator A: at 2nd floor, moving up
 * - Elevator B: at 5th floor, idle
 * - Elevator C: at 8th floor, moving down
 * - Request comes from 4th floor (up)
 * - System should allocate Elevator B (idle and closest)
 */
public class Main {
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("     ELEVATOR SYSTEM LLD DEMO");
        System.out.println("========================================\n");

        // Create elevator system: floors 0-10, 3 elevators
        ElevatorSystem system = new ElevatorSystem(0, 10, 3);

        // Setup initial state as per requirements
        System.out.println("\n--- Setting up initial state ---");
        system.setElevatorPosition("A", 2, Direction.UP);
        system.setElevatorPosition("B", 5, Direction.IDLE);
        system.setElevatorPosition("C", 8, Direction.DOWN);

        // Print initial status
        system.printStatus();

        // ============ Scenario 1: From Requirements ============
        System.out.println("========================================");
        System.out.println("SCENARIO 1: Request from floor 4 (UP)");
        System.out.println("Expected: Elevator B (idle, closest)");
        System.out.println("========================================");

        system.requestElevator(4, Direction.UP);
        system.run();
        system.printStatus();

        // ============ Scenario 2: Multiple Requests ============
        System.out.println("========================================");
        System.out.println("SCENARIO 2: Multiple concurrent requests");
        System.out.println("========================================");

        // Reset positions
        system.setElevatorPosition("A", 0, Direction.IDLE);
        system.setElevatorPosition("B", 5, Direction.IDLE);
        system.setElevatorPosition("C", 10, Direction.IDLE);
        system.printStatus();

        // Multiple requests
        system.requestElevator(3, Direction.UP);   // Should go to A (closest to 3)
        system.requestElevator(7, Direction.DOWN); // Should go to B (at 5, can go up to 7)
        system.requestElevator(9, Direction.DOWN); // Should go to C (at 10, closest)

        system.run();
        system.printStatus();

        // ============ Scenario 3: Internal + External Requests ============
        System.out.println("========================================");
        System.out.println("SCENARIO 3: Passenger journey");
        System.out.println("User at floor 2 wants to go to floor 8");
        System.out.println("========================================");

        // Reset
        system.setElevatorPosition("A", 0, Direction.IDLE);
        system.setElevatorPosition("B", 5, Direction.IDLE);
        system.setElevatorPosition("C", 10, Direction.IDLE);

        // User presses UP at floor 2
        system.requestElevator(2, Direction.UP);
        system.run();

        // User enters elevator and presses floor 8
        // Elevator A should be at floor 2 now
        system.selectFloor("A", 8);
        system.run();

        system.printStatus();

        // ============ Scenario 4: Elevator serving multiple stops ============
        System.out.println("========================================");
        System.out.println("SCENARIO 4: Elevator with multiple stops");
        System.out.println("========================================");

        system.setElevatorPosition("A", 0, Direction.IDLE);

        // Add multiple destinations
        system.selectFloor("A", 3);
        system.selectFloor("A", 7);
        system.selectFloor("A", 5);
        system.selectFloor("A", 2);

        System.out.println("\nElevator A should stop at: 2, 3, 5, 7 (in order)");
        system.run();
        system.printStatus();

        // ============ Scenario 5: SCAN Algorithm Demo ============
        System.out.println("========================================");
        System.out.println("SCENARIO 5: SCAN Algorithm");
        System.out.println("========================================");

        // Create new system with SCAN strategy
        ElevatorSystem scanSystem = new ElevatorSystem(0, 10, 1);
        scanSystem.setSelectionStrategy(new ScanElevatorStrategy(0, 10));

        // Set elevator at floor 5, moving UP
        scanSystem.setElevatorPosition("A", 5, Direction.UP);

        // Add multiple requests - SCAN should optimize the sweep
        System.out.println("\nRequests: Floor 8(UP), Floor 2(DOWN), Floor 7(UP), Floor 3(DOWN)");
        System.out.println("Elevator at floor 5, moving UP");
        System.out.println("Expected order: 7 -> 8 -> (reverse) -> 3 -> 2\n");

        scanSystem.requestElevator(8, Direction.UP);
        scanSystem.requestElevator(2, Direction.DOWN);
        scanSystem.requestElevator(7, Direction.UP);
        scanSystem.requestElevator(3, Direction.DOWN);

        scanSystem.run();
        scanSystem.printStatus();

        System.out.println("========================================");
        System.out.println("     DEMO COMPLETE");
        System.out.println("========================================");
    }
}
