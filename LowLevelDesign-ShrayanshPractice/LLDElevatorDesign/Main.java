package com.conceptandcoding.LowLevelDesign.LLDElevatorDesign;

import java.util.ArrayList;
import java.util.List;

import static com.conceptandcoding.LowLevelDesign.LLDElevatorDesign.Direction.DOWN;
import static com.conceptandcoding.LowLevelDesign.LLDElevatorDesign.Direction.UP;

public class Main {

    public static void main(String[] args) {
        // Setup building with floors
        List<Floor> floorList = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            floorList.add(new Floor(i));
        }
        Building building = new Building(floorList);

        // Get elevator controller (odd elevator handles odd floors)
        ElevatorController controller = ElevatorCreator.elevatorControllerList.get(0);

        System.out.println("=== Elevator System Demo ===\n");
        System.out.println("Elevator starts at floor 0, direction UP\n");

        // Simulate external requests from floors
        System.out.println("--- External Requests ---");
        System.out.println("Person at floor 5 wants to go UP");
        controller.submitExternalRequest(5, UP);

        System.out.println("Person at floor 3 wants to go UP");
        controller.submitExternalRequest(3, UP);

        System.out.println("Person at floor 7 wants to go DOWN");
        controller.submitExternalRequest(7, DOWN);

        System.out.println("\n--- Processing Requests ---\n");

        // Process all requests
        controller.controlElevator();

        System.out.println("\n=== All requests processed ===");
    }
}
