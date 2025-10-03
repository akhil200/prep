package src;

// TTLManager for background expiration (unchanged)
public class TTLManager implements Runnable {
    private final IKeyValueStore store;
    private final Clock clock;
    private volatile boolean running = true;

    public TTLManager(IKeyValueStore store, Clock clock) {
        this.store = store;
        this.clock = clock;
    }

    public void stop() { running = false; }

    @Override
    public void run() {
        while (running) {
            try {
                store.clearExpiredEntries();
                Thread.sleep(1000); // Sweep interval
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                running = false;
            }
        }
    }
}
