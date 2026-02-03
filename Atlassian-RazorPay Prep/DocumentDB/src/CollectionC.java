import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class CollectionC {
    private String name;
    private Map<Integer,Document> documents;
    private final Map<String, Index> indexes = new HashMap<>();

    public CollectionC(String name){
        this.name=name;
        documents=new ConcurrentHashMap<>();
    }

    public int insertDocument(Map<String,Object> documentContent){
        Document document = new Document(documentContent);
        this.documents.put(document.getHashCode(),document);
        return document.getHashCode();
    }

    public Map<Integer,Document> getDocuments(){
        return this.documents;
    }

    public void removeDocument(Document document){
        this.documents.remove(document.getHashCode());
    }

    public void createIndex(String field) {
        indexes.put(field, new Index(field));
        // Build index for existing documents
        for (Map.Entry<Integer, Document> entry : documents.entrySet()) {
            Object value = getFieldValue(entry.getValue().getContent(), field);
            if (value != null) {
                indexes.get(field).add(value, entry.getKey());
            }
        }
    }

    // Helper to get nested field value
    private Object getFieldValue(Map<String, Object> doc, String field) {
        String[] path = field.split("\\.");
        Object current = doc;
        for (String p : path) {
            if (!(current instanceof Map)) return null;
            Map<?, ?> map = (Map<?, ?>) current;
            if (!map.containsKey(p)) return null;
            current = map.get(p);
        }
        return current;
    }
    public void insert(int docId, Document doc) {
        documents.put(docId, doc);
        for (Index index : indexes.values()) {
            Object value = getFieldValue(doc.getContent(), index.getField());
            if (value != null) {
                index.add(value, docId);
            }
        }
    }
    public void delete(int docId) {
        Document doc = documents.remove(docId);
        if (doc != null) {
            for (Index index : indexes.values()) {
                Object value = getFieldValue(doc.getContent(), index.getField());
                if (value != null) {
                    index.remove(value, docId);
                }
            }
        }
    }
    public Index getIndex(String field) {
        return indexes.get(field);
    }
}
