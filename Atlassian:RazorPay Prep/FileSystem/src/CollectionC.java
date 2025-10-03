import java.util.*;

public class CollectionC {
    private String name;
    private List<File> fileList;
    private int size;

    public CollectionC(String fileName,int fileSize,String name){
        this.name=name;
        this.fileList=new ArrayList<>();
        this.fileList.add(new File(fileName,fileSize));
        this.size=fileSize;
    }

    public void addFile(String fileName,int fileSize){
        this.fileList.add(new File(fileName,fileSize));
        this.size+=fileSize;
    }

    public String getName() {
        return name;
    }

    public int getSize(){
        return this.size;
    }

    public int size() {
        return this.size;
    }
}

class File{
    private String name;
    private int size;
    public File(String name,int size){
        this.name=name;
        this.size=size;
    }
}