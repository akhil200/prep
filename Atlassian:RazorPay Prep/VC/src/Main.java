public class Main {
    public static void main(String[] args) {
        VersionControlSystem vcs = new SimpleVersionControlSystem();


        vcs.addFile("file1.txt", "Hello");
        vcs.addFile("file2.txt", "World");
        vcs.commit("Initial commit");


        vcs.createBranch("feature");
        vcs.checkoutBranch("feature");


        vcs.addFile("file1.txt", "Hello V2");
        vcs.commit("Updated file1 on feature");


        vcs.printCurrentFiles();


        vcs.rollback("1");  // Roll back to initial commit
        vcs.printCurrentFiles();
    }
}


