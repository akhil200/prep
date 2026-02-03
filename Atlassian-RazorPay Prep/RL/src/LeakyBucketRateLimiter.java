import java.util.*;

public class LeakyBucketRateLimiter implements RateLimiter{
    Map<Integer,LeakyBucket> customerBucketMap;
    double processRate;
    int capacity;
    long systemStartTime;

    public LeakyBucketRateLimiter(int x,int y){
        processRate=(double)x/(double)y;
        capacity=x;
        systemStartTime=System.currentTimeMillis();
        customerBucketMap=new HashMap<>();
    }

    public boolean rateLimit(int customerId) {
        if(!customerBucketMap.containsKey(customerId)){
            customerBucketMap.put(customerId,new LeakyBucket(systemStartTime));
        }
        LeakyBucket bucket=customerBucketMap.get(customerId);
        leak(bucket);
        if(bucket.bucket.size()<capacity){
            bucket.bucket.add(System.currentTimeMillis());
            customerBucketMap.put(customerId,bucket);
            System.out.println("Request for customer id: "+ customerId+ "accepted");
            return true;
        }
        System.out.println("Request for customer id: "+ customerId+ "denied");
        return false;
    }

    private void leak(LeakyBucket bucket){
        int numLeaks = (int) ((int)(System.currentTimeMillis()-bucket.lastLeakTime)*(processRate*1000));
        while(numLeaks>0 && !bucket.bucket.isEmpty()){
            bucket.bucket.remove();
            numLeaks--;
        }
        bucket.lastLeakTime=System.currentTimeMillis();
    }
}

class LeakyBucket{
    Queue<Long> bucket;
    long lastLeakTime;
    public LeakyBucket(long time){
        this.lastLeakTime=time;
        bucket = new LinkedList<>();
    }
}