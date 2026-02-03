import java.util.List;
import model.SC;

public class Ticket {
    int showID;
    String userID;
    List<Seat> seats;

    public Ticket(int showid, String userID, List<Seat> seats) {
        this.showID= showid;
        this.userID=userID;
        this.seats=seats;
    }
}
