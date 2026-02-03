/******************************************************************************

                              Online C++ Compiler.
               Code, Compile, Run and Debug C++ program online.
Write your code in this editor and press "Run" button to compile and execute it.

*******************************************************************************/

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

class Court{
    public:
        int id;
        int numBookingsSinceMaintainence;
        Court(int courtID,int num){
            this->id=courtID;
            this->numBookingsSinceMaintainence=num;
        }
};

bool comp(Interval a,Interval b){
    return a.endTime<b.endTime;
}
#define PII pair<Court,int>

struct compPQ{
    bool operator()(PII a,PII b){
        return a.second>b.second;
    }
};

struct compMP{
    bool operator()(Court a,Court b){
        return a.id<b.id;
    }
};
int numberOfBookingsForMaint=2;
int bufferTime=3;
map<Court,vector<Interval>,compMP> assignCourt(vector<Interval> intervals){
    sort(intervals.begin(),intervals.end(),comp);
    priority_queue<PII,vector<PII>,compPQ> minHeap;
    map<Court,vector<Interval>,compMP> courtAssignment;
    int courtId=0;
    for(int index=0;index<intervals.size();index++){
        Interval interval = intervals[index];
        if(!minHeap.empty() && interval.startTime>=minHeap.top().second){
            PII pair=minHeap.top();
            minHeap.pop();
            Court court=pair.first;
            if(court.numBookingsSinceMaintainence>=numberOfBookingsForMaint){
                minHeap.push(make_pair(court,pair.second+bufferTime));
                court.numBookingsSinceMaintainence=0;
                index--;
            }
            else{
                court.numBookingsSinceMaintainence++;
                courtAssignment[court].push_back(interval);
                minHeap.push(make_pair(court,interval.endTime));
            }
        }
        else{
            courtId++;
            Court court(courtId,1);
            courtAssignment[court].push_back(interval);
            minHeap.push(make_pair(court,interval.endTime));
        }
    }
    return courtAssignment;
}

int main()
{
    std::cout<<"Hello World"<<endl;
    // vector<Interval> intervals;
    // intervals.push_back(Interval(1,4));
    // intervals.push_back(Interval(4,5));
    // intervals.push_back(Interval(2,4));
    vector<Interval> intervals;
    intervals.push_back(Interval(1,4));
    intervals.push_back(Interval(4,7));
    intervals.push_back(Interval(7,10));
    intervals.push_back(Interval(10,13));
    map<Court,vector<Interval>,compMP> courtList=assignCourt(intervals);
    for(auto it: courtList){
        cout<<it.first.id<<"->";
        for(auto iter:it.second)
            cout<<iter.startTime<<" "<<iter.endTime<<" ";
        cout<<endl;
    }
    return 0;
}