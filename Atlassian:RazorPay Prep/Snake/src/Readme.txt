Snake can move in a given direction and when it eats the food, the length of snake increases.
When the snake crosses itself, the game will be over.
Food will be generated at a given interval.



Snake - Position,Direction,length.
Position/Cell - x,y.
Board - 2d array with food positions.
Direction enum - up,down,left,right.
Instruction enum - up,down,left,right.

Game

List<Instructions>
FoodPosition.

isOver();
updateFood();
isSnakeCross();

user instruction
wall hit/food swallow.


Main - Game.startgame();

events.
start with 0,0.
update direction based on instruction and keep moving in that direction until next
instruction.
increase length on food swallow and updatefoodlocation(), increase score;

wall hit - game over.
snake cross itself - gameover.


length of snake becomes larger than the length of board.



Pros and cons of deque and hashset


Critical review
Updating direction is sufficient on instruction since move inside snake checks direction every second;







array list - normal array.
linked list - ...

peek works for all
stack - push pop peek
queue, dequeue,priority queue - add ,remove,peek.
map(TreeMap/HashMap) - put get remove.
set() - add get remove.

Queue<Int> q=new Queue();
Deque<Cell> dequeue=new LinkedList<>();

