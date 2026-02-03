import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.lang.*;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import model.SC;

public class BookMyShow {
    Map<String,List<Show>> showMap;
    List<Show> showList;
    int counter;

    public BookMyShow(){
        this.showMap=new ConcurrentHashMap<>();
        this.showList=new ArrayList<>();
        counter=0;
    }

    public Ticket bookSeats(int showid, List<Seat> seats, String userID, String paymentMethod){
        SC sc=new SC();
       // check if seats are available then do payment and return ticket.
        // else = seats not available, please try again.
        seats.sort(Comparator.comparingInt(Seat::getId));
        for (Seat seat : seats) seat.lock();
        boolean success=true;
        try {
            // Check all seats
            for (Seat seat : seats)
                if(seat.status=="Booked") {
                    success=false;
                    System.out.println("Tickets booked by someone else,please try different seats");
                    break;
                }
            if(success){
                boolean paymentSuccess=true;
                // payment success - do payment;
                if(paymentSuccess){
                    for (Seat seat : seats) seat.status="Booked";
                }
                else{
                    success=false;
                }
            }
        } finally {
            for (Seat seat : seats) seat.unlock();
        }
        if(success){
            Ticket ticket = new Ticket(showid,userID,seats);
            System.out.println("Tickets booked successfully by: "+ userID);
            return ticket;
        }else{
            // set status of seats to available
        }
        // can throw exception.
        return null;
    }

    public void createShow(String city){
        Show show  = new Show(10,counter++);
        this.showList.add(show);
        if(this.showMap.containsKey(city)){
            this.showMap.get(city).add(show);
        }
        else{
            List<Show> sh=new ArrayList<>();
            sh.add(show);
            this.showMap.put(city,sh);
        }
        System.out.println("Created show");

    }

    List<Show> getShows(String city){
        return this.showMap.get(city);
    }

    public List<Seat> getSeats(int showid){
        for(Show show:showList){
            if(show.getID()==showid)
                return show.getAvailableSeats();
        }
        return new ArrayList<>();
    }
}
