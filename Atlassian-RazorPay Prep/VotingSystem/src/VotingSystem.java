import java.util.*;

public class VotingSystem {
    int winningPoints;
    String winner;
    public VotingSystem(){
        winningPoints=10;
    }

    List<String> getResults(List<Ballot> ballots){
        List<String> candidates=new ArrayList<>();
        Map<String,Integer> voteMap = new HashMap<>();
        for(int i=0;i<ballots.size();i++){
            List<String> ballotCandidates=ballots.get(i).getCandidates();
            for(int j=0;j<ballotCandidates.size();j++){
                if(j==0){
                    voteMap.put(ballotCandidates.get(j),3);
                }
                if(j==1){
                    voteMap.put(ballotCandidates.get(j),2);
                }
                if(j==2){
                    voteMap.put(ballotCandidates.get(j),1);
                }
            }
        }
        candidates=new ArrayList<>(voteMap.keySet());
        candidates.sort((String a,String b)->{
            int cmp = Integer.compare(voteMap.get(b), voteMap.get(a));
            return (cmp != 0) ? cmp : a.compareTo(b);
        });
        winner=candidates.get(0);
        return candidates;
    }
}
