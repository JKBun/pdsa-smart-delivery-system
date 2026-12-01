package smartdelivery.algo;

import smartdelivery.ds.CityGraph;
import smartdelivery.ds.CityGraph.CityNode;
import smartdelivery.ds.CityGraph.RoadEdge;
import smartdelivery.ds.CustomQueue;
import smartdelivery.ds.MinHeapPriorityQueue;
import smartdelivery.model.Parcel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Contains all core algorithms implemented from scratch:
 * 1. Dijkstra's Shortest Path
 * 2. Breadth-First Search (BFS) Minimum-Hop Path
 * 3. Greedy Nearest-Neighbor Multi-Stop Routing
 * 4. Merge Sort
 * 5. Quick Sort
 * 6. Binary Search
 */
public final class DeliveryAlgorithms {

    private DeliveryAlgorithms() {}

    public static class RouteResult {
        private final List<String> pathNodeIds;
        private final double totalDistanceKm;
        private final boolean reachable;
        private final AlgorithmMetrics metrics;

        public RouteResult(List<String> pathNodeIds, double totalDistanceKm,
                           boolean reachable, AlgorithmMetrics metrics) {
            this.pathNodeIds = pathNodeIds;
            this.totalDistanceKm = totalDistanceKm;
            this.reachable = reachable;
            this.metrics = metrics;
        }

        public List<String> getPathNodeIds() { return pathNodeIds; }
        public double getTotalDistanceKm() { return totalDistanceKm; }
        public boolean isReachable() { return reachable; }
        public AlgorithmMetrics getMetrics() { return metrics; }
    }

    public static class SortResult {
        private final List<Parcel> sortedList;
        private final AlgorithmMetrics metrics;

        public SortResult(List<Parcel> sortedList, AlgorithmMetrics metrics) {
            this.sortedList = sortedList;
            this.metrics = metrics;
        }

        public List<Parcel> getSortedList() { return sortedList; }
        public AlgorithmMetrics getMetrics() { return metrics; }
    }

    public static class SearchResult {
        private final Parcel foundParcel;
        private final int index;
        private final AlgorithmMetrics metrics;

        public SearchResult(Parcel foundParcel, int index, AlgorithmMetrics metrics) {
            this.foundParcel = foundParcel;
            this.index = index;
            this.metrics = metrics;
        }

        public Parcel getFoundParcel() { return foundParcel; }
        public int getIndex() { return index; }
        public AlgorithmMetrics getMetrics() { return metrics; }
    }

    // -------------------------------------------------------------------------
    // 1. DIJKSTRA'S SHORTEST PATH ALGORITHM
    // -------------------------------------------------------------------------
    private static class NodeDist {
        final String nodeId;
        final double dist;

        NodeDist(String nodeId, double dist) {
            this.nodeId = nodeId;
            this.dist = dist;
        }
    }

    public static RouteResult dijkstraShortestPath(CityGraph graph, String startId, String endId) {
        long startNs = System.nanoTime();
        Map<String, Double> dist = new HashMap<>();
        Map<String, String> prev = new HashMap<>();
        Set<String> visited = new HashSet<>();

        for (CityNode node : graph.getAllNodes()) {
            dist.put(node.getId(), Double.POSITIVE_INFINITY);
        }
        dist.put(startId, 0.0);

        MinHeapPriorityQueue<NodeDist> pq = new MinHeapPriorityQueue<>(
                Comparator.comparingDouble(nd -> nd.dist)
        );
        pq.insert(new NodeDist(startId, 0.0));

        int relaxations = 0;
        while (!pq.isEmpty()) {
            NodeDist curr = pq.extractMin();
            if (visited.contains(curr.nodeId)) continue;
            visited.add(curr.nodeId);

            if (curr.nodeId.equals(endId)) break;

            for (RoadEdge edge : graph.getNeighbors(curr.nodeId)) {
                if (edge.isBlocked()) continue;
                String neighbor = edge.getOtherNode(curr.nodeId);
                if (visited.contains(neighbor)) continue;

                relaxations++;
                double newDist = dist.get(curr.nodeId) + edge.getDistanceKm();
                if (newDist < dist.get(neighbor)) {
                    dist.put(neighbor, newDist);
                    prev.put(neighbor, curr.nodeId);
                    pq.insert(new NodeDist(neighbor, newDist));
                }
            }
        }

        List<String> path = reconstructPath(prev, startId, endId);
        boolean reachable = !path.isEmpty() && path.get(0).equals(startId);
        double totalKm = reachable ? dist.get(endId) : Double.POSITIVE_INFINITY;
        long elapsed = System.nanoTime() - startNs;

        AlgorithmMetrics metrics = new AlgorithmMetrics(
                "Dijkstra's Shortest Path",
                "O((V + E) log V)",
                "O(V + E)",
                relaxations,
                elapsed,
                reachable
                        ? String.format("%s -> %s in %.1f km (%d hops)", startId, endId, totalKm, path.size() - 1)
                        : String.format("%s -> %s unreachable (roadblocks)", startId, endId)
        );
        return new RouteResult(path, totalKm, reachable, metrics);
    }

