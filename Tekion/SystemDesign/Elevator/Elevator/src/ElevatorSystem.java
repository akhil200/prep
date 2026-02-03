import java.util.ArrayList;
import java.util.List;

public class ElevatorSystem {
    int numFloors;
    List<Elevator> elevatorList;

    public ElevatorSystem(int floors){
        this.numFloors=floors;
        this.elevatorList=new ArrayList<>();
    }

    public void addElevator(Elevator elevator){
        this.elevatorList.add(elevator);
    }

    public Elevator requestElevator(int floor){
        Elevator elevator=null;
        boolean condition=true;
        // closest elevator moving towards floor.
        for(Elevator item:elevatorList){
            if(condition) {
                elevator = item;
            }
        }
        return elevator;
    }
}
