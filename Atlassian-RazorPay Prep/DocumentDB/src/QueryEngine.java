import javax.print.Doc;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

public class QueryEngine {

    public QueryEngine(){

    }

    public Document executeQuery(CollectionC collection, String field,String value){
        Index index = collection.getIndex(field);
        if (index != null) {
            Set<Integer> docIds = index.get(value);
            for (Integer docId : docIds) {
                return collection.getDocuments().get(docId); // Return first match
            }
            return null;
        }
        if(field.contains(".")){
            return executeQueryNested(collection,field,value);
        }
        else{
            return executeQueryNormal(collection,field,value);
        }
    }

    public Document executeQueryNormal(CollectionC collection, String field,String value){
        for (Map.Entry<Integer, Document> entry : collection.getDocuments().entrySet()) {
            System.out.println(entry.getKey() + " -> " + entry.getValue());
            Document document = entry.getValue();
            Map<String, Object> content = document.getContent();
            if (content.containsKey(field)) {
                Object fieldValue = content.get(field);
                if (fieldValue.equals(value)) {
                    return document;
                }
            }
        }
        return null;
    }

    public Document executeQueryNested(CollectionC collection, String field, String value) {
        String[] path = field.split("\\.");
        for (Map.Entry<Integer, Document> entry : collection.getDocuments().entrySet()) {
            Map<String, Object> content = entry.getValue().getContent();
            Object current = content;
            for (int i = 0; i < path.length; i++) {
                if (!(current instanceof Map)) {
                    current = null;
                    break;
                }
                Map<?, ?> map = (Map<?, ?>) current;
                if (!map.containsKey(path[i])) {
                    current = null;
                    break;
                }
                current = map.get(path[i]);
            }
            if (current != null && current.equals(value)) {
                return entry.getValue();
            }
        }
        return null;
    }

}
