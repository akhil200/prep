import java.util.*;


public class Commit {
    private final String commitId;
    private final String message;
    private final Map<String, File> files; // snapshot
    private final Commit parent;


    public Commit(String commitId, String message, Map<String, File> files, Commit parent) {
        this.commitId = commitId;
        this.message = message;
        this.files = new HashMap<>(files); // deep copy for immutability
        this.parent = parent;
    }


    public String getCommitId() {
        return commitId;
    }


    public String getMessage() {
        return message;
    }


    public Map<String, File> getFiles() {
        return Collections.unmodifiableMap(files);
    }


    public Commit getParent() {
        return parent;
    }
}
