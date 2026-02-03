import java.util.ArrayList;
import java.util.HashMap;

public class RecommendationEngine {
    RankingStrategy rankingStrategy;
    Cache cache;

    public RecommendationEngine(RankingStrategy strategy){
        this.setRankingStrategy(strategy);
        cache=new Cache();
    }

    public void setRankingStrategy(RankingStrategy rankingStrategy) {
        this.rankingStrategy = rankingStrategy;
    }

    public ArrayList<String> evaluateRank(HashMap<String, ArrayList<String>> inputMap, ArrayList<String> inputArr, int n){
        if(cache.contains(inputMap, inputArr,n)){
            return cache.get(inputMap, inputArr,n);
        }
        ArrayList<String> ans=this.rankingStrategy.evaluateRank(inputMap, inputArr,n);
        this.cache.put(inputMap, inputArr, n, ans);
        return ans;
    }
}
