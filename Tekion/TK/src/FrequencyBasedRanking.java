import java.util.*;

public class FrequencyBasedRanking implements RankingStrategy {

    public ArrayList<String> evaluateRank(HashMap<String,ArrayList<String>> inputMap, ArrayList<String> inputArr, int n){
        ArrayList<String> ans = new ArrayList<>();
        HashMap<String,Integer> freqMap= new HashMap<>();
        ArrayList element;
        for(String str:inputArr){
            if(!inputMap.containsKey(str))continue;
            element = inputMap.get(str);
            for(Object st:element){
                freqMap.put((String) st, freqMap.getOrDefault(st, 0) + 1);
            }
        }
        for(String str:inputArr){
            freqMap.remove(str);
        }
        List<Map.Entry<String, Integer>> entryList = new ArrayList<>(freqMap.entrySet());
        Collections.sort(entryList, new Comparator<Map.Entry<String, Integer>>() {
            @Override
            public int compare(Map.Entry<String, Integer> entry1, Map.Entry<String, Integer> entry2) {
                int frequencyComparison = entry2.getValue().compareTo(entry1.getValue());
                if (frequencyComparison != 0) {
                    return frequencyComparison;
                }
                return entry1.getKey().compareTo(entry2.getKey());
            }
        });
        for (Map.Entry<String, Integer> entry : entryList) {
            //System.out.println(entry.getKey() + ": " + entry.getValue());
            ans.add(entry.getKey());
            n--;
            if(n==0)
                break;
        }
        return ans;
    }

}
