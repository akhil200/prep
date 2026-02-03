import java.util.ArrayList;
import java.util.List;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public void testMethod(){
        System.out.println("I am a Test method");
        Main.main();
    }

    private static void main() {
        System.out.println("Dummy main method");
    }

    public static void main(String[] args) {
        //TIP Press <shortcut actionId="ShowIntentionActions"/> with your caret at the highlighted text
        // to see how IntelliJ IDEA suggests fixing it.
        //System.out.println("Hello and welcome!");
        Main main = new Main();
        main.testMethod();
        for (int i = 1; i <= 5; i++) {
            //TIP Press <shortcut actionId="Debug"/> to start debugging your code. We have set one <icon src="AllIcons.Debugger.Db_set_breakpoint"/> breakpoint
            // for you, but you can always add more by pressing <shortcut actionId="ToggleLineBreakpoint"/>.
            //System.out.println("i = " + i);
        }
        BookMyShow system=new BookMyShow();
        system.createShow("Jaipur");
        system.createShow("Bengaluru");
        List<Show> shows=system.getShows("Bengaluru");
        List<Seat> seats=system.getSeats(shows.size()-1);
        List<Seat> seatsToBook = new ArrayList<>();
        for(int i=0;i<4;i++){
            seatsToBook.add(seats.get(i));
        }
        Ticket ticket = system.bookSeats(shows.size()-1,seatsToBook,"ABC","Credit Card");
        Ticket ticket2 = system.bookSeats(shows.size()-1,seatsToBook,"DEF","Debit Card");
        List<Seat> seatsToBook2 = new ArrayList<>();
        for(int i=5;i<9;i++){
            seatsToBook2.add(seats.get(i));
        }
        ticket2 = system.bookSeats(shows.size()-1,seatsToBook2,"DEF","Debit Card");
    }
}