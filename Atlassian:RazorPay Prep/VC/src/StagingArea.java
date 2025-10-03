import java.util.*;


public class StagingArea {
    private final Map<String, File> stagedFiles = new HashMap<>();


    public void addFile(File file) {
        stagedFiles.put(file.getName(), file);
    }


    public Map<String, File> getStagedFiles() {
        return new HashMap<>(stagedFiles);
    }


    public void clear() {
        stagedFiles.clear();
    }
}
