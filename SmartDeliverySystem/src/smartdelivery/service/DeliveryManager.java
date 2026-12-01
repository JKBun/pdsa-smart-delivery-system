package smartdelivery.service;

import smartdelivery.algo.AlgorithmMetrics;
import smartdelivery.algo.DeliveryAlgorithms;
import smartdelivery.algo.DeliveryAlgorithms.RouteResult;
import smartdelivery.algo.DeliveryAlgorithms.SearchResult;
import smartdelivery.algo.DeliveryAlgorithms.SortResult;
import smartdelivery.ds.CityGraph;
import smartdelivery.ds.CustomHashMap;
import smartdelivery.ds.CustomLinkedList;
import smartdelivery.ds.CustomQueue;
import smartdelivery.ds.CustomStack;
import smartdelivery.ds.MinHeapPriorityQueue;
import smartdelivery.model.Parcel;
import smartdelivery.model.Parcel.Priority;
import smartdelivery.model.Parcel.Status;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Coordinates all custom data structures and algorithms for the delivery hub.
 */
public class DeliveryManager {

    public static class DispatchAction {
        private final Parcel parcel;
        private final Status previousStatus;
        private final Status newStatus;
        private final String actionLabel;

        public DispatchAction(Parcel parcel, Status previousStatus, Status newStatus, String actionLabel) {
            this.parcel = parcel;
            this.previousStatus = previousStatus;
            this.newStatus = newStatus;
            this.actionLabel = actionLabel;
        }

        public Parcel getParcel() { return parcel; }
        public Status getPreviousStatus() { return previousStatus; }
        public Status getNewStatus() { return newStatus; }
        public String getActionLabel() { return actionLabel; }
    }

    private final CityGraph cityGraph = new CityGraph();
    private final CustomQueue<Parcel> intakeQueue = new CustomQueue<>();
    private final CustomStack<DispatchAction> undoStack = new CustomStack<>();
    private final CustomHashMap<String, Parcel> trackingMap = new CustomHashMap<>(64);
    private final CustomLinkedList<Parcel> historyList = new CustomLinkedList<>();
    private final CustomLinkedList<AlgorithmMetrics> metricsLog = new CustomLinkedList<>();
    private final List<Parcel> allParcels = new ArrayList<>();

    private long sequenceCounter = 1;

    private final MinHeapPriorityQueue<Parcel> priorityQueue = new MinHeapPriorityQueue<>(
            Comparator.comparingDouble(p -> p.getEffectivePriorityScore(sequenceCounter))
    );

    public DeliveryManager() {
        seedSampleParcels();
    }

    public CityGraph getCityGraph() { return cityGraph; }
    public CustomQueue<Parcel> getIntakeQueue() { return intakeQueue; }
    public MinHeapPriorityQueue<Parcel> getPriorityQueue() { return priorityQueue; }
    public CustomStack<DispatchAction> getUndoStack() { return undoStack; }
    public CustomLinkedList<Parcel> getHistoryList() { return historyList; }
    public CustomLinkedList<AlgorithmMetrics> getMetricsLog() { return metricsLog; }

    public List<Parcel> getAllParcels() {
        return new ArrayList<>(allParcels);
    }

    public List<Parcel> getActiveQueuedParcels() {
        List<Parcel> active = new ArrayList<>();
        for (Parcel p : allParcels) {
            if (p.getStatus() == Status.QUEUED) {
                active.add(p);
            }
        }
        return active;
    }

    public Parcel registerParcel(String trackingId, String recipient, String destNodeId,
                                 double weightKg, Priority priority, int deadlineMinutes) {
        String cleanId = trackingId.trim().toUpperCase();
        if (cleanId.isEmpty() || trackingMap.containsKey(cleanId)) {
            throw new IllegalArgumentException("Tracking ID is empty or already exists: " + cleanId);
        }

        RouteResult route = DeliveryAlgorithms.dijkstraShortestPath(cityGraph, "HUB", destNodeId);
        double distKm = route.isReachable() ? route.getTotalDistanceKm() : 99.9;

        long seq = sequenceCounter++;
        Parcel parcel = new Parcel(cleanId, recipient.trim(), destNodeId, weightKg, priority,
                deadlineMinutes, seq, distKm);

        allParcels.add(parcel);
        trackingMap.put(cleanId, parcel);
        intakeQueue.enqueue(parcel);
        priorityQueue.rebuild();
        priorityQueue.insert(parcel);

        logMetric(new AlgorithmMetrics(
                "Min-Heap Insert + Hash Put",
                "O(log n) + O(1)",
                "O(1)",
                1,
                route.getMetrics().getDurationNanos(),
                "Registered " + cleanId + " (" + priority + ") -> " + destNodeId
        ));
        return parcel;
    }

    public Parcel dispatchNextPriority() {
        if (priorityQueue.isEmpty()) return null;
        long startNs = System.nanoTime();
        priorityQueue.rebuild();
        Parcel next = priorityQueue.extractMin();
        intakeQueue.removeItem(next);

        Status prev = next.getStatus();
        next.setStatus(Status.DISPATCHED);
        undoStack.push(new DispatchAction(next, prev, Status.DISPATCHED, "Priority Dispatch"));
        historyList.addFirst(next);

        long elapsed = System.nanoTime() - startNs;
        logMetric(new AlgorithmMetrics(
                "Min-Heap Priority Dispatch",
                "O(log n)",
                "O(1)",
                priorityQueue.size() + 1,
                elapsed,
                "Dispatched " + next.getTrackingId() + " (" + next.getPriority() + ")"
        ));
        return next;
    }

