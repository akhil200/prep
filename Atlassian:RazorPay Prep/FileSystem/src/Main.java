import java.util.*;

public class Main {
    public static void main(String[] args) {
        System.out.println("Hello, World!");
//        file1.txt(size: 100)
//        file2.txt(size: 200) in collection "collection1"
//        file3.txt(size: 200) in collection "collection1"
//        file4.txt(size: 300) in collection "collection2"
//        file5.txt(size: 100)

    //    getSizeProcessed();
     //   getTopKCollections();

        FileSystem fileSystem=new FileSystem();
        List<List<String>> input=new ArrayList<>();
        List<String> input1= new ArrayList<>();
        input1.add("file1.txt");
        input1.add("100");
        input1.add("");
        input.add(input1);
        List<String> input2= new ArrayList<>();
        input2.add("file2.txt");
        input2.add("200");
        input2.add("collection1");
        input.add(input2);
        List<String> input3= new ArrayList<>();
        input3.add("file3.txt");
        input3.add("200");
        input3.add("collection1");
        input.add(input3);
        List<String> input4= new ArrayList<>();
        input4.add("file4.txt");
        input4.add("300");
        input4.add("collection2");
        input.add(input4);
        List<String> input5= new ArrayList<>();
        input5.add("file5.txt");
        input5.add("100");
        input5.add("");
        input.add(input5);
        for(int i=0;i<input.size();i++){
            fileSystem.addEntry(input.get(i));
        }
        System.out.println(fileSystem.getSizeProcessed());
        List<CollectionC>  collectionList= fileSystem.getTopKCollections();
        for(int index=0;index<collectionList.size();index++){
            System.out.println(collectionList.get(index).getName()+collectionList.get(index).getSize());
        }
    }
}