https://leetcode.com/discuss/post/5366542/all-leetcode-articles-on-coding-patterns-1uhy/

def binary_search(array) -> int:
    def condition(value) -> bool:
        pass

    left, right = min(search_space), max(search_space) # could be [0, n], [1, n] etc. Depends on problem
    while left < right:
        mid = left + (right - left) // 2
        if condition(mid):
            right = mid
        else:
            left = mid + 1
    return left
    
Here’s a focused list of **DSA problems related to *greedy*, *searching* (including binary search & its variants), and *sorting*** that have been reported in **PhonePe mid-level (SDE) interview rounds**. I pulled them from sources like GeeksforGeeks "PhonePe Interview Questions" and candidate experiences.

---

### Greedy, Searching & Sorting Problems Cited for PhonePe Interviews

From the GeeksforGeeks curated list of PhonePe DSA problems (which candidates have reported getting):

* **Search in a Row Wise & Column Wise Sorted Matrix** – searching in sorted 2D matrix
* **Search in a Sorted 2D Matrix** (another variant)
* **Aggressive Cows** – classic binary search on answer for placing cows in stalls
* **Container With Most Water** – two-pointer greedy-based area maximization
* **Search in a Rotated Array** – variant of binary search on rotated sorted array
* **Chocolate Distribution Problem** – typically solved via sorting + sliding window greedy
* **Pairs with difference K** – sorting + two-pointer or hash table (searching pairs)
* **Kth Largest Element in a Stream** – can be done with heap (sorting-ish logic)

Also, from candidate interview retrospectives on Glassdoor and other forums:

* **Binary Search** problems in general (e.g., find peak in 2D, “peak element” search)
* **Overlapping Intervals** – often sorted by start time and merged or maximum non-overlapping
* **Heap / Priority Queue** problems – like scheduling or interval-related greedy tasks
* **Peak Element in 2D Matrix** – binary-search-like exploration
* **Pancake Sorting** – sorting via specific operations

---

### Categorized Summary

#### Searching (Binary Search & Variants)

* Search in RowWise & ColWise Sorted Matrix
* Search in Sorted 2D Matrix
* Search in Rotated Array
* Peak Element (2D matrix variant)
* Aggressive Cows (binary search over the answer, placement problem)

#### Greedy / Sorting-Driven

* Container With Most Water (two-pointer greedy)
* Chocolate Distribution Problem (sorting + sliding window)
* Overlapping Intervals (sort + merge logic)
* Pancake Sorting (sorting via flips)

#### Heap / Priority Queue (Sorting-adjacent)

* Kth Largest Element in a Stream (min-heap maintenance)
* Various scheduling or top-k problems via heap

---

### Why These Matter

These problems test your ability to:

* Recognize when binary search applies (either on problem input or search over answer space)
* Use sorting to enable greedy or two-pointer strategies
* Use heaps/priorities to manage dynamic top-k or interval-based logic
* Handle multidimensional search efficiently (e.g., row/column constraints)

---

### Recommended Preparation Actions

1. **Practice these topics deeply**: LeetCode, GFG, or similar platforms have these tags.
2. **Identify patterns**: e.g. “binary search → rotated array”, “two-pointer → container with most water”.
3. **Write quick summaries**: Algorithm, time complexity, trade-offs, edge cases.
4. **Mock problem resolution**: Try implementing them within 30–45 minutes, with clear reasoning.
5. **Think aloud**: Interviewers appreciate if you verbalize why you choose sorting, binary search, heap, etc.

---

Let me know if you’d like:

* Links to practice problems
* Python or C++ templates for these patterns
* Help practicing any specific problem—I can walk you through one!
