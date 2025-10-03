hl
Famous Microcontroller based question asked previously.

We are using third party api for aggregation of statistics for sports events.What could be done to minimixe impact 
of outages of third party api on the application?
Answer - avoid cascading failures by handling failures gracefully.
Background aggregation jobs for fallback mechanism.


what Metrics to predict cost to scale system related to video sharing platform for 1 min videos.
Answer - no of daily active users and no of videos uploaded per day to estimate storage requirements.
size of videos as well for storage.
no. of followers to estimate stream traffic.


Reduce load and cost on server system for game based app. 
Ans - store data related to media in local storage and sync with server when online.
Caching,CDN, offload to clients,microservice architecture and auto-scaling,
reduce payload size(protobuf/gRPC),websockets, redis etc.

Recipe,ingredients,kitchen, cook related system-NFR on top of that.


Tip: 
Mention faulty tolerance scenario on most answers- 
Like scale by increasing instances.Use load balancer and consistent hashing.
Perform health checks/heartbeats at regular intervals and remove faulty server periodically.
Use auto scaling worker pools based on some cloud platform like GKE for efficient usage of infra.

monitor the infra utilisation and use only as much required.
use cloud to reduce the cost.

2 are easy, 2 are tricky and 1 is medium.
i guess expected to complete 3 System design and 1.5 programming question.

/*
We are building a word processor and we would like to implement a "word-wrap" functionality.

Given a list of words followed by a maximum number of characters in a line, return a collection of strings where each string element represents a line that contains as many words as possible, with the words in each line being concatenated with a single '-' (representing a space, but easier to see for testing). The length of each string must not exceed the maximum character length per line.

Your function should take in the maximum characters per line and return a data structure representing all lines in the indicated max length.

Examples:

words1 = [ "The", "day", "began", "as", "still", "as", "the",
          "night", "abruptly", "lighted", "with", "brilliant",
          "flame" ]

wrapLines(words1, 13) "wrap words1 to line length 13" =>

  [ "The-day-began",
    "as-still-as",
    "the-night",
    "abruptly",
    "lighted-with",
    "brilliant",
    "flame" ]




wrapLines(words1, 12) "wrap words1 to line length 12" =>

  [ "The-day",
    "began-as",
    "still-as-the",
    "night",
    "abruptly",
    "lighted-with",
    "brilliant",
    "flame" ]    


wrapLines(words1, 20) "wrap words1 to line length 20" =>

  [ "The-day-began-as",
    "still-as-the-night",
    "abruptly-lighted",
    "with-brilliant-flame" ]

words2 = [ "Hello" ]

wrapLines(words2, 5) "wrap words2 to line length 5" =>

  [ "Hello" ]


wrapLines(words2, 30) "wrap words2 to line length 30" =>

  [ "Hello" ]  

words3 = [ "Hello", "Hello" ]

wrapLines(words3, 5) "wrap words3 to line length 5" =>

  [ "Hello",
  "Hello" ]

words4 = ["Well", "Hello", "world" ]

wrapLines(words4, 5) "wrap words4 to line length 5" =>

  [ "Well",
  "Hello",
  "world" ]

words5 = ["Hello", "HelloWorld", "Hello", "Hello"]

wrapLines(words5, 20) "wrap words 5 to line length 20 =>

  [ "Hello-HelloWorld",
    "Hello-Hello" ]


words6 = [ "a", "b", "c", "d" ]
wrapLines(words6, 20) "wrap words 6 to line length 20 =>

  [ "a-b-c-d" ]

wrapLines(words6, 4) "wrap words 6 to line length 4 =>

  [ "a-b",
    "c-d" ]

wrapLines(words6, 1) "wrap words 6 to line length 1 =>

  [ "a",
    "b",
    "c",
    "d" ]

All Test Cases:
          words,  max line length
wrapLines(words1, 13)
wrapLines(words1, 12)
wrapLines(words1, 20)
wrapLines(words2, 5)
wrapLines(words2, 30)
wrapLines(words3, 5)
wrapLines(words4, 5)
wrapLines(words5, 20)
wrapLines(words6, 20)
wrapLines(words6, 4)
wrapLines(words6, 1)

n = number of words OR total characters
*/

