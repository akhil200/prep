import java.util.*;
//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {

    public static ArrayList<String> evaluate(HashMap<String,ArrayList<String>> inputMap,ArrayList<String> inputArr,int n){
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

    public static void main(String[] args) {
        //TIP Press <shortcut actionId="ShowIntentionActions"/> with your caret at the highlighted text
        // to see how IntelliJ IDEA suggests fixing it.
        System.out.println("Hello and welcome!");
        RecommendationEngine recommendationEngine = new RecommendationEngine(new FrequencyBasedRanking());
        testCase1(recommendationEngine);
        testCase2(recommendationEngine);
        testCase2(recommendationEngine);
    }

    public static void testCase1(RecommendationEngine recommendationEngine){
        HashMap<String,ArrayList<String>> mp = new HashMap<>();
        ArrayList<String> arr=new ArrayList<>();
        arr.add("A");arr.add("B");

        ArrayList<String> arr1=new ArrayList<>();
        arr1.add("B");arr1.add("C");
        mp.put("A",arr1);
        ArrayList<String> arr2=new ArrayList<>();
        arr2.add("A");arr2.add("C");arr2.add("D");
        mp.put("B",arr2);
        ArrayList<String> arr3=new ArrayList<>();
        arr3.add("A");arr3.add("B");
        mp.put("C",arr3);
        ArrayList<String> arr4=new ArrayList<>();
        arr4.add("B");
        mp.put("D",arr4);
        ArrayList<String> arr5=new ArrayList<>();
        arr5.add("F");
        mp.put("E",arr5);
        ArrayList<String> arr6=new ArrayList<>();
        arr6.add("E");
        mp.put("F",arr6);

        ArrayList<String> ans=recommendationEngine.evaluateRank(mp,arr,3);

        for(String str:ans){
            System.out.println(str);
        }
        System.out.println("TestCase execution complete");
    }

    public static void testCase2(RecommendationEngine recommendationEngine){
        HashMap<String,ArrayList<String>> mp = new HashMap<>();
        ArrayList<String> arr=new ArrayList<>();
        arr.add("A");arr.add("B");

        ArrayList<String> arr1=new ArrayList<>();
        arr1.add("B");arr1.add("C");
        mp.put("A",arr1);
        ArrayList<String> arr2=new ArrayList<>();
        arr2.add("E");arr2.add("F");arr2.add("A");
        mp.put("B",arr2);
        ArrayList<String> arr3=new ArrayList<>();
        arr3.add("A");arr3.add("B");
        mp.put("C",arr3);
        ArrayList<String> arr4=new ArrayList<>();
        arr4.add("B");
        mp.put("D",arr4);
        ArrayList<String> arr5=new ArrayList<>();
        arr5.add("F");
        mp.put("E",arr5);
        ArrayList<String> arr6=new ArrayList<>();
        arr6.add("E");
        mp.put("F",arr6);

        ArrayList<String> ans=recommendationEngine.evaluateRank(mp,arr,3);

        for(String str:ans){
            System.out.println(str);
        }
        System.out.println("TestCase execution complete");
    }

}