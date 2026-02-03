// Implement a system to track the popularity of content based on user interactions (thumbs up or thumbs down). Your task is to design an interface called ContentPopularity with the following methods:

// 1. increasePopularity(contentId: int) -> None: Increases the popularity of the specified content ID by one (representing a thumbs up).

// 2. decreasePopularity(contentId: int) -> None: Decreases the popularity of the specified content ID by one (representing a thumbs down). 

// 3. mostPopular() -> int: Returns the content ID with the highest popularity. If there are ties, return any one of them. -1 if no content.

// Approach 1-:
// Sorted doubly linked list based on popularity of the content.
// A->B->C->D->E
// A- least popular.
// E- most popular.

// unordered_map<contentID,Node*> mp1;
// struct Node{
//     Node* prev;
//     Node* next;
//     int contentId;
// }
// int maxFreq;
// unordered_map<contentID,freq> mp2;
// unordered_map<freq,set<contentids>> mp3;

// Function1 ->
// increasePopularity
// mp2,mp3, maxFreq
// if maxFreq updated

// else


// decreasePopularity
// mp2,mp3,maxFreq
// if maxFreq updated

// else


// Challenges - O(1) op for maintaining monotonic dequeue



// Approach 2 

// Doubly linked list of frequencies and their keys sorted by frequency.
// struct Node{
//     Node* prev;
//     Node* next;
//     int freq;
//     unordered_set<int> keys;
// }
// unordered_map<int,Node*> mp;
// Node* head;
// Node* tail;


// increasePopularity


class ContentPopularity {
public:
    virtual void increasePopularity(int contentId) = 0;
    virtual void decreasePopularity(int contentId) = 0;
    virtual int mostPopular() = 0;
    virtual ~ContentPopularity() = default;
};

class ContentPopularity {
public:
    virtual void increasePopularity(int contentId) = 0;
    virtual void decreasePopularity(int contentId) = 0;
    virtual int mostPopular() = 0;
    virtual ~ContentPopularity() = default;
};

class Node {
public:
    int freq;
    std::unordered_set<int> contentIds;
    Node* prev;
    Node* next;

    Node(int f) : freq(f), prev(nullptr), next(nullptr) {}
};

#include <iostream>
#include <unordered_map>
#include <unordered_set>
#include <climits>
#include <bits/stdc++.h>
using namespace std;

class ContentPopularityImpl : public ContentPopularity {
private:
    std::unordered_map<int, Node*> contentMap; // contentId -> Node*
    Node* head;
    Node* tail;

    Node* insertAfter(Node* node, int freq) {
        if (node->next->freq != freq) {
            Node* newNode = new Node(freq);
            newNode->next = node->next;
            newNode->prev = node;
            node->next->prev = newNode;
            node->next = newNode;
            return newNode;
        }
        return node->next;
    }

    Node* insertBefore(Node* node, int freq) {
        return insertAfter(node->prev, freq);
    }

    void remove(Node* node) {
        if (!node || node == head || node == tail) return;
        node->prev->next = node->next;
        node->next->prev = node->prev;
        delete node;
    }

public:
    ContentPopularityImpl() {
        head = new Node(INT_MIN); // dummy head with smallest freq
        tail = new Node(INT_MAX); // dummy tail with largest freq
        head->next = tail;
        tail->prev = head;
    }

    ~ContentPopularityImpl() {
        Node* curr = head;
        while (curr) {
            Node* next = curr->next;
            delete curr;
            curr = next;
        }
    }

    void increasePopularity(int contentId) override {
        if (contentMap.find(contentId) == contentMap.end()) {
            Node* nextNode = insertAfter(head, 1);
            nextNode->contentIds.insert(contentId);
            contentMap[contentId] = nextNode;
        } else {
            Node* curr = contentMap[contentId];
            curr->contentIds.erase(contentId);
            Node* nextNode = insertAfter(curr, curr->freq + 1);
            nextNode->contentIds.insert(contentId);
            contentMap[contentId] = nextNode;
            if (curr->contentIds.empty()) {
                remove(curr);
            }
        }
    }

    void decreasePopularity(int contentId) override {
        if (contentMap.find(contentId) == contentMap.end()) return;
        Node* curr = contentMap[contentId];
        curr->contentIds.erase(contentId);

        if (curr->freq == 1) {
            contentMap.erase(contentId);
        } else {
            Node* prevNode = insertBefore(curr, curr->freq - 1);
            prevNode->contentIds.insert(contentId);
            contentMap[contentId] = prevNode;
        }

        if (curr->contentIds.empty()) {
            remove(curr);
        }
    }

    int mostPopular() override {
        if (tail->prev == head) return -1;
        return *(tail->prev->contentIds.begin());
    }
};


// Extensions - 
// 1. 🔁 Top-K Most Popular Content
// Time: 10–15 min (can be coded or designed)
// Add:

// cpp
// Copy
// Edit
// vector<int> getTopKPopular(int k);
// 🧠 What you show:

// Use of a max-heap or TreeMap<int freq → Set<id>>

// Efficient K-element extraction

// Awareness of duplicate frequencies

// 2. 📉 Least Popular Content
// Time: 5 min (very low cost if DLL is used)
// Add:

// cpp
// Copy
// Edit
// int leastPopular();
// 🧠 What you show:

// You already maintain DLL sorted by frequency.

// Can return head->next key like AllOne.getMinKey()

// 3. 🧠 Undo Last Operation
// Time: 10–12 min (if coded), 5 min if discussed only
// Add:

// cpp
// Copy
// Edit
// void undo(); // Reverts last increase/decrease
// 🧠 What you show:

// Stack-based undo tracking

// Awareness of statefulness

// Interviewer might ask about edge cases (multiple undos, etc.)

// 4. ⏱️ Time-Windowed Popularity (Design-only)
// Time: 5–7 min (design discussion only)
// Add:

// cpp
// Copy
// Edit
// int mostPopularInLast(int T); // e.g., last 5 minutes
// 🧠 What you show:

// Sliding window using deque

// Timestamp-based eviction

// Popularity refresh


// Alternative approaches -

// . Flat Array-Based Counting (Only for small ID range)
// If contentId is from a small range (like 0 to 1000):

// Use an array freq[contentId] to store counts

// Track a running maxCount and maxContentId

// Pros:

// O(1) operations

// No pointer complexity

// Cons:

// Doesn't scale to millions of dynamic content IDs

// Hard to handle ties or get top-K efficiently