import java.util.*;


public class SimpleVersionControlSystem implements VersionControlSystem {
    private final Repository repository;
    private int commitCounter = 1;


    public SimpleVersionControlSystem() {
        this.repository = new Repository();
    }


    @Override
    public void addFile(String fileName, String content) {
        File file = new File(fileName, content);
        repository.getStagingArea().addFile(file);
    }


    @Override
    public void commit(String message) {
        Branch currentBranch = repository.getCurrentBranch();
        Commit parentCommit = currentBranch.getHead();


        // Merge parent's files with staged files (overwrite if same name)
        Map<String, File> newFiles = new HashMap<>();
        if (parentCommit != null) {
            newFiles.putAll(parentCommit.getFiles());
        }
        newFiles.putAll(repository.getStagingArea().getStagedFiles());


        String commitId = String.valueOf(commitCounter++);
        Commit newCommit = new Commit(commitId, message, newFiles, parentCommit);


        currentBranch.setHead(newCommit);
        repository.getStagingArea().clear();


        System.out.println("Committed with ID: " + commitId);
    }


    @Override
    public void createBranch(String branchName) {
        if (repository.getBranches().containsKey(branchName)) {
            throw new IllegalArgumentException("Branch already exists");
        }
        Commit currentHead = repository.getCurrentBranch().getHead();
        Branch newBranch = new Branch(branchName, currentHead);
        repository.addBranch(newBranch);
        System.out.println("Branch created: " + branchName);
    }


    @Override
    public void checkoutBranch(String branchName) {
        Branch branch = repository.getBranches().get(branchName);
        if (branch == null) {
            throw new IllegalArgumentException("Branch does not exist");
        }
        repository.setCurrentBranch(branch);
        repository.getStagingArea().clear();
        System.out.println("Checked out to branch: " + branchName);
    }


    @Override
    public void rollback(String commitId) {
        Branch currentBranch = repository.getCurrentBranch();
        Commit commit = currentBranch.getHead();


        while (commit != null && !commit.getCommitId().equals(commitId)) {
            commit = commit.getParent();
        }


        if (commit == null) {
            throw new IllegalArgumentException("Invalid commit ID: " + commitId);
        }


        currentBranch.setHead(commit);
        repository.getStagingArea().clear();
        System.out.println("Rolled back to commit: " + commitId);
    }


    @Override
    public void printCurrentFiles() {
        Commit head = repository.getCurrentBranch().getHead();
        System.out.println("Files in current commit (" + head.getCommitId() + "):");
        for (File f : head.getFiles().values()) {
            System.out.println(" - " + f.getName() + ": " + f.getContent());
        }
    }
}
