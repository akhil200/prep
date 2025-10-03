public class ReservationService{
    Receipt receipt;
    public Receipt createReservation(Spot spot,User user){
        synchronized{
            if(spot.isAvailable()){
                spot.assignVehichle(vehichle);
            }
            receipt=new Receipt(spot,user);
            return receipt;
        }
        sop("Reserved by another user,Please retry");
        return null;   
    }
}