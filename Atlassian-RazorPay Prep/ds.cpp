/******************************************************************************

                              Online C++ Compiler.
               Code, Compile, Run and Debug C++ program online.
Write your code in this editor and press "Run" button to compile and execute it.

*******************************************************************************/

// You are provided with a list of jobs, where each job has a specific deadline and profit.
//The goal is to schedule these jobs such that the total profit is maximized. 
//Each job requires exactly one unit of time and only one job can be scheduled at any given time.

// Explanation:
// Schedule the jobs by maximizing the total profit, ensuring that each job is completed before its respective deadline.
//Jobs can only be scheduled at integer times starting from 1.

//The first line of the input contains an integer ‘T’ representing the number of test cases. Each test case begins with an integer ‘N’ denoting the number of jobs. The next ‘N’ lines contain two space-separated integers: deadline[i] and profit[i] for the i-th job.

//For each test case, output the maximum profit achievable by scheduling the jobs optimally. Each result should be printed on a new line.

// A - sort by profit and assign to last deadline value.

// Structurally Unique Binary Trees of Dragon Balls
// Goku has ‘N’ Dragon Balls, where each Dragon Ball is unique. The ith Dragon Ball has ‘i’ stars on it, meaning the first Dragon Ball has 1 star, the second has 2 stars, and so on.

// Gohan needs to arrange these ‘N’ Dragon Balls in a binary tree format, ensuring the following conditions are met:

// The left subtree of any Dragon Ball ‘D’ should only have Dragon Balls with fewer stars than ‘D’.
// The right subtree of any Dragon Ball ‘D’ should only have Dragon Balls with more stars than ‘D’.
// Objective:
// Determine how many structurally unique binary trees can be constructed following the conditions provided. Return the count of these trees modulo 109 + 7.

//A - (2n)! / (n! * (n + 1)!)
// for (int i = 1; i <= n; ++i) {
//         for (int j = 0; j < i; ++j) {
//             dp[i] = (dp[i] + (dp[j] * dp[i - 1 - j]) % MOD) % MOD;
//         }
//     }

// Interval allocation 


// Court Assignment (Interval Allocation)
// Input: [[1, 4], [4, 5], [2, 4]]
// Goal: Assign each interval to a court such that no overlapping intervals are on the same court. We have infine number of courts 

// Expected Output:
// {
//     1: [[1, 4], [4, 5]],
//     2: [[2, 4]]
// }


#include <iostream>
#include<bits/stdc++.h>
using namespace std;

class Interval {
 public:
     int startTime, endTime;
     Interval(int start, int end) {
         this->startTime = start;
         this->endTime = end;
     }
};

bool comp(Interval a,Interval b){
    return a.endTime<b.endTime;
}
unordered_map<int,vector<Interval>> assignCourt(vector<Interval> intervals){
    unordered_map<int,vector<Interval>> courtList;
    sort(intervals.begin(),intervals.end(),comp);
    int court=1;
    vector<Interval> vec={intervals[0]};
    courtList.insert({court,vec});
    Interval prev=intervals[0];
    for(int index=1;index<intervals.size();index++){
        Interval curr=intervals[index];
        prev=intervals[index-1];
        if(!curr.endTime<prev.startTime){
            //overlapping
            courtList[++court].push_back(curr);
        }
        else{
            courtList[court].push_back(curr);
        }
    }
    return courtList;
}

int maxProfit(vector<int> deadLine,vector<int> profitList){
    int profit=0;
    
    return profit;
}

int main()
{
    std::cout<<"Hello World";
    vector<Interval> intervals;
    intervals.push_back(Interval(1,4));
    intervals.push_back(Interval(4,5));
    intervals.push_back(Interval(2,4));
    unordered_map<int,vector<Interval>> courtList=assignCourt(intervals);
    for(auto it: courtList){
        cout<<it.first<<"->";
        for(auto iter:it.second)
            cout<<iter.startTime<<" "<<iter.endTime;
        cout<<endl;
    }
    return 0;
}