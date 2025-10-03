package src;

// Exception thrown when a key is not found or has expired
public class KeyNotFoundException extends RuntimeException {
    public KeyNotFoundException(String message) {
        super(message);
    }
}
