import java.util.*;

public class FileSystem {
    private int sizeProcessed;
    Map<String,CollectionC> collectionList;

    public FileSystem(){
        collectionList=new HashMap<>();
    }

    public void addEntry(List<String> input){
        String fileName=input.get(0);
        int fileSize= Integer.parseInt(input.get(1));
        String collectionName=input.get(2);
        this.sizeProcessed+=fileSize;
        // avoid double counting by keeping an hashset of files.
        if(!collectionName.equals("")){
            if(!collectionList.containsKey(collectionName)){
                collectionList.put(collectionName,new CollectionC(fileName,fileSize,collectionName));
            }
            else{
                CollectionC collectionC=collectionList.get(collectionName);
                collectionC.addFile(fileName,fileSize);
            }
        }
        else{

        }
    }

    public boolean comp(Collection a,Collection b){
        return a.size()<b.size();
    }

    public List<CollectionC> getTopKCollections(){
        List<CollectionC> topKCollections=new ArrayList<>();
        for (String key : collectionList.keySet()) {
            topKCollections.add(collectionList.get(key));
        }
        topKCollections.sort((a, b) -> b.getSize() - a.getSize());
        return topKCollections;
    }

    public int getSizeProcessed(){
        return this.sizeProcessed;
    }

}
