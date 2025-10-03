import java.util.*;

public class VCS {
    private Repository repository;

    public VCS(String repoName) {
        this.repository = new Repository(repoName);
    }

    public Repository getRepository() {
        return repository;
    }

    public void addFile(String path, String content) {
        repository.addFile(path, content);
        System.out.println("Added file: " + path);
    }

    public void updateFile(String path, String newContent) {
        repository.updateFile(path, newContent);
        System.out.println("Updated file: " + path);
    }

    public void deleteFile(String path) {
        repository.deleteFile(path);
        System.out.println("Deleted file: " + path);
    }

    public Commit commit(String message) {
        Commit commit = repository.commit(message);
        System.out.println("Committed with ID: " + commit.getId() + " - " + commit.getMessage());
        return commit;
    }

    public void createBranch(String branchName) {
        repository.createBranch(branchName);
    }

    public void checkout(String branchOrCommitId) {
        // This is a simplified checkout. In a real VCS, this would involve
        // updating the working directory based on the target branch/commit.
        // For this example, we'll just change the current branch if it's a branch name.
        if (repository.getBranches().containsKey(branchOrCommitId)) {
            repository.setCurrentBranch(repository.getBranches().get(branchOrCommitId));
            System.out.println("Switched to branch: " + branchOrCommitId);
            // In a real VCS, you'd also update the working directory files here
            // based on the head of the new currentBranch.
            // For simplicity, we'll load the files from the head commit of the new branch.
            Commit headCommit = repository.getCurrentBranch().getHead();
            if (headCommit != null) {
                repository.getFiles().clear();
                for (Map.Entry<String, String> entry : headCommit.getChanges().entrySet()) {
                    repository.getFiles().put(entry.getKey(), new File(entry.getKey(), entry.getValue()));
                }
            }
        }
    }
}
