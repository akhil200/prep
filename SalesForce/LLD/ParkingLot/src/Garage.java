import java.util.ArrayList;
import java.util.List;

public class Garage {
    Spot spots[][];
    int size;

    public Garage(int size){
        this.size=size;
        spots=new Spot[size][size];
        for(int i=0;i<size;i++){
            for(int j=0;j<size;j++){
                spots[i][j]=new Spot(i,j);
            }
        }
    }

    List<Spot> getAvailableSpots(){
        List<Spot> spotList = new ArrayList<>();
        for(int i=0;i<size;i++){
            for(int j=0;j<size;j++){
                if(spots[i][j].status=="Available"){
                    spotList.add(spots[i][j]);
                }
            }
        }
        return spotList;
    }

    Ticket reserveSpot(Spot spot,String customerName,String paymentMethod){
        spot.lock();
        Ticket ticket;
        try{
            if(spot.status!="Available"){
                System.out.println("Try again, spot is booked");
                return null;
            }
            Payment payment = new Payment(paymentMethod);
            if(payment.pay())
                spot.setStatus("Booked");
            else{
                System.out.println("Payment failed");
                return null;
            }
            ticket = new Ticket(spot,customerName);
            System.out.println("Ticket created");
        }
        finally{
            spot.unlock();
        }
        return ticket;
    }

    public void releaseSpot(Spot spot){
        spot.setStatus("Available");
    }

}
