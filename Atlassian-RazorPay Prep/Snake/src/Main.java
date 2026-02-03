import java.util.*;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        System.out.println("Hello, World!");
//        SnakeGameImpl snakeGame = new SnakeGameImpl(10,10);
//        //snakeGame.startGame();
//        String arr[]=new String[]{"UP","RIGHT","DOWN","LEFT","DOWN","RIGHT","DOWN","LEFT","UP","RIGHT","UP","RIGHT"};
//        for(int i=0;i<arr.length;i++){
//            snakeGame.moveSnake(arr[i]);
//            System.out.println(arr[i]+snakeGame.isGameOver());
//        }


        Stack<Pair> stack=new Stack<>();
        Iterator<Pair> iterator=stack.iterator();
        while(iterator.hasNext()){
            System.out.println(iterator.next().x);
        }
        Queue<Pair> queue = new LinkedList<>();
        Queue<Pair> priorityQueue = new PriorityQueue<>();
        priorityQueue.add(new Pair(5,4));
        priorityQueue.add(new Pair(6,7));
        Iterator<Pair> iterator1=priorityQueue.iterator();
        while(iterator1.hasNext()){
            System.out.println(iterator1.next().x);
        }


        Map<String,Integer> map=new HashMap<>();
        Set<Pair> set=new HashSet<>();
        List<Pair> list = new ArrayList<>();
        List<Pair> list2 = new LinkedList<>();
        list2.get
        se

    }
}

class Pair{
    int x;
    int y;
    public Pair(int x,int y){
        this.x=x;
        this.y=y;
    }
}