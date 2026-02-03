import javax.xml.crypto.Data;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        System.out.println("Hello, World!");
        Database db=new Database();
        db.createCollection("users");
        //db.createCollection("users");
        // Insert a document
        Map<String, Object> user1 = Map.of(
                "id", "u1",
                "name", "Alice",
                "age", 30,
                "address", Map.of("city", "Bangalore", "zip", "560001")
        );
       int docID = db.insert("users", user1);
        Map<String, Object> user2 = Map.of(
                "id", "u2",
                "name", "Bob",
                "age", 40,
                "address", Map.of("city", "Bangalore", "zip", "560002")
        );
        db.insert("users",user2);
        Map<String,Object> doc = db.find("users","name","Alice");
        for(Map.Entry<String,Object> entry : doc.entrySet()){
          System.out.println(entry.getKey() + " : " + entry.getValue());
        }

//        Query by nested field
        db.find("users", "address.city", "Bangalore"); // returns user1
//
//        // Update a field
//        db.update("users", "id", "u1", Map.of("age", 31));
//
//        // Delete
        db.delete("users", "id", "u1");
    }
}