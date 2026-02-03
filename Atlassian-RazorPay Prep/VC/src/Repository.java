import java.util.*;


public class Repository {
    private final Map<String, Branch> branches = new HashMap<>();
    private final StagingArea stagingArea = new StagingArea();
    private Branch currentBranch;


    public Repository() {
        // Initialize with main branch and no commits
        Commit initial = new Commit("0", "Initial commit", new HashMap<>(), null);
        Branch main = new Branch("main", initial);
        branches.put("main", main);
        currentBranch = main;
    }


    public Branch getCurrentBranch() {
        return currentBranch;
    }


    public void setCurrentBranch(Branch branch) {
        this.currentBranch = branch;
    }


    public StagingArea getStagingArea() {
        return stagingArea;
    }


    public Map<String, Branch> getBranches() {
        return branches;
    }


    public void addBranch(Branch branch) {
        branches.put(branch.getName(), branch);
    }
}
