# Smart Last-Mile Delivery & Dispatch Management System

**Project Proposal**  
**(Module: Programming Data Structures and Algorithms - I)**  
Higher National Diploma in Software Engineering (HDSE)  
Batch: 2026.2F

**Submitted by:**  
- [Member 1 Name] – [Student ID]  
- [Member 2 Name] – [Student ID]  
- [Member 3 Name] – [Student ID] *(if applicable)*  
- [Member 4 Name] – [Student ID] *(if applicable)*  

**School of Computing & Engineering**  
**National Institute of Business Management (NIBM)**

---

## Introduction
The **Smart Last-Mile Delivery & Dispatch Management System** is an interactive web-based application designed to manage parcel intake, courier dispatching, and delivery route optimization using core data structures and algorithms. It models a real-world local logistics and courier hub (similar to express parcel and e-commerce delivery services) to streamline operations from warehouse intake to final customer drop-off.

## Problem Statement
Local courier and e-commerce delivery businesses frequently struggle with inefficient route planning, unorganized parcel queues, delayed express/perishable deliveries, slow manual order lookups, and rigid handling of sudden roadblocks or dispatch cancellations. Without algorithmic optimization, riders travel longer distances, fuel and time costs increase, and urgent orders miss their delivery deadlines.

## Objectives
- Register, track, and manage incoming parcel orders efficiently.
- Organize standard parcel intake using a FIFO waiting queue and maintain delivery history with linked structures.
- Prioritize urgent, perishable, and VIP deliveries using priority scheduling.
- Search and sort parcel manifests rapidly by tracking ID, weight, distance, or deadline.
- Calculate the shortest delivery path across a city road network and handle roadblocks/detours.
- Support safe dispatch cancellation and undo/rollback operations.
- Analyze and display the time and space complexity (Big-O) of all implemented algorithms for educational and operational transparency.

## Proposed Solution
Develop a modern, user-friendly **Web Application (React / TypeScript or Python + Web UI)** powered by custom-implemented **Graphs, Priority Queues (Heaps), Queues, Stacks, Linked Lists, Hash Tables, and Tries**, alongside **6+ core algorithms**:
1. **Dijkstra’s Shortest Path Algorithm** – Finds the shortest/fastest route between the hub and delivery destinations on a weighted road graph.
2. **Breadth-First Search (BFS)** – Verifies zone reachability and finds minimum-hop routes on unweighted connections.
3. **Merge Sort** – Performs stable sorting of parcel manifests by delivery deadline and priority tier.
4. **Quick Sort** – Rapidly sorts delivery records by distance or parcel weight.
5. **Binary Search** – Enables fast $O(\log n)$ lookup on sorted parcel manifests alongside $O(1)$ Hash Table tracking.
6. **Greedy Nearest-Neighbor Multi-Stop Routing** – Sequences multiple parcel drop-offs for a single rider to minimize total travel distance.

## Two Proposed New Functionalities
1. **Dynamic Multi-Stop Route Optimizer & Detour Rerouting:** Automatically sequences multiple deliveries for a rider using Dijkstra’s algorithm and a Greedy Nearest-Neighbor heuristic, with real-time rerouting when a road segment is marked as blocked or congested.
2. **Smart Express Priority Dispatch & Undo Rollback:** Uses a Priority Queue (Min-Heap) to automatically prioritize express and perishable parcels while preventing starvation of standard orders, paired with a Stack-based (LIFO) Dispatch Undo feature to instantly revert accidental assignments or cancellations.

## Expected Outcome
A fully functional, visually intuitive application that solves real-world last-mile delivery challenges while demonstrating the practical implementation and Big-O complexity analysis of multiple data structures and algorithms.
