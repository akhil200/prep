import java.util.List;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) throws InterruptedException {
        //TIP Press <shortcut actionId="ShowIntentionActions"/> with your caret at the highlighted text
        // to see how IntelliJ IDEA suggests fixing it.
        System.out.printf("Hello and welcome!");

        for (int i = 1; i <= 5; i++) {
            //TIP Press <shortcut actionId="Debug"/> to start debugging your code. We have set one <icon src="AllIcons.Debugger.Db_set_breakpoint"/> breakpoint
            // for you, but you can always add more by pressing <shortcut actionId="ToggleLineBreakpoint"/>.
            System.out.println("i = " + i);
        }
        Garage garage = new Garage(10);
        List<Spot> spots = garage.getAvailableSpots();
        Ticket ticket = garage.reserveSpot(spots.get(0),"ABC","UPI");
        Thread.sleep(10);
        Ticket ticket2 = garage.reserveSpot(spots.get(0),"MOD","UPI");
        garage.releaseSpot(spots.get(0));
        Thread.sleep(10);
        Ticket ticket3 = garage.reserveSpot(spots.get(0),"MOD","UPI");
    }
}