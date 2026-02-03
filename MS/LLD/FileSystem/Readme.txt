https://medium.com/root-node/design-in-memory-file-system-96ee6c484616
Composite design pattern
Cool — thanks for sharing that. The Medium article is about designing an in-memory file system (with operations like ls, mkdir, addContentToFile, readContentFromFile). We can do a detailed LLD of a similar system (in-memory) but perhaps more feature-rich. Let’s build upon that, expand a bit, and specify low‑level classes, data structures, algorithms, etc.

In-Memory File System — Low Level Design
Let’s assume we want to build an in-memory file system with similar operations, plus maybe a few more (delete, move, etc.). We want it efficient, clear, testable.
1. Functional Requirements (In-Memory FS)
We’ll assume:
	• ls(path): list files/directories at path or if file, return file name only.
	• mkdir(path): create directory, including intermediate ones.
	• addContentToFile(path, content): if file exists, append; else create.
	• readContentFromFile(path): return content.
	• Additional ops:
		○ rm(path): delete file or empty directory.
		○ move(srcPath, destPath): move or rename.
		○ writeToFile(path, content): overwrite file content instead of append.






2. Key Data Structures / Classes
We will base on the unified design (filesystem node class that handles both files and directories), since it's clean.
// Pseudocode / some typed language (e.g. Java / C# / Python with types)
class FSNode {
    String name;                 // name of file or directory
    boolean isFile;              // true if file, false if directory
    StringBuilder content;       // only valid if isFile == true
    Map<String, FSNode> children; // valid if isFile == false
    FSNode parent;               // pointer to parent (optional, for deletion / move)

    // timestamps, metadata (optional): createdTime, modifiedTime, etc.
    long createdTime;
    long modifiedTime;
    long accessedTime;

    // permissions metadata (optional)
}
Then the top-level:
class FileSystem {
    FSNode root;

    FileSystem() {
        root = new FSNode("", false);  // root is directory; name maybe empty or "/"
    }

    List<String> ls(String path);
    void mkdir(String path);
    void addContentToFile(String filePath, String content);
    String readContentFromFile(String filePath);
    void rm(String path);             // delete
    void move(String src, String dst);
    void writeToFile(String filePath, String content);
    // maybe chmod, etc.
}

3. Path Traversal Helpers

Common code: convert a path like "/a/b/c" into components ["a","b","c"]. Traverse from root through children, creating directories (for mkdir) or erroring if missing (for read or ls), etc.
We may have helper:
FSNode traverse(Path path, boolean createIntermediate, boolean expectFile, boolean expectDirectory)
	• createIntermediate: if true, missing directories are created along the way (used by mkdir and addContentToFile)
	• expectFile / expectDirectory: to decide error or behavior when last component is file vs directory.

4. Operations (Detailed)
ls(path)
	• Split path into components.
	• Traverse to the node at path (let’s call it node).
	• If node is a file → return list with only the last name.
	• Else (directory):
		○ Collect keys of node.children → names of all files/subdirs.
		○ Sort lexicographically.
		○ Return list.
mkdir(path)
	• Traverse with createIntermediate=true, expectDirectory=true.
	• For each component, if child missing, create new FSNode with isFile=false.
	• Update metadata (timestamps, etc.) along the way.
addContentToFile(path, content)
	• Traverse path with createIntermediate=true up to the parent directory of the file.
	• For the last component:
		○ If a node exists and isFile==true: append content.
		○ Else if exists and isFile==false: error (a directory of that name).
		○ Else: create new FSNode with name, mark isFile=true, initialize content, attach to parent.
	• Update modified time.
readContentFromFile(path)
	• Traverse expecting the file node.
	• If isFile==true, return content string.
	• Else error.
delete/rm(path)
	• Traverse to node’s parent.
	• If last component exists in parent.children:
		○ If node is directory but non-empty → maybe error or recursively delete (depending design).
		○ Remove from parent.children.
	• Update metadata.
move(src, dest)
	• Traverse src node; traverse destination parent.
	• Remove src from srcParent.children and attach to destParent.children under new name.
	• Update parent pointer in moved node.
	• Update modified times appropriately.
5. Memory Considerations
	• Using Map<String, FSNode> in each directory: could be hash map or tree map depending on needs (hash gives faster lookup; tree gives ordering, though we sort on ls anyway).
	• Using StringBuilder for file content (for multiple appends) or maybe list of chunks or rope structure if content is large.
6. Complexity Analysis
	• ls: O(p + k log k), where p = number of components in path (depth), k = number of children in directory (since we need to sort).
	• mkdir: O(p) (creating intermediate dirs).
	• addContentToFile: O(p + len(content)) (for append).
	• readContentFromFile: O(p + size of file content).
	• rm / move: O(p_src + p_dst + maybe subtree size for recursive delete).
7. Edge Cases and Constraints
	• Path is “/” special case (root).
	• Names do not end with /.
	• Ensuring no duplicate child names in same directory.
	• Handling of invalid paths (e.g., parent missing when createIntermediate=false).
	• Distinguish file vs dir collisions (e.g., trying to create file where directory exists with same name or vice versa).
	• Handling very large content in memory (we assume memory is sufficient for now).
8. Example Code Snippets
Here’s how traverse might look (in Java‑like):
private FSNode traverse(String path, boolean createIntermediate, boolean expectFile, boolean expectDirectory) {
    if (!path.startsWith("/")) throw new IllegalArgumentException("Invalid path");
    if (path.equals("/")) return root;
    String[] parts = path.split("/");
    FSNode node = root;
    for (int i = 1; i < parts.length; i++) {
        String part = parts[i];
        boolean isLast = (i == parts.length - 1);
        if (!node.children.containsKey(part)) {
            if (createIntermediate || (isLast && expectFile)) {
                // if last and expectFile, we might allow missing and create
                FSNode newNode = new FSNode(part, false); // assume directory
                node.children.put(part, newNode);
                newNode.parent = node;
                node = newNode;
            } else {
                throw new FileNotFoundException();
            }
        } else {
            node = node.children.get(part);
        }
    }
    // If expectDirectory but node.isFile == true → error
    // If expectFile and node.isFile == false → maybe treat as file on write or error on read
    return node;
}
9. Class Fields / Methods Summary
class FSNode {
    String name;
    boolean isFile;
    StringBuilder content;
    Map<String, FSNode> children;
    FSNode parent;
    long createdTime, modifiedTime, accessedTime;
// constructors, getters/setters
}
class FileSystem {
    FSNode root;
List<String> ls(String path);
    void mkdir(String path);
    void addContentToFile(String filePath, String content);
    String readContentFromFile(String filePath);
    void rm(String path, boolean recursive);
    void move(String srcPath, String destPath);
    void writeToFile(String filePath, String content);
}
10. Test Examples
	• Basic creation:
		○ mkdir("/a/b"), then ls("/") → should include "a".
	• File vs directory conflicts:
		○ Try addContentToFile("/a/b", "data") after mkdir("/a/b") → error.
	• Moving directory with subtree:
		○ mkdir("/a/b/c"), addContentToFile("/a/b/c/d", "hello"), then move("/a/b", "/x") → ensure /x/c/d now exists.
	• Deletion:
		○ rm("/a/b") (if recursive) → everything under b gone.

If you like, I can produce the full low‑level design in UML, sequence diagrams, and possibly a more feature‑complete version (with permissions, size constraints etc.), based on that in‑memory model. Do you want that?
