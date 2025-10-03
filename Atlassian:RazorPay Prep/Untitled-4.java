#include <bits/stdc++.h>
using namespace std;

class Contentpopularity {
public:
    virtual void increasePopularity(int contentId) = 0;
    virtual void decreasePopularity(int contentId) = 0;
    virtual int mostPopular() = 0;
};

class Node{
public:
    int freq;
    unordered_set<int> contentIds;
    Node* prev;
    Node* next;
    Node(int freq,int contentId){
        this->freq=freq;
        this->set.add(contentId);
    }

};

class ContentPopularityImpl : public Contentpopularity {
public:
    ContentPopularityImpl(){

    }
private: 
    unordered_map<int,Node*> keyMap;
    Node* head;
    Node* tail;

}