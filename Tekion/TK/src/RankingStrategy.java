import java.util.ArrayList;
import java.util.HashMap;

public interface RankingStrategy {

    public ArrayList<String> evaluateRank(HashMap<String,ArrayList<String>> inputMap, ArrayList<String> inputArr, int n);

}
