import java.util.*;
import java.lang.*;
import java.io.*;


//start , maintain and end game.
public class SnakeGameImpl implements SnakeGame {
    Snake snake;
    int foodX;
    int foodY;
    int score;
    int N;
    int M;
    boolean gameOver=false;
    public SnakeGameImpl(int n,int m) throws InterruptedException {
        snake = new Snake(3,3,3);
        //generateFood();
        this.foodX=3;
        this.foodY=6;
        N=n;
        M=m;
        startGame();
    }

    public void moveSnake(String instruction){
        Direction direction;
        switch(instruction){
            case "UP":{
                direction=Direction.UP;
            }
            case "DOWN":{
                direction=Direction.DOWN;
            }
            case "LEFT":{
                direction=Direction.LEFT;
            }
            case "RIGHT":{
                direction=Direction.RIGHT;
            }
            default:{
                direction=Direction.RIGHT;
            }
        }
        this.snake.setDirection(direction);
        this.snake.updateSnakePos();
        //add move logic.
    }

    public boolean isGameOver() {
//        while(!gameOver){
        Cell mouth=snake.getMouth();
        Cell tail=snake.getTail();
        if(mouth==null || tail == null)
            //   continue;
            return false;
        handleWallHit(mouth);
        if(checkCollision(mouth)){
            System.out.println("Oops,Snake crossed itself,Game over.Score = "+this.score);
            this.gameOver=true;
            return true;
        }
        if(mouth.x==this.foodX && mouth.y==this.foodY){
            this.score++;
            System.out.println("Score updated: "+ this.score);
            generateFood();
            snake.setLength(snake.getLength()+1);
        }
        // }
        return false;
    }

    public void startGame() {
        System.out.println("Game Started");
        System.out.println("tail"+this.snake.getTail().x+this.snake.getTail().y);
    }

    public boolean checkCollision(Cell mouth){
        Deque <Cell> body=new ArrayDeque<>(this.snake.getBody());
        int count=0;
        if(body!=null){
            for(Cell cell:body){
                if(cell.x==mouth.x && cell.y==mouth.y && count>1)
                    return true;
                count++;
            }
        }
        return false;
        // 2nd approach via hashset.
    }

    public void handleWallHit(Cell mouth){
        if(mouth.x>=N || mouth.y>=M || mouth.x<0 || mouth.y<0) {
            Deque<Cell> body = this.snake.getBody();
            if (body != null) {
                body.addLast(new Cell(3,3));
            }
            switch (snake.direction){
                case RIGHT:{

                }
                case LEFT:{

                }
                case UP:{

                }
                case DOWN:{

                }
            }
            System.out.println("Snake hit the wall");
        }
    }


    private void generateFood(){
        this.foodX=(int)(Math.random() * 100);
        this.foodY=(int)(Math.random() * 100);
        System.out.println("Updated Food Position: x= " + this.foodX +" y=" + this.foodY);
    }

    private void triggerFoodPositionUpdates() throws InterruptedException {
        Runnable task = () -> {
            System.out.println("Task running in thread: " + Thread.currentThread().getName());
            while(true){
                generateFood();
                try {
                    Thread.sleep(6000);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        };
        Thread thread=new Thread(task);
        thread.start();
    }

    public void updateSnake(int index){
        List<Direction> instructions = new ArrayList<>(4);
        instructions.add(Direction.UP);
        instructions.add(Direction.RIGHT);
        instructions.add(Direction.DOWN);
        instructions.add(Direction.LEFT);
        this.snake.setDirection(instructions.get(index));
    }

    public void moveSnakeonInstruction() throws InterruptedException {
        Runnable task = () -> {
            System.out.println("Task running in thread: " + Thread.currentThread().getName());
            while(true){
                int rand = (int)(Math.random() * 4);
                updateSnake(rand);
                System.out.println("Updated Instruction: " + rand);
                try {
                    Thread.sleep(3000);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        };
        Thread thread=new Thread(task);
        thread.start();
    }
}
