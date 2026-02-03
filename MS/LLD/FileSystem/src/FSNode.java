import java.util.*;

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

    public FSNode(String name,boolean isFile){
        this.name=name;
        this.isFile=isFile;
        if(!isFile){
            children = new HashMap<>();
        }
    }



}