    public boolean cancelParcel(String trackingId) {
        Parcel p = trackingMap.get(trackingId.trim().toUpperCase());
        if (p == null || p.getStatus() == Status.CANCELLED) return false;

        Status prev = p.getStatus();
        if (prev == Status.QUEUED) {
            priorityQueue.remove(p);
            intakeQueue.removeItem(p);
        }
        p.setStatus(Status.CANCELLED);
        undoStack.push(new DispatchAction(p, prev, Status.CANCELLED, "Cancel Parcel"));
        historyList.addFirst(p);

        logMetric(new AlgorithmMetrics(
                "Stack Push (Cancel)",
                "O(1)",
                "O(1)",
                1,
                500,
                "Cancelled " + p.getTrackingId() + " (pushed to Undo Stack)"
        ));
        return true;
    }

    public DispatchAction undoLastAction() {
        if (undoStack.isEmpty()) return null;
        long startNs = System.nanoTime();
        DispatchAction action = undoStack.pop();
        Parcel p = action.getParcel();

        p.setStatus(action.getPreviousStatus());
        historyList.remove(p);

        if (action.getPreviousStatus() == Status.QUEUED) {
            intakeQueue.enqueue(p);
            priorityQueue.insert(p);
        }

        long elapsed = System.nanoTime() - startNs;
        logMetric(new AlgorithmMetrics(
                "Stack Pop (Undo Rollback)",
                "O(1) stack / O(log n) re-heap",
                "O(1)",
                1,
                elapsed,
                "Restored " + p.getTrackingId() + " from " + action.getNewStatus() + " -> " + action.getPreviousStatus()
        ));
        return action;
    }

    public Parcel hashLookup(String trackingId) {
        long startNs = System.nanoTime();
        Parcel found = trackingMap.get(trackingId.trim().toUpperCase());
        long elapsed = System.nanoTime() - startNs;
        logMetric(new AlgorithmMetrics(
                "Hash Table Lookup",
                "O(1) avg",
                "O(n)",
                1,
                elapsed,
                found != null ? "Hash hit for " + found.getTrackingId() : "Hash miss for " + trackingId
        ));
        return found;
    }

    public SearchResult binarySearchLookup(String trackingId) {
        SearchResult res = DeliveryAlgorithms.binarySearchByTrackingId(allParcels, trackingId.trim());
        logMetric(res.getMetrics());
        return res;
    }

    public SortResult sortParcels(String algorithm, String criteria) {
        Comparator<Parcel> comp;
        switch (criteria) {
            case "Priority & Deadline" -> comp = Comparator
                    .comparingInt((Parcel p) -> p.getPriority().getRank())
                    .thenComparingInt(Parcel::getDeadlineMinutes);
            case "Distance (km)" -> comp = Comparator.comparingDouble(Parcel::getDistanceFromHubKm);
            case "Weight (kg)" -> comp = Comparator.comparingDouble(Parcel::getWeightKg);
            default -> comp = Comparator.comparing(Parcel::getTrackingId);
        }

        SortResult res = "Quick Sort".equals(algorithm)
                ? DeliveryAlgorithms.quickSort(allParcels, comp, criteria)
                : DeliveryAlgorithms.mergeSort(allParcels, comp, criteria);
        logMetric(res.getMetrics());
        return res;
    }

    public void refreshDistancesFromHub() {
        for (Parcel p : allParcels) {
            RouteResult r = DeliveryAlgorithms.dijkstraShortestPath(cityGraph, "HUB", p.getDestinationNodeId());
            p.setDistanceFromHubKm(r.isReachable() ? r.getTotalDistanceKm() : 99.9);
        }
    }

    public void logMetric(AlgorithmMetrics m) {
        metricsLog.addFirst(m);
    }

    private void seedSampleParcels() {
        registerParcel("PKG-104", "Nimali Perera", "Z8", 2.4, Priority.EXPRESS, 35);
        registerParcel("PKG-101", "Kasun Silva", "Z2", 5.1, Priority.STANDARD, 120);
        registerParcel("PKG-107", "Amaya Fernando", "Z5", 1.2, Priority.PERISHABLE, 45);
        registerParcel("PKG-103", "Ruwan Jayawardena", "Z9", 8.0, Priority.STANDARD, 180);
        registerParcel("PKG-106", "Tharushi De Silva", "Z3", 0.9, Priority.EXPRESS, 25);
        registerParcel("PKG-102", "Dinesh Kumara", "Z7", 3.7, Priority.PERISHABLE, 50);
        registerParcel("PKG-105", "Sahan Bandara", "Z1", 4.5, Priority.STANDARD, 150);
        registerParcel("PKG-108", "Ishara Wickrama", "Z6", 1.8, Priority.EXPRESS, 30);
    }
}
