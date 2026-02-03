package com.conceptandcoding.LowLevelDesign.LLDElevatorDesign;

import java.util.PriorityQueue;

public class ElevatorController {

    PriorityQueue<Integer> upMinPQ;
    PriorityQueue<Integer> downMaxPQ;
    ElevatorCar elevatorCar;

    ElevatorController(ElevatorCar elevatorCar) {
        this.elevatorCar = elevatorCar;
        upMinPQ = new PriorityQueue<>();
        downMaxPQ = new PriorityQueue<>((a, b) -> b - a);
    }

    public void submitExternalRequest(int floor, Direction direction) {
        if (direction == Direction.DOWN) {
            downMaxPQ.offer(floor);
        } else {
            upMinPQ.offer(floor);
        }
    }

    public void submitInternalRequest(int floor) {
        if (floor > elevatorCar.currentFloor) {
            upMinPQ.offer(floor);
        } else if (floor < elevatorCar.currentFloor) {
            downMaxPQ.offer(floor);
        }
    }

    // Single method to process one request - follows KISS
    public void processNextRequest() {
        if (hasNoRequests()) {
            elevatorCar.elevatorState = ElevatorState.IDLE;
            return;
        }

        pickDirectionIfIdle();

        if (elevatorCar.elevatorDirection == Direction.UP) {
            processUpRequest();
        } else {
            processDownRequest();
        }
    }

    private boolean hasNoRequests() {
        return upMinPQ.isEmpty() && downMaxPQ.isEmpty();
    }

    private void pickDirectionIfIdle() {
        if (elevatorCar.elevatorState == ElevatorState.IDLE) {
            if (!upMinPQ.isEmpty()) {
                elevatorCar.elevatorDirection = Direction.UP;
            } else if (!downMaxPQ.isEmpty()) {
                elevatorCar.elevatorDirection = Direction.DOWN;
            }
        }
    }

    private void processUpRequest() {
        if (!upMinPQ.isEmpty()) {
            moveToFloor(upMinPQ.poll(), Direction.UP);
        } else {
            switchDirectionOrIdle(Direction.DOWN, downMaxPQ);
        }
    }

    private void processDownRequest() {
        if (!downMaxPQ.isEmpty()) {
            moveToFloor(downMaxPQ.poll(), Direction.DOWN);
        } else {
            switchDirectionOrIdle(Direction.UP, upMinPQ);
        }
    }

    private void moveToFloor(int destinationFloor, Direction direction) {
        elevatorCar.elevatorState = ElevatorState.MOVING;
        elevatorCar.elevatorDirection = direction;
        elevatorCar.moveElevator(direction, destinationFloor);
        elevatorCar.elevatorDoor.openDoor();
        elevatorCar.elevatorDoor.closeDoor();
    }

    private void switchDirectionOrIdle(Direction newDirection, PriorityQueue<Integer> queue) {
        if (!queue.isEmpty()) {
            elevatorCar.elevatorDirection = newDirection;
        } else {
            elevatorCar.elevatorState = ElevatorState.IDLE;
        }
    }

    // Runs in a loop - call this to start elevator control thread
    public void controlElevator() {
        while (true) {
            processNextRequest();
            if (hasNoRequests()) {
                break; // Exit when no more requests (for demo purposes)
            }
        }
    }
}
