import javax.xml.crypto.Data;
import java.util.*;
import java.util.Collection;
import java.util.concurrent.ConcurrentHashMap;

public class Database {
    private Map<String,CollectionC> collectionMap;
    private QueryEngine queryEngine;
    public Database(){
        this.collectionMap = new ConcurrentHashMap<>();
        this.queryEngine = new QueryEngine();
    }

    public CollectionC createCollection(String collectionName){
        if(collectionMap.containsKey(collectionName)){
            throw new CustomException("Collection with this name already exists");
        }
        CollectionC collection= new CollectionC(collectionName);
        collection.createIndex("id");
        this.collectionMap.put(collectionName,collection);
        System.out.println("Collection created: " + collectionName);
        return collection;
    }

    public int insert(String collectionName,Map<String,Object> document){
        CollectionC collection=collectionMap.get(collectionName);
        if(collection==null){
            throw new CustomException("Collection not found");
        }
        int documentId=collection.insertDocument(document);
        System.out.println("Document with id: " + documentId + " inserted successfully in the collection: " + collectionName);
        return documentId;
    }

//    public Document fetchDocById(int id){
//
//    }
//    public void removeDocById(int id){
//
//    }

    public Map<String,Object> find(String collectionName, String field, String value){
        CollectionC collection=collectionMap.get(collectionName);
        if(collection==null){
            throw new CustomException("Collection not found");
        }
        Document document= this.queryEngine.executeQuery(collection,field,value);
        if(document==null){
            throw new CustomException("No documents found");
        }
        return document.getContent();
    }

    public void delete(String collectionName, String field, String value){
        if(!this.collectionMap.containsKey(collectionName)){
            throw new CustomException("Collection does not exist");
        }
        CollectionC collection=this.collectionMap.get(collectionName);
        Document document=this.queryEngine.executeQuery(collection,field,value);
        collection.removeDocument(document);
        System.out.println("Document deleted");
    }

    /**
     * Finds a document within a collection and updates its fields.
     *
     * @param collectionName The name of the collection to search in.
     * @param field          The field to query on (e.g., "id" or "user.name").
     * @param value          The value of the field to match.
     * @param newValues      A map of field-value pairs to add or overwrite in the document.
     */
    public void update(String collectionName, String field, String value, Map<String, Object> newValues) {
        CollectionC collection = collectionMap.get(collectionName);
        if (collection == null) {
            System.out.println("Update failed: Collection '" + collectionName + "' not found.");
            return;
        }

        // Use the query engine to find the document to update.
        Document documentToUpdate = queryEngine.executeQuery(collection, field, value);

        if (documentToUpdate != null) {
            // Document found, so get its content map.
            Map<String, Object> content = documentToUpdate.getContent();

            // Merge the new values into the document's content.
            // putAll will add new keys and overwrite existing ones.
            content.putAll(newValues);

            System.out.println("Successfully updated document where " + field + " = " + value);
        } else {
            System.out.println("Update failed: No document found where " + field + " = " + value);
        }
    }

}
