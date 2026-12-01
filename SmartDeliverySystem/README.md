# Smart Last-Mile Delivery & Dispatch Management System

**Module:** Programming Data Structures and Algorithms - I (PDSA-I)  
**Programme:** Higher National Diploma in Software Engineering (HDSE) — NIBM  

## Overview
A Java Swing desktop application (NetBeans Ant Project) that solves real-world last-mile courier dispatch and route optimization problems using custom-implemented Data Structures and 7+ Algorithms.

## Implemented Data Structures & Algorithms
| Component | Implementation | Time Complexity |
|---|---|---|
| **Shortest Path** | Dijkstra's Algorithm (`CityGraph` + `MinHeapPriorityQueue`) | `O((V + E) log V)` |
| **Minimum-Hop Path** | Breadth-First Search (`CustomQueue`) | `O(V + E)` |
| **Multi-Stop Optimizer** | Greedy Nearest-Neighbor + Dijkstra | `O(k^2 (V + E) log V)` |
| **Sorting (Stable)** | Merge Sort (by Priority, Deadline, Weight, Distance) | `O(n log n)` |
| **Sorting (In-Place)** | Quick Sort | `O(n log n)` avg |
| **Searching** | Binary Search (`O(log n)`) + `CustomHashMap` (`O(1)`) | `O(log n)` / `O(1)` |
| **Priority Dispatch** | Custom Binary Min-Heap with aging fairness | `O(log n)` |
| **Dispatch Undo / History** | `CustomStack` (LIFO) + `CustomLinkedList` | `O(1)` |

## How to Run
1. **In NetBeans:** `File -> Open Project...` and select the `SmartDeliverySystem` folder, then press **Run (F6)**.
2. **From Terminal:**
   ```powershell
   cd SmartDeliverySystem
   java -cp build\classes smartdelivery.Main
   ```
