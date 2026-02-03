import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class FixedWindowCounter implements RateLimiter{
    private final Map<Integer,Window> customerMap;
    private int limit;
    private int length;
    public FixedWindowCounter(int x,int y){
        limit=x;
        length=y;
        customerMap=new ConcurrentHashMap<>();
    }

    public boolean rateLimit(int customerId){
        if(!customerMap.containsKey(customerId)){
            customerMap.put(customerId,new Window(this.length,this.limit,System.currentTimeMillis()));
        }
        Window window= customerMap.get(customerId);
        long currentTime = System.currentTimeMillis()/1000;
        if(currentTime<window.start+window.length){
            if(window.requests<=window.limit){
                window.requests++;
                System.out.println("Request for customerid:"+ customerId + " allowed.");
                return true;
            }
            System.out.println("Request for customerid:"+ customerId + " denied.");
            return false;
        }
        else{
            Window newWindow = new Window(this.length,this.limit,System.currentTimeMillis());
            newWindow.requests=1;
            customerMap.put(customerId,newWindow);
            System.out.println("Request for customerid:"+ customerId + " allowed.");
            return true;
        }
    }
}

class Window{
    int length;
    int limit;
    long start;
    int requests;
    public Window(int length,int limit,long time){
        this.length=length;
        this.limit=limit;
        this.start=time/1000;
        requests=0;
    }
}