#include <bits/stdc++.h>
using namespace std;

class Ballot {
public:
    vector<string> candidates;
    Ballot(initializer_list<string> list) : candidates(list) {}
    const vector<string>& getCandidates() const {
        return candidates;
    }
};

struct CandidateMeta {
    string name;
    int totalPoints;
    int reachTime;
    vector<int> preferenceCount;

    CandidateMeta(string name, int points, int time, vector<int> prefs)
        : name(name), totalPoints(points), reachTime(time), preferenceCount(prefs) {}
};

class Compare {
    int tieBreaker;
public:
    Compare(int strategy) : tieBreaker(strategy) {}

    bool operator()(const CandidateMeta& a, const CandidateMeta& b) {
        if (a.totalPoints != b.totalPoints)
            return a.totalPoints < b.totalPoints;  // Max-heap

        if (tieBreaker == 1) {
            if (a.reachTime != b.reachTime)
                return a.reachTime > b.reachTime;
        } else if (tieBreaker == 2) {
            for (int i = 0; i < 3; ++i) {
                if (a.preferenceCount[i] != b.preferenceCount[i])
                    return a.preferenceCount[i] < b.preferenceCount[i];
            }
        }

        return a.name > b.name; // Lexicographical order
    }
};

class VotingSystem {
    int winningPoints;
    int tieBreaker;

public:
    string winner;

    VotingSystem(int winPoints = 10, int strategy = 1) {
        winningPoints = winPoints;
        tieBreaker = strategy;
    }

    vector<string> getResults(const vector<Ballot>& ballots) {
        unordered_map<string, int> points;
        unordered_map<string, int> reachTime;
        unordered_map<string, vector<int>> preferenceVotes;

        for (int i = 0; i < ballots.size(); ++i) {
            const auto& candList = ballots[i].getCandidates();
            for (int j = 0; j < candList.size(); ++j) {
                int score = (j == 0) ? 3 : (j == 1) ? 2 : 1;
                string name = candList[j];

                points[name] += score;

                if (!preferenceVotes.count(name))
                    preferenceVotes[name] = vector<int>(3, 0);
                preferenceVotes[name][j]++;

                if (points[name] >= winningPoints && !reachTime.count(name))
                    reachTime[name] = i;
            }
        }

        // Push into priority queue
        priority_queue<CandidateMeta, vector<CandidateMeta>, Compare> pq(Compare(tieBreaker));
        for (const auto& entry : points) {
            string name = entry.first;
            int p = entry.second;
            int rt = reachTime.count(name) ? reachTime[name] : INT_MAX;
            vector<int> pc = preferenceVotes[name];

            pq.push(CandidateMeta(name, p, rt, pc));
        }

        vector<string> result;
        while (!pq.empty()) {
            result.push_back(pq.top().name);
            pq.pop();
        }

        if (!result.empty())
            winner = result[0];

        return result;
    }
};

int main() {
    vector<Ballot> ballots = {
        Ballot({"Alice", "Bob", "Charlie"}),
        Ballot({"Bob", "Charlie"}),
        Ballot({"Charlie", "Alice", "Bob"}),
        Ballot({"Alice"}),
        Ballot({"Bob", "Alice"}),
        Ballot({"Charlie"})
    };

    for (int strategy = 1; strategy <= 2; ++strategy) {
        cout << "\n--- Strategy " << strategy << " ---\n";
        VotingSystem vs(10, strategy);
        vector<string> result = vs.getResults(ballots);

        cout << "Sorted Candidates:\n";
        for (const string& name : result)
            cout << name << " ";
        cout << "\nWinner: " << vs.winner << "\n";
    }

    return 0;
}
