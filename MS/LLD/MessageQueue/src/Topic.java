import java.util.ArrayList;
import java.util.List;

public class Topic {
    private final String name;
    private final List<Partition> partitions;

    public Topic(String name, int partitionCount) {
        this.name = name;
        this.partitions = new ArrayList<>();
        for (int i = 0; i < partitionCount; i++) {
            partitions.add(new Partition(name + "-partition-" + i));
        }
    }

    public Partition getPartitionForKey(String key) {
        int index = Math.abs(key.hashCode()) % partitions.size();
        return partitions.get(index);
    }

    public List<Partition> getPartitions() {
        return partitions;
    }
}
