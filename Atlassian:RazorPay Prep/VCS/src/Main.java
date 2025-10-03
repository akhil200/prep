public class Main {
    public static void main(String[] args) {
        System.out.println("Hello, World!");
        VCS vcs = new VCS("MyVCS");
        vcs.addFile("file1.txt", "Initial content");
        vcs.updateFile("file1.txt", "Updated content");
        Commit commit1 = vcs.commit("Initial commit");
        vcs.createBranch("branch1");
        vcs.checkout("branch1");
        vcs.addFile("file2.txt", "New file content");
        Commit commit2 = vcs.commit("Added file2.txt");
        vcs.checkout(commit1.getId());
        vcs.deleteFile("file1.txt");
        vcs.commit("Deleted file1.txt");
    }
}