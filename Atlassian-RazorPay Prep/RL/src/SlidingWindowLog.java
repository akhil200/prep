import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class SlidingWindowLog implements RateLimiter{
    Map<Integer,SlidingWindow> customerMap;
    int windowLength;
    int maxRequests;

    public SlidingWindowLog(int x,int y){
        this.maxRequests=x;
        this.windowLength=y*1000;
        customerMap=new ConcurrentHashMap<>();
    }

    public boolean rateLimit(int customerId){
        if(!customerMap.containsKey(customerId)){
            SlidingWindow slidingWindow=new SlidingWindow(windowLength);
            customerMap.put(customerId,slidingWindow);
        }
        SlidingWindow window=customerMap.get(customerId);
        Queue<Long> requests=window.requests;
        long currentTime=System.currentTimeMillis();
        while(!requests.isEmpty() && requests.peek()+windowLength<currentTime){
            requests.remove();
        }
        if(requests.size()<maxRequests){
            requests.add(currentTime);
            System.out.println("Request for customer id:" + customerId + "allowed.");
            return true;
        }
        System.out.println("Request for customer id:"+ customerId + "denied.");
        return false;
    }
}

class SlidingWindow{
    Queue<Long> requests;
    int length;
    public SlidingWindow(int length){
        requests=new LinkedList<>();
        this.length=length;
    }
}
