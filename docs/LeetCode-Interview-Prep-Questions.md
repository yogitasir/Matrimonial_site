# LeetCode Interview Prep — Most Asked Questions

**Document Type:** Interview Preparation — Coding Practice  
**Audience:** Java Developer / Spring Boot / Fresher–2 Years Roles  
**Version:** 1.0  
**Date:** August 2026  

---

## Table of Contents

1. [Overview](#overview)
2. [Tier 1 — Must Do First (Top 15)](#tier-1--must-do-first-top-15)
3. [Tier 2 — Very Common in Indian IT Interviews](#tier-2--very-common-in-indian-it-interviews)
4. [Tier 3 — Medium (Extra Time)](#tier-3--medium-extra-time)
5. [Patterns to Master](#patterns-to-master)
6. [4-Day Crash Plan](#4-day-crash-plan)
7. [How Interviewers Usually Ask](#how-interviewers-usually-ask)
8. [Java Solution Template](#java-solution-template)
9. [What to Skip (For Now)](#what-to-skip-for-now)
10. [Free Practice Resources](#free-practice-resources)

---

## Overview

For **Java / Spring Boot / fresher–2 years** roles, interviewers usually stick to **Easy + a few Medium** problems. This list covers about **40 problems** that map to the most common interview patterns.

**Recommendation:** Solve all problems in **Java** since your interviews will likely use Java.

---

## Tier 1 — Must Do First (Top 15)

Do these before anything else.

| # | Problem | LeetCode # | Pattern | Difficulty |
|---|---------|------------|---------|------------|
| 1 | Two Sum | [1](https://leetcode.com/problems/two-sum/) | HashMap | Easy |
| 2 | Valid Anagram | [242](https://leetcode.com/problems/valid-anagram/) | HashMap / counting | Easy |
| 3 | Best Time to Buy and Sell Stock | [121](https://leetcode.com/problems/best-time-to-buy-and-sell-stock/) | Array / greedy | Easy |
| 4 | Contains Duplicate | [217](https://leetcode.com/problems/contains-duplicate/) | HashSet | Easy |
| 5 | Valid Palindrome | [125](https://leetcode.com/problems/valid-palindrome/) | Two pointers | Easy |
| 6 | Reverse String | [344](https://leetcode.com/problems/reverse-string/) | Two pointers | Easy |
| 7 | Merge Sorted Array | [88](https://leetcode.com/problems/merge-sorted-array/) | Two pointers | Easy |
| 8 | Remove Duplicates from Sorted Array | [26](https://leetcode.com/problems/remove-duplicates-from-sorted-array/) | Two pointers | Easy |
| 9 | Maximum Subarray | [53](https://leetcode.com/problems/maximum-subarray/) | Kadane / DP intro | Medium |
| 10 | Climbing Stairs | [70](https://leetcode.com/problems/climbing-stairs/) | Basic DP | Easy |
| 11 | Reverse Linked List | [206](https://leetcode.com/problems/reverse-linked-list/) | Linked list | Easy |
| 12 | Merge Two Sorted Lists | [21](https://leetcode.com/problems/merge-two-sorted-lists/) | Linked list | Easy |
| 13 | Valid Parentheses | [20](https://leetcode.com/problems/valid-parentheses/) | Stack | Easy |
| 14 | Binary Search | [704](https://leetcode.com/problems/binary-search/) | Binary search | Easy |
| 15 | Fizz Buzz | [412](https://leetcode.com/problems/fizz-buzz/) | Basics / loops | Easy |

---

## Tier 2 — Very Common in Indian IT Interviews

| # | Problem | LeetCode # | Pattern | Difficulty |
|---|---------|------------|---------|------------|
| 16 | Move Zeroes | [283](https://leetcode.com/problems/move-zeroes/) | Two pointers | Easy |
| 17 | Plus One | [66](https://leetcode.com/problems/plus-one/) | Array | Easy |
| 18 | Single Number | [136](https://leetcode.com/problems/single-number/) | XOR / bit | Easy |
| 19 | Majority Element | [169](https://leetcode.com/problems/majority-element/) | HashMap / Boyer-Moore | Easy |
| 20 | Intersection of Two Arrays II | [350](https://leetcode.com/problems/intersection-of-two-arrays-ii/) | HashMap | Easy |
| 21 | Longest Common Prefix | [14](https://leetcode.com/problems/longest-common-prefix/) | String | Easy |
| 22 | Roman to Integer | [13](https://leetcode.com/problems/roman-to-integer/) | String | Easy |
| 23 | Palindrome Number | [9](https://leetcode.com/problems/palindrome-number/) | Math | Easy |
| 24 | Remove Element | [27](https://leetcode.com/problems/remove-element/) | Two pointers | Easy |
| 25 | Search Insert Position | [35](https://leetcode.com/problems/search-insert-position/) | Binary search | Easy |
| 26 | Linked List Cycle | [141](https://leetcode.com/problems/linked-list-cycle/) | Floyd's algorithm | Easy |
| 27 | Middle of the Linked List | [876](https://leetcode.com/problems/middle-of-the-linked-list/) | Linked list | Easy |
| 28 | Min Stack | [155](https://leetcode.com/problems/min-stack/) | Stack design | Medium |
| 29 | Implement Queue using Stacks | [232](https://leetcode.com/problems/implement-queue-using-stacks/) | Stack / Queue | Easy |
| 30 | First Bad Version | [278](https://leetcode.com/problems/first-bad-version/) | Binary search | Easy |

---

## Tier 3 — Medium (Extra Time)

| # | Problem | LeetCode # | Pattern | Difficulty |
|---|---------|------------|---------|------------|
| 31 | 3Sum | [15](https://leetcode.com/problems/3sum/) | Two pointers | Medium |
| 32 | Group Anagrams | [49](https://leetcode.com/problems/group-anagrams/) | HashMap | Medium |
| 33 | Product of Array Except Self | [238](https://leetcode.com/problems/product-of-array-except-self/) | Array | Medium |
| 34 | Longest Substring Without Repeating Characters | [3](https://leetcode.com/problems/longest-substring-without-repeating-characters/) | Sliding window | Medium |
| 35 | Container With Most Water | [11](https://leetcode.com/problems/container-with-most-water/) | Two pointers | Medium |
| 36 | Add Two Numbers | [2](https://leetcode.com/problems/add-two-numbers/) | Linked list | Medium |
| 37 | Remove Nth Node From End of List | [19](https://leetcode.com/problems/remove-nth-node-from-end-of-list/) | Linked list | Medium |
| 38 | Number of Islands | [200](https://leetcode.com/problems/number-of-islands/) | DFS / BFS | Medium |
| 39 | House Robber | [198](https://leetcode.com/problems/house-robber/) | DP | Medium |
| 40 | Coin Change | [322](https://leetcode.com/problems/coin-change/) | DP | Medium |

---

## Patterns to Master

| Pattern | How Many to Solve | Example Problems |
|---------|-------------------|------------------|
| **HashMap / HashSet** | 5–6 | Two Sum, Valid Anagram, Group Anagrams |
| **Two pointers** | 4–5 | Valid Palindrome, Merge Sorted Array, 3Sum |
| **Sliding window** | 2–3 | Longest Substring Without Repeating Characters |
| **Binary search** | 3–4 | Binary Search, Search Insert Position, First Bad Version |
| **Stack** | 2–3 | Valid Parentheses, Min Stack |
| **Linked list** | 4–5 | Reverse Linked List, Merge Two Sorted Lists, Linked List Cycle |
| **Basic DP** | 2–3 | Climbing Stairs, House Robber, Maximum Subarray |
| **BFS / DFS** | 1–2 | Number of Islands |

---

## 4-Day Crash Plan

Use this if your interview is within a week.

| Day | Focus | Problems |
|-----|--------|----------|
| **Day 1** | Arrays + HashMap | Two Sum, Contains Duplicate, Best Time to Buy and Sell Stock, Valid Anagram |
| **Day 2** | Two pointers + Strings | Valid Palindrome, Merge Sorted Array, Longest Common Prefix, Reverse String |
| **Day 3** | Stack + Linked list | Valid Parentheses, Reverse Linked List, Merge Two Sorted Lists |
| **Day 4** | Binary search + DP intro | Binary Search, Climbing Stairs, Maximum Subarray — review all previous |

**Daily routine (2–3 hours):**
- 30 min — read problem + understand pattern
- 60 min — solve 2–3 problems without looking at solution
- 30 min — compare with editorial, note time/space complexity
- 30 min — re-solve one problem from memory

---

## How Interviewers Usually Ask

| Experience Level | Typical Expectation |
|------------------|---------------------|
| **Fresher / 0–1 year** | 1 Easy problem (sometimes 2 Easy) |
| **1–2 years** | 1 Easy + 1 Medium, or 2 Medium |
| **Service companies** (TCS, Infosys, Wipro) | Often Easy — arrays, strings, basic logic |
| **Product startups** | Medium more common — HashMap, two pointers, sliding window |

### What interviewers look for

1. **Correct approach** — brute force first, then optimize
2. **Time / space complexity** — say `O(n)`, `O(n²)` clearly
3. **Clean Java code** — meaningful variable names, no unnecessary logic
4. **Think out loud** — explain before coding

### Sample complexity answers

| Problem | Time | Space |
|---------|------|-------|
| Two Sum | O(n) | O(n) |
| Valid Palindrome | O(n) | O(1) |
| Reverse Linked List | O(n) | O(1) |
| Binary Search | O(log n) | O(1) |
| Valid Parentheses | O(n) | O(n) |

---

## Java Solution Template

### Example: Two Sum

```java
class Solution {
    public int[] twoSum(int[] nums, int target) {
        Map<Integer, Integer> map = new HashMap<>();
        for (int i = 0; i < nums.length; i++) {
            int complement = target - nums[i];
            if (map.containsKey(complement)) {
                return new int[] { map.get(complement), i };
            }
            map.put(nums[i], i);
        }
        return new int[] {};
    }
}
```

**Approach:** Store each number and its index in a HashMap. For each element, check if `target - current` already exists.

**Time:** O(n) | **Space:** O(n)

---

### Example: Valid Palindrome

```java
class Solution {
    public boolean isPalindrome(String s) {
        int left = 0, right = s.length() - 1;
        while (left < right) {
            while (left < right && !Character.isLetterOrDigit(s.charAt(left))) left++;
            while (left < right && !Character.isLetterOrDigit(s.charAt(right))) right--;
            if (Character.toLowerCase(s.charAt(left)) != Character.toLowerCase(s.charAt(right))) {
                return false;
            }
            left++;
            right--;
        }
        return true;
    }
}
```

**Approach:** Two pointers from both ends, skip non-alphanumeric characters, compare lowercase.

**Time:** O(n) | **Space:** O(1)

---

### Example: Reverse Linked List

```java
class Solution {
    public ListNode reverseList(ListNode head) {
        ListNode prev = null;
        ListNode curr = head;
        while (curr != null) {
            ListNode next = curr.next;
            curr.next = prev;
            prev = curr;
            curr = next;
        }
        return prev;
    }
}
```

**Approach:** Iterate and reverse pointers one node at a time.

**Time:** O(n) | **Space:** O(1)

---

### Example: Valid Parentheses

```java
class Solution {
    public boolean isValid(String s) {
        Stack<Character> stack = new Stack<>();
        Map<Character, Character> map = Map.of(')', '(', '}', '{', ']', '[');
        for (char c : s.toCharArray()) {
            if (map.containsKey(c)) {
                if (stack.isEmpty() || stack.pop() != map.get(c)) return false;
            } else {
                stack.push(c);
            }
        }
        return stack.isEmpty();
    }
}
```

**Approach:** Push opening brackets; on closing bracket, check if stack top matches.

**Time:** O(n) | **Space:** O(n)

---

### Example: Best Time to Buy and Sell Stock

```java
class Solution {
    public int maxProfit(int[] prices) {
        int minPrice = Integer.MAX_VALUE;
        int maxProfit = 0;
        for (int price : prices) {
            minPrice = Math.min(minPrice, price);
            maxProfit = Math.max(maxProfit, price - minPrice);
        }
        return maxProfit;
    }
}
```

**Approach:** Track minimum price seen so far; update max profit at each day.

**Time:** O(n) | **Space:** O(1)

---

## What to Skip (For Now)

Focus on Tier 1 and Tier 2 first. Skip these until you have extra time:

- Hard problems
- Advanced graph (Dijkstra, topological sort)
- Hard DP (edit distance, regex matching)
- Segment trees, tries
- Bit manipulation beyond basics

---

## Free Practice Resources

| Resource | Link | Notes |
|----------|------|-------|
| LeetCode Top Interview 150 | [leetcode.com/studyplan/top-interview-150](https://leetcode.com/studyplan/top-interview-150/) | Curated interview set |
| LeetCode Top 100 Liked | [leetcode.com/studyplan/top-100-liked](https://leetcode.com/studyplan/top-100-liked/) | Most popular problems |
| NeetCode 150 | [neetcode.io/practice](https://neetcode.io/practice) | Grouped by pattern — very helpful |
| LeetCode Explore Cards | [leetcode.com/explore](https://leetcode.com/explore/) | Learn patterns step by step |

---

## Progress Tracker

Use this checklist to track your progress.

### Tier 1

- [ ] Two Sum
- [ ] Valid Anagram
- [ ] Best Time to Buy and Sell Stock
- [ ] Contains Duplicate
- [ ] Valid Palindrome
- [ ] Reverse String
- [ ] Merge Sorted Array
- [ ] Remove Duplicates from Sorted Array
- [ ] Maximum Subarray
- [ ] Climbing Stairs
- [ ] Reverse Linked List
- [ ] Merge Two Sorted Lists
- [ ] Valid Parentheses
- [ ] Binary Search
- [ ] Fizz Buzz

### Tier 2

- [ ] Move Zeroes
- [ ] Plus One
- [ ] Single Number
- [ ] Majority Element
- [ ] Intersection of Two Arrays II
- [ ] Longest Common Prefix
- [ ] Roman to Integer
- [ ] Palindrome Number
- [ ] Remove Element
- [ ] Search Insert Position
- [ ] Linked List Cycle
- [ ] Middle of the Linked List
- [ ] Min Stack
- [ ] Implement Queue using Stacks
- [ ] First Bad Version

### Tier 3

- [ ] 3Sum
- [ ] Group Anagrams
- [ ] Product of Array Except Self
- [ ] Longest Substring Without Repeating Characters
- [ ] Container With Most Water
- [ ] Add Two Numbers
- [ ] Remove Nth Node From End of List
- [ ] Number of Islands
- [ ] House Robber
- [ ] Coin Change

---

## Related Documentation

| Document | Description |
|----------|-------------|
| `Java-Full-Stack-Interview-Questions.md` | Project-based interview Q&A |
| `Eternal-Ties-Project-KT-Documentation.md` | Full project knowledge transfer |

---

**End of Document**

*LeetCode Interview Prep — Most Asked Questions v1.0*
