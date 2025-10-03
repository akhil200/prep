//Imagine we are building an application that is used by many different customers. We want to avoid one customer being able to overload the system by sending too many requests, so we enforce a per-customer rate limit. The rate limit is defined as: “Each customer can make X requests per Y seconds” Assuming that customer ID is extracted somehow from the request, implement the following function. // Perform rate limiting logic for provided customer ID. Return true if the // request is allowed, and false if it is not. boolean rateLimit(int customerId)
import java.util.*;

public class TokenBucketRateLimiter implements RateLimiter {
    private int maxRequests;
    private int intervalSeconds;
    private int capacity;
    private long systemStartTime;
    private Map<Integer,TokenBucket> customerMap;

    public TokenBucketRateLimiter(int x,int y){
        this.maxRequests=x;
        this.intervalSeconds=y;
        this.capacity=maxRequests*2;
        systemStartTime=System.currentTimeMillis();
        customerMap=new HashMap<>();
    }

    public boolean rateLimit(int customerId) {
        if (!customerMap.containsKey(customerId)) {
            double tokensToAdd = (double) ((System.currentTimeMillis() - systemStartTime) * (maxRequests)) /(double) (intervalSeconds * 1000);
            double tokens = Math.min(capacity,tokensToAdd);
            // ensure enough tokens in starting.
            if(tokens<1)
                tokens=maxRequests;
            customerMap.put(customerId, new TokenBucket(System.currentTimeMillis(), tokens));
            if (tokens >= 1) {
                tokens -= 1;
                customerMap.put(customerId, new TokenBucket(System.currentTimeMillis(), tokens));
                System.out.println("Request for customerID:" + customerId + " " + "allowed." + "New Customer" + " tokens remaining:" + tokens);
                return true;
            }
            System.out.println("Request for customerID:" + customerId + " " + "denied." + "New Customer" + " tokens:" + tokens);
            return false;
        } else {
            TokenBucket tokenBucket= customerMap.get(customerId);
            long lastFilledTime = tokenBucket.lastFilledTime;
            double tokens = tokenBucket.tokens;
            System.out.println("got tokens:"+tokens);
            long currentTime = System.currentTimeMillis();
            double tokensToAdd = (double) ((currentTime - lastFilledTime) * (maxRequests)) /(double) (intervalSeconds * 1000);
            tokens=Math.min(capacity,tokens+tokensToAdd);
            // System.out.println("current time:"+ currentTime+ "lastFilledTime:"+lastFilledTime+"tokens"+tokens);
            if (tokens >= 1) {
                tokens -= 1;
                customerMap.put(customerId, new TokenBucket(currentTime, tokens));
                System.out.println("Request for customerID:" + customerId + " " + "allowed" + "Time Diff: " + (currentTime - lastFilledTime) + "tokens remaining:" + tokens);
                return true;
            }
            System.out.println("Request for customerID:" + customerId + " " + "denied" + "Time Diff: " + (currentTime - lastFilledTime) + "tokens:" + tokens);
            return false;
        }
    }
}

class TokenBucket{
    double tokens;
    long lastFilledTime;

    public TokenBucket(long currentTime, double tokens) {
        this.lastFilledTime=currentTime;
        this.tokens=tokens;
    }
}
