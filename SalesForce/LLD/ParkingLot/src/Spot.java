import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class Spot {
    int x;
    int y;
    String status;
    Lock lock;
    public Spot(int x,int y){
        this.x=x;
        this.y=y;
        this.status="Available";
        this.lock=new ReentrantLock();
    }

    public void setStatus(String s){
        this.status=s;
    }

    public void lock(){
        this.lock.lock();
    }

    public void unlock(){
        this.lock.unlock();
    }
}
