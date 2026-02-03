class CreditBasedRateLimiter {
    private final int limitPerWindow;
    private final int windowSizeMillis;
    private final int maxCredits;

    private int currentUsage = 0;
    private int credits = 0;
    private long windowStart;

    public CreditBasedRateLimiter(int limit, int windowSizeMillis, int maxCredits) {
        this.limitPerWindow = limit;
        this.windowSizeMillis = windowSizeMillis;
        this.maxCredits = maxCredits;
        this.windowStart = System.currentTimeMillis();
    }

    public synchronized boolean allowRequest() {
        long now = System.currentTimeMillis();

        if (now - windowStart >= windowSizeMillis) {
            int unused = Math.max(0, limitPerWindow - currentUsage);
            credits = Math.min(maxCredits, credits + unused);
            currentUsage = 0;
            windowStart = now;
        }

        if (currentUsage < limitPerWindow) {
            currentUsage++;
            return true;
        } else if (credits > 0) {
            credits--;
            return true;
        } else {
            return false; // rate limit
        }
    }

    public int getCredits() {
        return credits;
    }
}