#include <iostream>
#include <string>
#include <vector>
#include <algorithm>
#include<bits/stdc++.h>
using namespace std;

// words1 = [ "The", "day", "began", "as", "still", "as", "the",
//           "night", "abruptly", "lighted", "with", "brilliant",
//           "flame" ]

// wrapLines(words1, 13) "wrap words1 to line length 13" =>

//   [ "The-day-began",
//     "as-still-as",
//     "the-night",
//     "abruptly",
//     "lighted-with",
//     "brilliant",
//     "flame" ]


// wrapLines(words1, 12) "wrap words1 to line length 12" =>

//   [ "The-day",
//     "began-as",
//     "still-as-the",
//     "night",
//     "abruptly",
//     "lighted-with",
//     "brilliant",
//     "flame" ]    


vector<string> wrapLines(vector<string> words,int length){
    vector<string> ans;
    string str=words[0];
    int index=1;
    while(index<words.size()){
      if(!str.empty()){
          if(str.size()+1+words[index].size()<=length){
          str+="-";
          str+=words[index];
          index++;
        }
      }
      else{
          if(words[index].size()<=length){
          str=words[index];
          index++;
        }
      }
      if(str.size()>=length){
        ans.push_back(str);
        str="";
      }
    }
      
      //cout<<index<<"|000|"<<words[index]<<"|000|"<<str<<endl;
  return ans;
}



void print(vector<string> output){
  for(auto it:output){
    cout<<it<<endl;
  }
}

int main() {
  vector<string> words1 = {"The","day","began","as","still","as","the","night","abruptly","lighted","with","brilliant","flame"};
  vector<string> words2 = {"Hello"};
  vector<string> words3 = {"Hello", "Hello"};
  vector<string> words4 = {"Well", "Hello", "world"};
  vector<string> words5 = {"Hello", "HelloWorld", "Hello", "Hello"};
  vector<string> words6 = {"a", "b", "c", "d"};
  vector<string> output1= wrapLines(words1,12);
  print(output1);
  return 0;
}

// wrapLines(words1, 13)
// wrapLines(words1, 12)
// wrapLines(words1, 20)
// wrapLines(words2, 5)
// wrapLines(words2, 30)
// wrapLines(words3, 5)
// wrapLines(words4, 5)
// wrapLines(words5, 20)
// wrapLines(words6, 20)
// wrapLines(words6, 4)
// wrapLines(words6, 1)


/*

You are planning out a trek across a snowy mountain. On the mountain it snows in the morning, the snow melts with the sun in the afternoon, and in the evening you can attempt a crossing.

* Snow piles up at each location, making that location higher.
* If it has not snowed at a particular location for 2 days, the snow there starts melting on the afternoon of the second day, at a rate of one unit per day.
* You can climb up and down one level while moving to the next position.
* The player needs to cross the mountain with the least amount of climbing possible.
* The crossing attempts are limited to the days in the forecast because the weather is unpredictable later.

Write a function that, given the base altitude of locations on the mountain and a list of snow forecasts for each day, calculates and returns the best day to perform the crossing as well as the number of climbs needed on that day.

For example, given the initial altitudes: [0,1,2,1]

           3                    
  altitude 2     -
           1   -   -      Side view of the mountain
           0 -        
             0 1 2 3
             position

And the snow forecast for each morning:

 [[1,0,1,0],   # On day zero, one unit of snow will fall on positions 0 and 2.

  [0,0,0,0],   # On day one, it will not snow.
  
  [1,1,0,2]]   # On day two, two units of snow will fall on position 3, and one unit on positions 0 and 1.

This is the resulting mountain profile each evening, the player is represented by the letter P:

            Day 0            Day 1            Day 2    
                                                 
                                           starts melting            
                                                 ↓         
          3     *                          3 P     *    
altitude  2 P   -          no new snow     2 * * - *
          1 * -   -                        1 * -   -   
          0 -              no melting      0 -   
            0 1 2 3                          0 1 2 3
    
            position                        position  


//vector<int> position.


numDays;


vector<vector<int>> positiononEachDay;



unordered_map<peak,pair<day,snow>>> peak;

compute(noofjUnps,day);



In the example above:
At the end of day 0, the mountain cannot be crossed. The steps are too high to climb.
At the end of day 1, there are no changes, still no crossing.
At the end of day 2, the mountain can be crossed by climbing once. Notice that in position 2, one unit of snow melted. 

In case it's not possible to cross on any of the days, the function should return Null or [-1,-1].

Expected results:

best_day_to_cross(altitudes_1, snow_1) -> [2, 1] at the end of day two, only one climb is required
best_day_to_cross(altitudes_2, snow_2) -> [0, 0] day zero is the best day to cross
best_day_to_cross(altitudes_3, snow_3) -> [2, 0] zero climbs are required at the end of day two
best_day_to_cross(altitudes_4, snow_4) -> [-1,-1] no viable days, the steps are always too high
best_day_to_cross(altitudes_5, snow_5) -> [5, 1] melting can continue over a few days
best_day_to_cross(altitudes_6, snow_6) -> [0, 4] it requires 4 climbs

Complexity variables: 

A - number of altitude positions
D - number of days in the forecast



*/

