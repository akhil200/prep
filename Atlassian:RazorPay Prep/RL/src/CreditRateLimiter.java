class CreditRateLimiter {
    private final int windowLimit;
    private final int creditCap;
    private final long windowSizeMillis;

    private int currentWindowCount = 0;
    private int availableCredits = 0;
    private long windowStartTime = System.currentTimeMillis();

    CreditRateLimiter(int windowLimit, int creditCap, long windowSizeMillis) {
        this.windowLimit = windowLimit;
        this.creditCap = creditCap;
        this.windowSizeMillis = windowSizeMillis;
    }

    public synchronized boolean allowRequest() {
        long now = System.currentTimeMillis();

        // Check if current window expired
        if (now - windowStartTime >= windowSizeMillis) {
            // Add unused capacity as credits
            int unused = Math.max(0, windowLimit - currentWindowCount);
            availableCredits = Math.min(creditCap, availableCredits + unused);

            // Reset for next window
            currentWindowCount = 0;
            windowStartTime = now;
        }

        if (currentWindowCount < windowLimit) {
            currentWindowCount++;
            return true;
        } else if (availableCredits > 0) {
            availableCredits--;
            return true;
        } else {
            return false; // Rate limited
        }
    }
}
