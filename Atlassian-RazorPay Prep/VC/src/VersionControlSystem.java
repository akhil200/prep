public interface VersionControlSystem {
    void addFile(String fileName, String content);
    void commit(String message);
    void createBranch(String branchName);
    void checkoutBranch(String branchName);
    void rollback(String commitId);
    void printCurrentFiles();
}
