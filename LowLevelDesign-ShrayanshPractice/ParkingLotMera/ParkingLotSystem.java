public class ParkingLotSystem{
    ReservationService reservationService;
    PaymentService PaymentService;
    ParkingLot ParkingLot;
    FeeStrategy feestrategy;


    public ParkingLot synchronized createParkingLot(){
        if(parkingLot==null){
            parkingLot=new ParkingLot();
        }
        return parkingLot;
    }

    public Recipt createReservation(Location gate,Date time,Vehichle vehichle){
        validateVehichle(vehichle);
        // exception if not valid.
        Spot spot=getAvailablespot(gate);
        Reciept receipt=reservationService.createReservation(spot,time,vehichle);
        if(receipt==null){
            int retries=getNumEmptySpots();
            while(retries--){
                Spot newSpot=getAvailablespot(gate);
                recipt=reservationService.createReservation(newSpot,time,vehichle);
                if(receipt)
                    return receipt;
            }
        }
        return receipt;
    }

    public doPayment(Receipt receipt,PaymentMethod method){
        int fees = calculateFees(receipt);
        paymentService.completePayment(fees,method);
        receipt.getSpot().releaseSpot();
        return;
    }
    public Spot getAvailablespot(Location gate){
        //iterate each floor, and then each spot in numerical order-closest to gate - some logic, return first available spot.
        return new Spot();
    }


    public int calculateFees(Receipt receipt){
        return feeStrategy.calculateFees(receipt);
    }


}