import java.util.*;

public class Cache {
    HashMap<CacheKey,ArrayList<String>> contents;

    public Cache(){
        contents=new HashMap<>();
    }

    boolean contains(HashMap<String,ArrayList<String>> inputMap, ArrayList<String> inputArr, int n){
        CacheKey key = new CacheKey(inputMap,  inputArr, n);
        if(contents.containsKey(key))
            return true;
        return false;
    }

    ArrayList<String> get(HashMap<String,ArrayList<String>> inputMap, ArrayList<String> inputArr, int n){
        System.out.println("Retrieving contents from cache");
        CacheKey key = new CacheKey(inputMap,  inputArr, n);
        if(contents.containsKey(key))
            return contents.get(key);
        else
            return null;
    }

    public void put(HashMap<String,ArrayList<String>> inputMap, ArrayList<String> inputArr, int n,ArrayList<String> output){
        System.out.println("Putting contents in cache");
        CacheKey key = new CacheKey(inputMap,  inputArr, n);
        contents.put(key,output);
    }

}
