import java.util.concurrent.locks.ReentrantLock;

public class Seat {
    int row;
    int column;
    String status;
    int id;
    final ReentrantLock lock = new ReentrantLock();

    public int getId() {
        return id;
    }

    public void lock() {
        this.lock.lock();
    }
    public void unlock(){
        this.lock.unlock();
    }

    //Available, booked.
}
