package src;

// Exception thrown for invalid TTL values
public class InvalidTTLException extends RuntimeException {
    public InvalidTTLException(String message) {
        super(message);
    }
}