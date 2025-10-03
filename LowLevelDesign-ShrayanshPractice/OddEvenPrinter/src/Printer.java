public class Printer implements Runnable{
    static int counter=0;
    static Object lock = new Object();
    int reminder;
    public Printer(int reminder){
        this.reminder=reminder;
    }
    public void run(){
        for(int i=0;i<10;i++){
            synchronized(lock){
                while(counter%2!=reminder){
                    try {
                        lock.wait();
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                }
                System.out.println(Thread.currentThread().getName()+" "+counter);
                counter++;
                lock.notifyAll();
            }
        }
    }
}
