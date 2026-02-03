import java.util.*;

class Interval {
    int startTime, endTime;
    Interval(int start, int end) {
        this.startTime = start;
        this.endTime = end;
    }
}

class Court {
    int id;
    int numBookingsSinceMaintenance;
    Court(int id, int num) {
        this.id = id;
        this.numBookingsSinceMaintenance = num;
    }
}

class CourtPQEntry {
    Court court;
    int availableTime;
    CourtPQEntry(Court court, int availableTime) {
        this.court = court;
        this.availableTime = availableTime;
    }
}

public class CourtAllocation {
    static int numberOfBookingsForMaint = 2;
    static int bufferTime = 3;

    public CourtAllocation(){

    }
    public static Map<Integer, List<Interval>> assignCourt(List<Interval> intervals) {
        intervals.sort(Comparator.comparingInt(a -> a.endTime));
        PriorityQueue<CourtPQEntry> minHeap = new PriorityQueue<>(Comparator.comparingInt(a -> a.availableTime));
        Map<Integer, List<Interval>> courtAssignment = new HashMap<>();
        Map<Integer, Court> courtMap = new HashMap<>();
        int courtId = 0;

        for (int index = 0; index < intervals.size(); index++) {
            Interval interval = intervals.get(index);
            if (!minHeap.isEmpty() && interval.startTime >= minHeap.peek().availableTime) {
                CourtPQEntry entry = minHeap.poll();
                Court court = entry.court;
                if (court.numBookingsSinceMaintenance >= numberOfBookingsForMaint) {
                    court.numBookingsSinceMaintenance = 0;
                    minHeap.add(new CourtPQEntry(court, entry.availableTime + bufferTime));
                    index--;
                } else {
                    court.numBookingsSinceMaintenance++;
                    courtAssignment.computeIfAbsent(court.id, k -> new ArrayList<>()).add(interval);
                    minHeap.add(new CourtPQEntry(court, interval.endTime));
                }
            } else {
                courtId++;
                Court court = new Court(courtId, 1);
                courtAssignment.computeIfAbsent(court.id, k -> new ArrayList<>()).add(interval);
                minHeap.add(new CourtPQEntry(court, interval.endTime));
                courtMap.put(court.id, court);
            }
        }
        return courtAssignment;
    }
}