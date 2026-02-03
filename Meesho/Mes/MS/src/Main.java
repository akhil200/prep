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

        InventorySystem system= new InventorySystem();
        system.addProduct("1","Biscuit",30);
        system.blockInventory("1",5,"O1");
        system.getInventory("1");//25
        system.confirmOrder("O1");


        system.blockInventory("1",1,"O2");
        system.getInventory("1");//18
        system.confirmOrder("O2");


        system.blockInventory("1",10,"O3");
        system.getInventory("1");//8



        Thread.sleep(5000);
        //system.confirmOrder("O2");
        system.getInventory("1");//30-5-7 = 18

        System.out.println("Yo");
    }
}