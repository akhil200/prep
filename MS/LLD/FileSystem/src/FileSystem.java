import java.util.*;

class FileSystem {
    FSNode root;

    public FileSystem() {
        root = new FSNode("", false);  // root is directory; name maybe empty or "/"
    }

    List<String> ls(String path){
        String[] nodes = path.split("/");
        FSNode node=root;
        for(String nodeStr:nodes){
            if(node.children.containsKey(nodeStr)){
                node=node.children.get(nodeStr);
            }
        }
        List<String> lsList = new ArrayList<>();
        Map<String,FSNode> mp = node.children;
        mp.forEach((key,value)->{
            lsList.add(key);
            System.out.println(key);
        });
        return lsList;
    }

    void mkdir(String path){
        String[] nodes = path.split("/");
        FSNode node=root;
        for(String nodeStr:nodes){
            if(node.children.containsKey(nodeStr)){
                node=node.children.get(nodeStr);
            }
            else{
                node.children.put(nodeStr,new FSNode(nodeStr,false));
                node=node.children.get(nodeStr);
            }
        }
    }

    List<String> pwd(String nodeStr){
        List<String> path = new ArrayList<>();
        dfs(root,nodeStr,path);
        for(String str:path){
            System.out.println(str);
        }
        return path;
    }
    boolean dfs(FSNode root,String name,List<String> path){
        path.add(root.name);
        if(root.name.equals(name))
            return true;
        for(FSNode child:root.children.values()){
            if(dfs(child,name,path))
                return true;
        }
        path.remove(path.size()-1);
        return false;
    }

//    void addContentToFile(String filePath, String content);
//    String readContentFromFile(String filePath);
//    void rm(String path);             // delete
//    void move(String src, String dst);
//    void writeToFile(String filePath, String content);
    // maybe chmod, etc.
}