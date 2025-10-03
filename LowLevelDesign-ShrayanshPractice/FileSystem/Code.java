import java.util.*;

class FSNode {
    String name;
    boolean isFile;
    StringBuilder content;                    // Valid only if isFile
    Map<String, FSNode> children;             // Valid only if directory
    FSNode parent;                            // Optional, for moves/deletes

    FSNode(String name, boolean isFile) {
        this.name = name;
        this.isFile = isFile;
        this.content = isFile ? new StringBuilder() : null;
        this.children = isFile ? null : new HashMap<>();
        this.parent = null;
    }
}

public class FileSystem {
    private final FSNode root;

    public FileSystem() {
        this.root = new FSNode("/", false);
    }

    // Utility: Split path and traverse to the node, optionally create dirs along the way
    private FSNode traverse(String path, boolean createMissing) {
        if (path.equals("/")) return root;
        String[] parts = path.split("/");
        FSNode curr = root;
        for (int i = 1; i < parts.length; i++) { // skip first "", because of leading /
            if (parts[i].isEmpty()) continue;
            if (curr.isFile)
                throw new RuntimeException("File in path where dir expected: " + parts[i]);
            if (!curr.children.containsKey(parts[i])) {
                if (createMissing) {
                    FSNode node = new FSNode(parts[i], false);
                    node.parent = curr;
                    curr.children.put(parts[i], node);
                } else {
                    throw new RuntimeException("Path not found: " + path);
                }
            }
            curr = curr.children.get(parts[i]);
        }
        return curr;
    }

    public List<String> ls(String path) {
        FSNode node = traverse(path, false);
        if (node.isFile) return List.of(node.name);
        List<String> res = new ArrayList<>(node.children.keySet());
        Collections.sort(res);
        return res;
    }

    public void mkdir(String path) {
        traverse(path, true);
    }

    public void addContentToFile(String filePath, String content) {
        String[] parts = filePath.split("/");
        String fileName = parts[parts.length - 1];
        String dirPath = filePath.substring(0, filePath.lastIndexOf("/"));
        if (dirPath.isEmpty()) dirPath = "/";
        FSNode dirNode = traverse(dirPath, true);
        FSNode fileNode;
        if (!dirNode.children.containsKey(fileName)) {
            fileNode = new FSNode(fileName, true);
            fileNode.parent = dirNode;
            dirNode.children.put(fileName, fileNode);
        } else {
            fileNode = dirNode.children.get(fileName);
            if (!fileNode.isFile) throw new RuntimeException("Name collision with directory: " + fileName);
        }
        fileNode.content.append(content);
    }

    public String readContentFromFile(String filePath) {
        FSNode node = traverse(filePath, false);
        if (!node.isFile) throw new RuntimeException("Path is not a file: " + filePath);
        return node.content.toString();
    }

    public void writeToFile(String filePath, String content) {
        String[] parts = filePath.split("/");
        String fileName = parts[parts.length - 1];
        String dirPath = filePath.substring(0, filePath.lastIndexOf("/"));
        if (dirPath.isEmpty()) dirPath = "/";
        FSNode dirNode = traverse(dirPath, true);
        FSNode fileNode;
        if (!dirNode.children.containsKey(fileName)) {
            fileNode = new FSNode(fileName, true);
            fileNode.parent = dirNode;
            dirNode.children.put(fileName, fileNode);
        } else {
            fileNode = dirNode.children.get(fileName);
            if (!fileNode.isFile) throw new RuntimeException("Name collision with directory: " + fileName);
            fileNode.content.setLength(0); // Clear previous content
        }
        fileNode.content.append(content);
    }

    public void rm(String path, boolean recursive) {
        if (path.equals("/")) throw new RuntimeException("Cannot remove root");
        String[] parts = path.split("/");
        String nodeName = parts[parts.length - 1];
        String dirPath = path.substring(0, path.lastIndexOf("/"));
        if (dirPath.isEmpty()) dirPath = "/";
        FSNode parentNode = traverse(dirPath, false);
        FSNode node = parentNode.children.get(nodeName);
        if (node == null) throw new RuntimeException("No such file or directory: " + path);
        if (!node.isFile && !node.children.isEmpty() && !recursive)
            throw new RuntimeException("Directory is not empty: " + path);
        parentNode.children.remove(nodeName);
    }

    public void move(String src, String dst) {
        if (src.equals("/") || dst.equals("/"))
            throw new RuntimeException("Cannot move root");
        FSNode srcNode = traverse(src, false);
        String[] srcParts = src.split("/");
        String srcName = srcParts[srcParts.length - 1];
        String srcParentPath = src.substring(0, src.lastIndexOf("/"));
        if (srcParentPath.isEmpty()) srcParentPath = "/";
        FSNode srcParent = traverse(srcParentPath, false);

        String[] dstParts = dst.split("/");
        String dstName = dstParts[dstParts.length - 1];
        String dstParentPath = dst.substring(0, dst.lastIndexOf("/"));
        if (dstParentPath.isEmpty()) dstParentPath = "/";
        FSNode dstParent = traverse(dstParentPath, true);

        // Remove from old parent
        srcParent.children.remove(srcName);

        // If destination exists and is directory, move inside it (as srcName)
        if (dstParent.children.containsKey(dstName) && !dstParent.children.get(dstName).isFile) {
            FSNode dstDir = dstParent.children.get(dstName);
            if (dstDir.children.containsKey(srcName))
                throw new RuntimeException("Destination already contains: " + srcName);
            dstDir.children.put(srcName, srcNode);
            srcNode.parent = dstDir;
        } else {
            if (dstParent.children.containsKey(dstName))
                throw new RuntimeException("Destination already exists: " + dstName);
            dstParent.children.put(dstName, srcNode);
            srcNode.parent = dstParent;
            srcNode.name = dstName;
        }
    }

    // Test/Demo usage
    public static void main(String[] args) {
        FileSystem fs = new FileSystem();
        fs.mkdir("/a/b/c");
        fs.addContentToFile("/a/b/c/d", "hello");
        System.out.println(fs.ls("/"));                // [a]
        System.out.println(fs.ls("/a/b/c"));           // [d]
        System.out.println(fs.readContentFromFile("/a/b/c/d")); // hello
        fs.writeToFile("/a/b/c/d", "new");
        System.out.println(fs.readContentFromFile("/a/b/c/d")); // new
        fs.rm("/a/b/c/d", false);
        System.out.println(fs.ls("/a/b/c"));           // []
        fs.addContentToFile("/a/b/c/d", "hi again");
        fs.move("/a/b/c/d", "/a/b/d2");
        System.out.println(fs.ls("/a/b"));             // [c, d2]
        System.out.println(fs.readContentFromFile("/a/b/d2")); // hi again
    }
}