import java.util.*;

public class Document {
    int id;
    private Map<String,Object> content;
    public Document(Map<String,Object> content){
        this.content=content;
    }

    public int getHashCode() {
        return Objects.hash(content);
    }

    public  Map<String,Object> getContent(){
        return this.content;
    }
}
