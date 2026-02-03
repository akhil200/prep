import java.util.*;

public class Branch {
    private String name;
    private List<Commit> commits;
    private Commit head;

    public Branch(String name) {
        this.name = name;
        this.commits = new ArrayList<>();
        this.head = null;
    }

    public String getName() {
        return name;
    }

    public List<Commit> getCommits() {
        return commits;
    }

    public Commit getHead() {
        return head;
    }

    public void addCommit(Commit commit) {
        this.commits.add(commit);
        this.head = commit;
    }

    public void setHead(Commit head) {
        this.head = head;
    }
}
