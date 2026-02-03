
public class Main {
    public static void main(String[] args) throws InterruptedException {
        System.out.println("Hello, World!");
        //RateLimiter rateLimitSystem = new TokenBucketRateLimiter(5,1);
        //RateLimiter rateLimitSystem = new LeakyBucketRateLimiter(5,1);
        //RateLimiter rateLimitSystem = new FixedWindowCounter(5,1);
        RateLimiter rateLimitSystem = new SlidingWindowLog(5,1);
        for(int i=0;i<6;i++) {
            System.out.println("Request no:"+i);
            System.out.println(rateLimitSystem.rateLimit(1));
        }
        for(int i=0;i<6;i++) {
            System.out.println("Request no:"+i);
            System.out.println(rateLimitSystem.rateLimit(2));
        }
        Thread.sleep(2000);
        System.out.println("Sleep for 2 second");
        for(int i=0;i<8;i++) {
            System.out.println(i);
            System.out.println(rateLimitSystem.rateLimit(1));
        }
        for(int i=0;i<8;i++) {
            System.out.println(i);
            System.out.println(rateLimitSystem.rateLimit(2));
        }
        //System.out.println("Token bucket allows short bursts");
    }
}