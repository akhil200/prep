// Design a system to register routes and support wildcard path matching.

// Examples:****
// AddRoute("/a/b/c", "value1")
// getRoute("/a/*/b") // value1

// AddRoute("/a", "test");
// getRoute("/a") //. test

// Improved Design:

// Used a Trie-based structure to support wildcards
// Implemented logic to resolve * in any segment
// Discussed performance and scalability for large route sets

import java.util.*;

class TrieNode {
    Map<String, TrieNode> children = new HashMap<>();
    String value = null;
}

public class RouteTrie {
    private final TrieNode root = new TrieNode();

    public void addRoute(String path, String value) {
        String[] segments = path.split("/");
        TrieNode node = root;
        for (String seg : segments) {
            if (seg.isEmpty()) continue;
            node = node.children.computeIfAbsent(seg, k -> new TrieNode());
        }
        node.value = value;
    }

    public String getRoute(String path) {
        String[] segments = path.split("/");
        return getRouteHelper(root, segments, 0);
    }

    private String getRouteHelper(TrieNode node, String[] segments, int idx) {
        if (node == null) return null;
        if (idx == segments.length) return node.value;

        String seg = segments[idx];
        // Try exact match
        if (node.children.containsKey(seg)) {
            String res = getRouteHelper(node.children.get(seg), segments, idx + 1);
            if (res != null) return res;
        }
        // Try wildcard match
        if (node.children.containsKey("*")) {
            String res = getRouteHelper(node.children.get("*"), segments, idx + 1);
            if (res != null) return res;
        }
        return null;
    }

    // Example usage
    public static void main(String[] args) {
        RouteTrie trie = new RouteTrie();
        trie.addRoute("/a/b/c", "value1");
        trie.addRoute("/a", "test");

        System.out.println(trie.getRoute("/a/b/c"));    // value1
        System.out.println(trie.getRoute("/a"));        // test
        System.out.println(trie.getRoute("/a/*/c"));    // null (no such route)
        trie.addRoute("/a/*/b", "wildcard");
        System.out.println(trie.getRoute("/a/x/b"));    // wildcard
    }
}

// #include <iostream>
// #include <unordered_map>
// #include <vector>
// #include <sstream>
// using namespace std;

// struct TrieNode {
//     unordered_map<string, TrieNode*> children;
//     string value;
//     TrieNode() : value("") {}
// };

// class RouteTrie {
//     TrieNode* root;
// public:
//     RouteTrie() { root = new TrieNode(); }

//     void addRoute(const string& path, const string& value) {
//         vector<string> segments = split(path, '/');
//         TrieNode* node = root;
//         for (const string& seg : segments) {
//             if (seg.empty()) continue;
//             if (!node->children.count(seg))
//                 node->children[seg] = new TrieNode();
//             node = node->children[seg];
//         }
//         node->value = value;
//     }

//     string getRoute(const string& path) {
//         vector<string> segments = split(path, '/');
//         return getRouteHelper(root, segments, 0);
//     }

// private:
//     vector<string> split(const string& s, char delim) {
//         vector<string> elems;
//         stringstream ss(s);
//         string item;
//         while (getline(ss, item, delim)) {
//             elems.push_back(item);
//         }
//         return elems;
//     }

//     string getRouteHelper(TrieNode* node, const vector<string>& segments, int idx) {
//         if (!node) return "";
//         if (idx == segments.size()) return node->value;

//         string seg = segments[idx];
//         // Try exact match
//         if (node->children.count(seg)) {
//             string res = getRouteHelper(node->children[seg], segments, idx + 1);
//             if (!res.empty()) return res;
//         }
//         // Try wildcard match
//         if (node->children.count("*")) {
//             string res = getRouteHelper(node->children["*"], segments, idx + 1);
//             if (!res.empty()) return res;
//         }
//         return "";
//     }
// };

// int main() {
//     RouteTrie trie;
//     trie.addRoute("/a/b/c", "value1");
//     trie.addRoute("/a", "test");
//     trie.addRoute("/a/*/b", "wildcard");

//     cout << trie.getRoute("/a/b/c") << endl;    // value1
//     cout << trie.getRoute("/a") << endl;        // test
//     cout << trie.getRoute("/a/x/b") << endl;    // wildcard
//     cout << trie.getRoute("/a/b/b") << endl;    // wildcard
//     cout << trie.getRoute("/a/b/d") << endl;    // (empty)
//     return 0;
// }