#include <iostream>
#include <vector>
#include <unordered_map>
#include <cassert>
#include <string>

using namespace std;

class OrgNode {
public:
    string name;
    vector<OrgNode*> children;

    OrgNode(string name){
        this->name=name;
    }
};

// Function to find LCA of multiple targets
OrgNode* findLCA(OrgNode* root, const vector<OrgNode*>& targets) {
    if (!root) return nullptr;

    for (OrgNode* target : targets) {
        if (root == target) return root;
    }

    int count = 0;
    OrgNode* temp = nullptr;

    for (OrgNode* child : root->children) {
        OrgNode* res = findLCA(child, targets);
        if (res) {
            count++;
            if (!temp) temp = res;
        }
    }

    if (count >= 2) return root;
    return temp;
}

// ========== Unit Tests ==========

void runTests() {
    // Build org chart
    //           A
    //         /   \
    //       B       E
    //     /   \
    //    C     D
    //  /  \     \
    // E1  E2     E3

    OrgNode* A = new OrgNode("A");
    OrgNode* B = new OrgNode("B");
    OrgNode* E = new OrgNode("E");
    OrgNode* C = new OrgNode("C");
    OrgNode* D = new OrgNode("D");
    OrgNode* E1 = new OrgNode("E1");
    OrgNode* E2 = new OrgNode("E2");
    OrgNode* E3 = new OrgNode("E3");

    A->children = {B, E};
    B->children = {C, D};
    C->children = {E1, E2};
    D->children = {E3};

    unordered_map<string, OrgNode*> employeeToOrg = {
        {"emp1", E1},
        {"emp2", E2},
        {"emp3", E3}
    };

    // Test 1: LCA of emp1 and emp2 => C
    {
        OrgNode* lca = findLCA(A, {employeeToOrg["emp1"], employeeToOrg["emp2"]});
        assert(lca->name == "C");
        cout << "Test 1 Passed: LCA(emp1, emp2) = " << lca->name << endl;
    }

    // Test 2: LCA of emp2 and emp3 => B
    {
        OrgNode* lca = findLCA(A, {employeeToOrg["emp2"], employeeToOrg["emp3"]});
        assert(lca->name == "B");
        cout << "Test 2 Passed: LCA(emp2, emp3) = " << lca->name << endl;
    }

    // Test 3: LCA of emp1, emp2, emp3 => B
    {
        OrgNode* lca = findLCA(A, {employeeToOrg["emp1"], employeeToOrg["emp2"], employeeToOrg["emp3"]});
        assert(lca->name == "B");
        cout << "Test 3 Passed: LCA(emp1, emp2, emp3) = " << lca->name << endl;
    }

    // Test 4: LCA of emp1 and emp1 => E1 (self)
    {
        OrgNode* lca = findLCA(A, {employeeToOrg["emp1"], employeeToOrg["emp1"]});
        assert(lca->name == "E1");
        cout << "Test 4 Passed: LCA(emp1, emp1) = " << lca->name << endl;
    }

    // Test 5: LCA of emp3 => E3 (single employee)
    {
        OrgNode* lca = findLCA(A, {employeeToOrg["emp3"]});
        assert(lca->name == "E3");
        cout << "Test 5 Passed: LCA(emp3) = " << lca->name << endl;
    }
}

int main() {
    runTests();
    return 0;
}