#include <iostream>
#include <string>
#include <vector>
#include <algorithm>
#include<bits/stdc++.h>

using namespace std;

bool isObstacle(int index,vector<int> obstacles){
  for(auto it:obstacles){
    if(it==index)
      return true;
  }
  return false;
}

bool isPossible(vector<int> obstacles,string s){
  int dir=0;
  int pointer=0;
  for(char ch:s){
    if(ch=='R'){
      pointer+=1;
      dir=1;
    }
    if(ch=='L'){
      pointer-=1;
      dir=-1;
    }
    if(ch=='J'){
      if(dir==1){
        pointer+=2;
      }
      if(dir==-1){
        pointer-=2;
      }
    }
    //cout<<pointer<<endl;
    if(pointer==10)
      return true;
    if(isObstacle(pointer,obstacles)){
      return false;
    }
  }
  return false;
}




int main() {
   vector<int> altitudes_1 = {0, 1, 2, 1};
    vector<vector<int>> snow_1 = {
      {1, 0, 1, 0},
      {0, 0, 0, 0},
      {1, 1, 0, 2}
    };

    vector<int> altitudes_2 = {0, 0, 0, 0};
    vector<vector<int>> snow_2 = {
      {2, 2, 2, 2},
      {1, 0, 0, 0},
      {1, 0, 0, 0}
    };

    vector<int> altitudes_3 = {0, 0, 0, 1};
    vector<vector<int>> snow_3 = {
      {0, 0, 2, 0},
      {1, 1, 0, 0},
      {0, 0, 0, 0},
      {1, 1, 1, 0}
    };

    vector<int> altitudes_4 = {0, 1, 2, 0};
    vector<vector<int>> snow_4 = {
      {1, 0, 0, 0},
      {0, 1, 0, 0}
    };

    vector<int> altitudes_5 = {0, 0, 0};
    vector<vector<int>> snow_5 = {
      {5, 5, 0},
      {0, 0, 0},
      {0, 0, 0},
      {0, 0, 0},
      {0, 0, 0},
      {0, 0, 0}
    };

    vector<int> altitudes_6 = {0, 0, 0, 0, 0};
    vector<vector<int>> snow_6 = {
      {2, 1, 2, 1, 2}
    };
  return 0;
}
// 101100 10010100
// level(obstacles_1, instructions_1) # True
// level(obstacles_1, instructions_2) # False
// level(obstacles_1, instructions_3) # True
// level(obstacles_1, instructions_4) # True
// level(obstacles_1, instructions_5) # False
// level(obstacles_1, instructions_6) # False
// level(obstacles_1, instructions_7) # True
// level(obstacles_1, instructions_8) # False
// level(obstacles_1, instructions_9) # False
// level(obstacles_1, instructions_10) # True
// level(obstacles_2, instructions_11) # False
// level(obstacles_2, instructions_12) # True
// level(obstacles_2, instructions_13) # False
// level(obstacles_3, instructions_9)  # False