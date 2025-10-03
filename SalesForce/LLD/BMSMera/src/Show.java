import java.util.*;

public class Show {
    Seat[][] seats;
    int size=0;
    int id;

    public Show(int size,int id){
        seats = new Seat[size][size];
        this.size=size;
        this.id=id;
        
        for(int i=0;i<size;i++){
            for(int j=0;j<size;j++){
                seats[i][j] = new Seat();
                seats[i][j].row = i;
                seats[i][j].column = j;
                seats[i][j].status = "Available";
            }
        }
    }

    List<Seat> getAvailableSeats(){
        List<Seat> availableSeats=new ArrayList<>();
            for(int i=0;i<size;i++){
                for(int j=0;j<size;j++) {
                    if("Available".equals(seats[i][j].status)){
                        availableSeats.add(seats[i][j]);
                    }
                }
            }
            return availableSeats;
    }

    public int getID(){
        return id;
    }

}