    // -------------------------------------------------------------------------
    // 2. BREADTH-FIRST SEARCH (BFS) MINIMUM-HOP PATH
    // -------------------------------------------------------------------------
    public static RouteResult bfsMinimumHopPath(CityGraph graph, String startId, String endId) {
        long startNs = System.nanoTime();
        CustomQueue<String> queue = new CustomQueue<>();
        Set<String> visited = new HashSet<>();
        Map<String, String> prev = new HashMap<>();

        queue.enqueue(startId);
        visited.add(startId);

        int steps = 0;
        boolean found = false;

        while (!queue.isEmpty()) {
            String curr = queue.dequeue();
            steps++;
            if (curr.equals(endId)) {
                found = true;
                break;
            }
            for (RoadEdge edge : graph.getNeighbors(curr)) {
                if (edge.isBlocked()) continue;
                String neighbor = edge.getOtherNode(curr);
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    prev.put(neighbor, curr);
                    queue.enqueue(neighbor);
                }
            }
        }

        List<String> path = found ? reconstructPath(prev, startId, endId) : List.of();
        double totalKm = 0.0;
        for (int i = 0; i < path.size() - 1; i++) {
            RoadEdge e = graph.findEdge(path.get(i), path.get(i + 1));
            if (e != null) totalKm += e.getDistanceKm();
        }
        long elapsed = System.nanoTime() - startNs;

