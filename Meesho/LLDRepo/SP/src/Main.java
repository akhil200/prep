import model.*;
import enums.*;

import java.util.List;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        //TIP Press <shortcut actionId="ShowIntentionActions"/> with your caret at the highlighted text
        // to see how IntelliJ IDEA suggests fixing it.
        System.out.printf("Hello and welcome!");

        for (int i = 1; i <= 5; i++) {
            //TIP Press <shortcut actionId="Debug"/> to start debugging your code. We have set one <icon src="AllIcons.Debugger.Db_set_breakpoint"/> breakpoint
            // for you, but you can always add more by pressing <shortcut actionId="ToggleLineBreakpoint"/>.
            System.out.println("i = " + i);
        }

        SprintPlanner sprintPlanner = new SprintPlanner();
        Sprint sprint = sprintPlanner.createSprint("S26");
        Task task1= new Task();
        sprint.addTask(task1);
        sprint.addTask(new Task());
        sprint.addTask(new Task());
        sprint.addTask(new Task());
        sprint.removeTasK(task1);
        task1.setStatus("inprogress");
        sprint.getTaskAssignedTo("UserA");
        List<Task> delayedTasks = sprint.getDelayedTasks();
    }
}