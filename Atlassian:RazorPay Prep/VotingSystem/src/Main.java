import java.util.*;

public class Main {
    public static void main(String[] args) {
        System.out.println("Hello, World!");
        VotingSystem votingSystem = new VotingSystem();
        List<Ballot> ballotList = new ArrayList<>();
        ballotList.add(new Ballot("Alice","Bob","Meg"));
        ballotList.add(new Ballot("Bob","Meg","Alice"));
        ballotList.add(new Ballot("Alice"));
        ballotList.add(new Ballot("Alice","Bob"));
        ballotList.add(new Ballot("Alex","Dan","Sine"));
        ballotList.add(new Ballot("Alex","Sine","Dan"));
        ballotList.add(new Ballot("Alex","Alice","Bob"));
        ballotList.add(new Ballot("Alex","Meg","Bob"));
        ballotList.add(new Ballot("Alex","Meg","Alice"));
        List<String> candidates = votingSystem.getResults(ballotList);
        for(int index=0;index<candidates.size();index++)
            System.out.println(candidates.get(index));
    }
}