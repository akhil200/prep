import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        List<Interval> intervals = new ArrayList<>();
        intervals.add(new Interval(1, 4));
        intervals.add(new Interval(4, 7));
        intervals.add(new Interval(7, 10));
        intervals.add(new Interval(10, 13));
        CourtAllocation courtAllocation = new CourtAllocation();
        Map<Integer, List<Interval>> courtList = courtAllocation.assignCourt(intervals);
        for (Map.Entry<Integer, List<Interval>> entry : courtList.entrySet()) {
            System.out.print(entry.getKey() + "->");
            for (Interval interval : entry.getValue()) {
                System.out.print("[" + interval.startTime + "," + interval.endTime + "] ");
            }
            System.out.println();
        }
    }
}