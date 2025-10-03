import javax.swing.plaf.IconUIResource;

public class Ticket {
    Spot spot;
    int fees;
    long bookingTime;
    String customerName;
    int duration;

    public Ticket(Spot spot,String customerName){
        this.spot=spot;
        this.customerName= customerName;
        this.fees=80;
        this.bookingTime = System.currentTimeMillis();
    }
}
