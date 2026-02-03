import java.util.concurrent.locks.ReentrantLock;

public class Product{
    String productID;
    String name;
    ReentrantLock lock = new ReentrantLock();

    public  Product(String id){
        this.productID=id;
    }

    public void lock(){
        lock.lock();
    }

    public void unlock(){
        lock.unlock();
    }
}