public class Display {
    private int currentFloor;
    private Direction direction;

    public Display() {
        this.currentFloor = 0;
        this.direction = Direction.IDLE;
    }

    public void update(int floor, Direction direction) {
        this.currentFloor = floor;
        this.direction = direction;
    }

    public int getCurrentFloor() {
        return currentFloor;
    }

    public Direction getDirection() {
        return direction;
    }

    public String getDisplayText() {
        String dirSymbol = switch (direction) {
            case UP -> "^";
            case DOWN -> "v";
            case IDLE -> "-";
        };
        return "Floor: " + currentFloor + " " + dirSymbol;
    }
}
