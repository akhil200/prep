DPE 
caching, language frameworks - raptor and kraken, 

TDP architecture.

quality gate checks like oss scan, ft pass rate, coverage threshold,active deployment, keymaker validation,sq validation before production relerase of a component.

capture,store and display execution metadata and summary results which acts as a source of truth for gating criteria while production deployments.

Listeners - capture test execution metadata like status,count,failure reason,execution time,correlation id,ci details, gitdetails,execution parameters, flakiness score etc.

publisher apis are called for tdp microservices where done the cataloging and massaging of the data.
(microservice based architecture)
data persisted into GCP datastore.
queried by ui and release checklist.

manifest, summary , rundetails etc.

publisher/query service.
rdconsumer daemon.
abortexecution daemon
analytics microservice.
coverage daemon.

async flows via pubsub like code coverage.
logging is done to stackdriver and monitoring is done on datadog.

Jaws architecture

backend component for synthetic data generation, 
,,,
Projects-:

#1.Analytics microservices
#2. Archival
#3.api integration and caching
#4.features like integration with ict data and jacoco coverage.

hackathon 
small examples like
migration of cron jobs to gke schedulers - impact
testrail binary,junior standup story.

theme - deadline,conflict, tricky situation.

Example 1-:
Details of analytics microservices-:
Page 98 

metrics
top 5 longest running test cases.
top 5 failed test cases.
top 5 failure reasons.
trends of pass rate and coverage for the component.

Result/Impact -
leaders could track heath of the component releases,
developers could identify bottlenecks in testing phase faster like idenitfying the most time consuming and flaky test cases and work on them accordingly.
led to foundation of smart test case selector.

Story - Situation/Task.
300 components were having unreasonably higher times for their release cycles
and testing phase was the main bottleneck - it was taking 80% of the release time.
so leaders wanted to know the reason and fix that.


began the analysis of the task.
possibilities like infra reasons etc were ruled out in the initial analysis.
customer syncs to understand their pain point.
observed a gap - system was displaying all the other metadata of the executions but execution time was missing.
so the initial task was to capture the execution time and display it to the users.
slowly the task was enhanced with analytics based features as well to include the metrics as well.
top 5 longest running test cases.
top 5 failed test cases.
top 5 failure reasons.
trends of pass rate and coverage for the component.
trends of test execution status and execution time.
tests that frequently failed and frequently got skipped.



flakiness score of testcase

Action - technical workflow
requirement gathering and fine tuning,planning, designing and implementation.
release and then monitoring the feature.

datastore  - daemon scanning every 1 hour and putting the aggregated result into bq.
analytics api pulling data from bigquery and supporting tdp ui.
bq tables also power the powerbi dashboards.


Impact/result - already covered.

learnings - feel about the developing a sevice end to end..
challenges - coming up with the criterias/requirement gathering , knowledge gap wrt powerbi, finalising the metrics, coming up with the design.



Example 2-:
APi integration and most common user request.

exposes endpoint for functionality like below
depends on domain services.

abstracts the implementation logic for users they dont have to bother about workflows and domain integrations.

end users are paypal developers.

user creation 
adding financial instruments like banks and cards,
kyc details, compliance details - ...
documents like tax forms - ...
disputes and case managements - ...
different type of transactions and payment services.

downloading files from containers.
database connections.
financial reports for different types of customers.
world ready 
different types of accounts.



jaws cache.

3M user creation calls/day.
caching the top 500 frequently requested user data.

latency decrease for user api endpoint from 4s to 3s.


coverage flow
run level coverage.
execution happens in container. 
raptor app generates jacoco.exec file in container.
on execution completion,publish api are called to persist the execution metadata.
so a request is triggered in coverage daemon wrt jacoco coverage.
daemon - fetches the file from container.
sends it to jacoco microservice for parsing and persistence in nfs mount for human readable format - csv.
get the result stats and persists coverage metrics in datastore.

manifest level coverage.
fetch the runids associated with a manifest.
fetch the jacoco file for those runids from NFS mounts.
calls jacoco ms api for merging those jacoco files and get the coverage stats for merged file and stats are persisted and returned to the user.

inclusion and exclusion functionality.

requirement gathering,

designing the logic for microservices.

#include <bits/stdc++.h>

using namespace std;

string ltrim(const string &);
string rtrim(const string &);


/*

Example
xample 1

inputStr = "I love to play football and basketball."

tagList = ["football", "basketball"]

Output: "I love to play <b>football</b> and <b>basketball</b>."

 

Example 2

inputStr = "I enjoy reading books about science and history."

tagList = ["books", "science", "history", "sports"]

Output: "I enjoy reading <b>books</b> about <b>science</b> and <b>history</b>."

 

Example 3

inputStr = "The quick brown fox jumps over the lazy dog. The fox was clever."

tagList = ["quick", "fox", "lazy dog"]

Output: "The <b>quick</b> brown <b>fox</b> jumps over the <b>lazy dog</b>. The <b>fox</b> was clever."

 

Example 4 (Overlapping tags):

 

inputStr = "I love to play football and basketball."

tagList = ["play football", "football and"]

Output: "I love to <b>play football and</b> basketball."



 * Complete the 'Embolden' function below.
 *
 * The function is expected to return a STRING.
 * The function accepts following parameters:
 *  1. STRING inputStr
 *  2. STRING_ARRAY tagList
 */

bool comp(vector<int> a,vector<int> b){
    return a[0]<b[0];
}

vector<vector<int>> mergeIntervals(vector<vector<int>> intervals){
    vector<vector<int>> output;
    sort(intervals.begin(),intervals.end(),comp);
    output.push_back(intervals[0]);
    for(int index=1;index<intervals.size();index++){
        vector<int> prev=output[output.size()-1];
        if(intervals[index][0]<prev[1]){
            output.pop_back();
            prev[1]=max(prev[1],intervals[index][1]);
            output.push_back(prev);
        }
        else{
            output.push_back(intervals[index]);
        }
    }
    return output;
}

vector<int> getInterval(string inputStr,string s){
    vector<int> output;
    for(int index=0;index<inputStr.size()-s.size();index++){
        if(inputStr.substr(index,s.size())==s && (inputStr[index+s.size()]==" " || inputStr[index+s.size()=="."]){
            output.push_back(index);
            output.push_back(index+s.size());
        }
    }
    return output;
}

string Embolden(string inputStr, vector<string> tagList) {
    vector<vector<int>> intervals;
    for(int index=0;index<tagList.size();index++){
        string s =tagList[index];
        vector<int> interval = getInterval(inputStr,s);
        intervals.push_back(interval);
    }
    intervals = mergeIntervals(intervals);
    
}


int main()
{
    ofstream fout(getenv("OUTPUT_PATH"));

    string inputStr;
    getline(cin, inputStr);

    string tagList_count_temp;
    getline(cin, tagList_count_temp);

    int tagList_count = stoi(ltrim(rtrim(tagList_count_temp)));

    vector<string> tagList(tagList_count);

    for (int i = 0; i < tagList_count; i++) {
        string tagList_item;
        getline(cin, tagList_item);

        tagList[i] = tagList_item;
    }

    string result = Embolden(inputStr, tagList);

    fout << result << "\n";

    fout.close();

    return 0;
}

string ltrim(const string &str) {
    string s(str);

    s.erase(
        s.begin(),
        find_if(s.begin(), s.end(), not1(ptr_fun<int, int>(isspace)))
    );

    return s;
}

string rtrim(const string &str) {
    string s(str);

    s.erase(
        find_if(s.rbegin(), s.rend(), not1(ptr_fun<int, int>(isspace))).base(),
        s.end()
    );

    return s;
}