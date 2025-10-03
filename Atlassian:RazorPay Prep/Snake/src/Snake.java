import java.util.*;
import java.util.concurrent.ArrayBlockingQueue;

enum Direction{
    UP,DOWN,LEFT,RIGHT;
}

public class Snake {
    private int length;
    Direction direction;
    Deque<Cell> body;
    Set<Cell> occupied;
    int count;
    public Snake(int length,int startX,int startY){
        this.length=length;
        body=new LinkedList<Cell>();
        occupied=new HashSet<Cell>();
        this.direction= Direction.RIGHT;
        for(int i=0;i<length;i++){
            body.addLast(new Cell(startX,startY-i));
        }
        count=0;
    }

    public Cell updateSnakePos(){
        Cell mouth = body.peek();
        if(mouth==null)
            return null;
        int x=mouth.x;
        int y=mouth.y;
        switch (this.direction){
            case UP:{
                x--;
                break;
            }
            case DOWN:{
                x++;
                break;
            }
            case RIGHT:{
                y++;
                break;
            }
            case LEFT:{
                y--;
                break;
            }
        }
        Cell cell=new Cell(x,y);
        body.addFirst(cell);
        body.removeLast();
        count++;
        if(count==5){
            count=0;
            this.length++;
        }
        return cell;
    }

    public void move(){
        //update mouth and tail position by 1 unit/time based on current position and direction.
        Runnable task = () -> {
            System.out.println("Task for move snake running in thread: " + Thread.currentThread().getName());
            while(true){
                Cell cell = updateSnakePos();
                if(cell==null)
                    continue;
                System.out.println("Updated Snake mouth Position: x= " + cell.x +" y=" + cell.y);
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        };
        Thread thread=new Thread(task);
        thread.start();
    }

    public Direction getDirection() {
        return direction;
    }

    public int getLength() {
        return length;
    }

    public void setDirection(Direction direction) {
        this.direction = direction;
    }

    public void setLength(int length) {
        this.length = length;
    }

    public Cell getMouth(){
        return this.body.peek();
    }
    public Cell getTail(){
        return !this.body.isEmpty()? this.body.peekLast():null;
    }
    public Deque<Cell> getBody(){
        return this.body;
    }
}