        AlgorithmMetrics metrics = new AlgorithmMetrics(
                "Breadth-First Search (BFS)",
                "O(V + E)",
                "O(V)",
                steps,
                elapsed,
                found
                        ? String.format("%s -> %s in %d hops (%.1f km)", startId, endId, path.size() - 1, totalKm)
                        : String.format("%s -> %s unreachable", startId, endId)
        );
        return new RouteResult(path, found ? totalKm : Double.POSITIVE_INFINITY, found, metrics);
    }

    // -------------------------------------------------------------------------
    // 3. GREEDY NEAREST-NEIGHBOR MULTI-STOP ROUTING
    // -------------------------------------------------------------------------
    public static RouteResult greedyMultiStopRoute(CityGraph graph, String startId, List<String> stopNodeIds) {
        long startNs = System.nanoTime();
        List<String> remaining = new ArrayList<>();
        for (String s : stopNodeIds) {
            if (!s.equals(startId) && !remaining.contains(s)) {
                remaining.add(s);
            }
        }

        List<String> fullPath = new ArrayList<>();
        fullPath.add(startId);
        String current = startId;
        double totalKm = 0.0;
        int evaluations = 0;

        while (!remaining.isEmpty()) {
            String bestNext = null;
            RouteResult bestSegment = null;

            for (String candidate : remaining) {
                evaluations++;
                RouteResult seg = dijkstraShortestPath(graph, current, candidate);
                if (seg.isReachable() && (bestSegment == null || seg.getTotalDistanceKm() < bestSegment.getTotalDistanceKm())) {
                    bestSegment = seg;
                    bestNext = candidate;
                }
            }

            if (bestNext == null) {
                long elapsed = System.nanoTime() - startNs;
                return new RouteResult(fullPath, Double.POSITIVE_INFINITY, false,
                        new AlgorithmMetrics("Greedy Multi-Stop Routing", "O(k^2 (V+E) log V)", "O(V + k)",
                                evaluations, elapsed, "One or more stops unreachable due to roadblocks"));
            }

            List<String> segPath = bestSegment.getPathNodeIds();
            for (int i = 1; i < segPath.size(); i++) {
                fullPath.add(segPath.get(i));
            }
            totalKm += bestSegment.getTotalDistanceKm();
            current = bestNext;
            remaining.remove(bestNext);
        }

        long elapsed = System.nanoTime() - startNs;
        AlgorithmMetrics metrics = new AlgorithmMetrics(
                "Greedy Multi-Stop Routing",
                "O(k^2 * (V + E) log V)",
                "O(V + k)",
                evaluations,
                elapsed,
                String.format("%d stops optimized -> %.1f km total", stopNodeIds.size(), totalKm)
        );
        return new RouteResult(fullPath, totalKm, true, metrics);
    }

    private static List<String> reconstructPath(Map<String, String> prev, String startId, String endId) {
        List<String> path = new ArrayList<>();
        if (startId.equals(endId)) {
            path.add(startId);
            return path;
        }
        String curr = endId;
        while (curr != null) {
            path.add(curr);
            if (curr.equals(startId)) break;
            curr = prev.get(curr);
        }
        Collections.reverse(path);
        if (path.isEmpty() || !path.get(0).equals(startId)) {
            return List.of();
        }
        return path;
    }

    // -------------------------------------------------------------------------
    // 4. MERGE SORT (STABLE O(n log n))
    // -------------------------------------------------------------------------
    public static SortResult mergeSort(List<Parcel> input, Comparator<Parcel> comparator, String criteriaLabel) {
        long startNs = System.nanoTime();
        List<Parcel> list = new ArrayList<>(input);
        int[] comparisons = {0};
        if (list.size() > 1) {
            mergeSortRecursive(list, 0, list.size() - 1, comparator, comparisons);
        }
        long elapsed = System.nanoTime() - startNs;

        AlgorithmMetrics metrics = new AlgorithmMetrics(
                "Merge Sort (" + criteriaLabel + ")",
                "O(n log n)",
                "O(n)",
                comparisons[0],
                elapsed,
                String.format("Sorted %d parcels stably in %d comparisons", list.size(), comparisons[0])
        );
        return new SortResult(list, metrics);
    }

    private static void mergeSortRecursive(List<Parcel> list, int left, int right,
                                           Comparator<Parcel> comp, int[] comparisons) {
        if (left >= right) return;
        int mid = left + (right - left) / 2;
        mergeSortRecursive(list, left, mid, comp, comparisons);
        mergeSortRecursive(list, mid + 1, right, comp, comparisons);
        merge(list, left, mid, right, comp, comparisons);
    }

    private static void merge(List<Parcel> list, int left, int mid, int right,
                              Comparator<Parcel> comp, int[] comparisons) {
        List<Parcel> leftPart = new ArrayList<>(list.subList(left, mid + 1));
        List<Parcel> rightPart = new ArrayList<>(list.subList(mid + 1, right + 1));

        int i = 0, j = 0, k = left;
        while (i < leftPart.size() && j < rightPart.size()) {
            comparisons[0]++;
            if (comp.compare(leftPart.get(i), rightPart.get(j)) <= 0) {
                list.set(k++, leftPart.get(i++));
            } else {
                list.set(k++, rightPart.get(j++));
            }
        }
        while (i < leftPart.size()) list.set(k++, leftPart.get(i++));
        while (j < rightPart.size()) list.set(k++, rightPart.get(j++));
    }

    // -------------------------------------------------------------------------
    // 5. QUICK SORT (IN-PLACE O(n log n) AVERAGE)
    // -------------------------------------------------------------------------
    public static SortResult quickSort(List<Parcel> input, Comparator<Parcel> comparator, String criteriaLabel) {
        long startNs = System.nanoTime();
        List<Parcel> list = new ArrayList<>(input);
        int[] comparisons = {0};
        if (list.size() > 1) {
            quickSortRecursive(list, 0, list.size() - 1, comparator, comparisons);
        }
        long elapsed = System.nanoTime() - startNs;

        AlgorithmMetrics metrics = new AlgorithmMetrics(
                "Quick Sort (" + criteriaLabel + ")",
                "O(n log n) avg / O(n^2) worst",
                "O(log n)",
                comparisons[0],
                elapsed,
                String.format("Sorted %d parcels in-place in %d comparisons", list.size(), comparisons[0])
        );
        return new SortResult(list, metrics);
    }

    private static void quickSortRecursive(List<Parcel> list, int low, int high,
                                           Comparator<Parcel> comp, int[] comparisons) {
        if (low < high) {
            int pi = partition(list, low, high, comp, comparisons);
            quickSortRecursive(list, low, pi - 1, comp, comparisons);
            quickSortRecursive(list, pi + 1, high, comp, comparisons);
        }
    }

    private static int partition(List<Parcel> list, int low, int high,
                                 Comparator<Parcel> comp, int[] comparisons) {
        Parcel pivot = list.get(high);
        int i = low - 1;
        for (int j = low; j < high; j++) {
            comparisons[0]++;
            if (comp.compare(list.get(j), pivot) <= 0) {
                i++;
                Collections.swap(list, i, j);
            }
        }
        Collections.swap(list, i + 1, high);
        return i + 1;
    }

    // -------------------------------------------------------------------------
    // 6. BINARY SEARCH BY TRACKING ID (O(log n))
    // -------------------------------------------------------------------------
    public static SearchResult binarySearchByTrackingId(List<Parcel> unsortedInput, String targetId) {
        SortResult sorted = mergeSort(unsortedInput, Comparator.comparing(Parcel::getTrackingId), "Tracking ID");
        List<Parcel> list = sorted.getSortedList();

        long startNs = System.nanoTime();
        int low = 0;
        int high = list.size() - 1;
        int steps = 0;
        int foundIdx = -1;
        Parcel found = null;

        while (low <= high) {
            steps++;
            int mid = low + (high - low) / 2;
            Parcel midParcel = list.get(mid);
            int cmp = midParcel.getTrackingId().compareToIgnoreCase(targetId);
            if (cmp == 0) {
                foundIdx = mid;
                found = midParcel;
                break;
            } else if (cmp < 0) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        long elapsed = System.nanoTime() - startNs;

        AlgorithmMetrics metrics = new AlgorithmMetrics(
                "Binary Search",
                "O(log n)",
                "O(1)",
                steps,
                elapsed,
                found != null
                        ? String.format("Found %s in %d probes (n=%d)", targetId, steps, list.size())
                        : String.format("%s not found after %d probes", targetId, steps)
        );
        return new SearchResult(found, foundIdx, metrics);
    }
}
