import java.util.*;

public class Ballot {
    List<String> candidates;
    public Ballot(String a,String b,String c){
        this.candidates=new ArrayList<>();
        candidates.add(a);
        candidates.add(b);
        candidates.add(c);
    }
    public Ballot(String a,String b){
        this.candidates=new ArrayList<>();
        candidates.add(a);
        candidates.add(b);
    }
    public Ballot(String a){
        this.candidates=new ArrayList<>();
        candidates.add(a);
    }

    public List<String> getCandidates(){
        return this.candidates;
    }
}
