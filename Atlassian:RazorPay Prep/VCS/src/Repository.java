import java.util.*;

public class Repository {
    private String name;
    private Map<String, Branch> branches;
    private Branch currentBranch;
    private Map<String, File> files; // Represents the current state of files in the working directory

    public Repository(String name) {
        this.name = name;
        this.branches = new HashMap<>();
        this.files = new HashMap<>();
        // Initialize with a default 'master' branch
        Branch masterBranch = new Branch("master");
        this.branches.put("master", masterBranch);
        this.currentBranch = masterBranch;
    }

    public String getName() {
        return name;
    }

    public Map<String, Branch> getBranches() {
        return branches;
    }

    public Branch getCurrentBranch() {
        return currentBranch;
    }

    public Map<String, File> getFiles() {
        return files;
    }

    public void addFile(String path, String content) {
        files.put(path, new File(path, content));
    }

    public void updateFile(String path, String newContent) {
        File file = files.get(path);
        if (file != null) {
            file.setContent(newContent);
        } else {
            System.out.println("File not found: " + path);
        }
    }

    public void deleteFile(String path) {
        files.remove(path);
    }

    public Commit commit(String message) {
        Map<String, String> changes = new HashMap<>();
        for (File file : files.values()) {
            changes.put(file.getPath(), file.getContent());
        }
        String commitId = generateCommitId(message, changes);
        Commit newCommit = new Commit(commitId, message, changes);
        currentBranch.addCommit(newCommit);
        return newCommit;
    }

    private String generateCommitId(String message, Map<String, String> changes) {
        return "..";
    }

    public void createBranch(String branchName) {
        if (branches.containsKey(branchName)) {
            System.out.println("Branch '" + branchName + "' already exists.");
            return;
        }
        Branch newBranch = new Branch(branchName);
        // New branch starts from the current branch's head
        newBranch.setHead(currentBranch.getHead());
        branches.put(branchName, newBranch);
        System.out.println("Branch '" + branchName + "' created.");
    }

    public void setCurrentBranch(Branch branch) {
    }
}
