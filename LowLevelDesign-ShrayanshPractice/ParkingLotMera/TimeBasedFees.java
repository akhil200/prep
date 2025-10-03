public class TimeBasedFees implements FeeStrategy{
    public int calculateFees(receipt){
        return 2*(currentTime()-receipt.getTime());
    }
}