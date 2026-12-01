package smartdelivery.ui;

import smartdelivery.algo.AlgorithmMetrics;
import smartdelivery.model.Parcel;
import smartdelivery.service.DeliveryManager;

import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;

/**
 * Tab 3: Delivery/Cancellation History (CustomLinkedList) and
 * Big-O Complexity Reference + Live Execution Benchmark Log.
 */
public class AnalyticsPanel extends JPanel {

    private final DeliveryManager manager;
    private final DefaultTableModel historyModel;
    private final DefaultTableModel logModel;

    public AnalyticsPanel(DeliveryManager manager) {
        this.manager = manager;
        setLayout(new BorderLayout(14, 14));
        setBackground(Theme.BG_APP);
        Theme.setPadding(this, 14, 14, 14, 14);

        // Top Card: Big-O Complexity Reference Table (Great for Viva!)
        JPanel refCard = Theme.createCard();
        refCard.setLayout(new BorderLayout(0, 8));
        refCard.add(Theme.createSectionLabel("Implemented Algorithms & Data Structures (Big-O Complexity Analysis)"), BorderLayout.NORTH);

        String[] refCols = {"Component / Algorithm", "Data Structure Used", "Time Complexity", "Space Complexity", "Application Role"};
        DefaultTableModel refModel = new DefaultTableModel(refCols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        refModel.addRow(new Object[]{"1. Dijkstra's Shortest Path", "Weighted Graph + Min-Heap", "O((V + E) log V)", "O(V + E)", "Shortest delivery route & roadblock detour"});
        refModel.addRow(new Object[]{"2. Breadth-First Search (BFS)", "Graph + Custom FIFO Queue", "O(V + E)", "O(V)", "Minimum-hop route & zone reachability"});
        refModel.addRow(new Object[]{"3. Greedy Multi-Stop Routing", "Graph + Dijkstra Pairwise", "O(k^2 (V + E) log V)", "O(V + k)", "Optimizes multi-parcel drop-off sequence"});
        refModel.addRow(new Object[]{"4. Merge Sort", "ArrayList (Divide & Conquer)", "O(n log n)", "O(n)", "Stable sort by priority tier & deadline"});
        refModel.addRow(new Object[]{"5. Quick Sort", "ArrayList (In-Place Partition)", "O(n log n) avg", "O(log n)", "Fast sort by distance or parcel weight"});
        refModel.addRow(new Object[]{"6. Binary Search", "Sorted Parcel Manifest", "O(log n)", "O(1)", "Fast parcel search by Tracking ID"});
        refModel.addRow(new Object[]{"7. Smart Priority Dispatch", "Custom Min-Heap (Aging)", "O(log n)", "O(n)", "Express/Perishable priority with fairness"});
        refModel.addRow(new Object[]{"8. Dispatch Undo / Tracking", "Custom Stack + Hash Table", "O(1) avg", "O(n)", "Instant LIFO undo & O(1) ID lookup"});

        JTable refTable = new JTable(refModel);
        Theme.styleTable(refTable);
        JScrollPane refScroll = new JScrollPane(refTable);
        refScroll.setPreferredSize(new java.awt.Dimension(0, 250));
        refCard.add(refScroll, BorderLayout.CENTER);
        add(refCard, BorderLayout.NORTH);

        // Bottom Split: Delivery History (LinkedList) & Live Benchmark Log
        JPanel histCard = Theme.createCard();
        histCard.setLayout(new BorderLayout(0, 8));
        histCard.add(Theme.createSectionLabel("Dispatch & Cancellation History (CustomLinkedList)"), BorderLayout.NORTH);
        historyModel = new DefaultTableModel(new String[]{"Tracking ID", "Recipient", "Zone", "Priority", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable histTable = new JTable(historyModel);
        Theme.styleTable(histTable);
        histCard.add(new JScrollPane(histTable), BorderLayout.CENTER);

        JPanel logCard = Theme.createCard();
        logCard.setLayout(new BorderLayout(0, 8));
        logCard.add(Theme.createSectionLabel("Live Algorithm Execution & Complexity Log"), BorderLayout.NORTH);
        logModel = new DefaultTableModel(new String[]{"Algorithm", "Time Complexity", "Steps", "Duration", "Summary"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable logTable = new JTable(logModel);
        Theme.styleTable(logTable);
        logCard.add(new JScrollPane(logTable), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, histCard, logCard);
        split.setResizeWeight(0.42);
        split.setBorder(null);
        split.setOpaque(false);
        add(split, BorderLayout.CENTER);

        refreshData();
    }

    public void refreshData() {
        historyModel.setRowCount(0);
        for (Parcel p : manager.getHistoryList()) {
            historyModel.addRow(new Object[]{
                    p.getTrackingId(), p.getRecipientName(), p.getDestinationNodeId(), p.getPriority(), p.getStatus()
            });
        }

        logModel.setRowCount(0);
        for (AlgorithmMetrics m : manager.getMetricsLog()) {
            logModel.addRow(new Object[]{
                    m.getAlgorithmName(), m.getTimeComplexity(), m.getStepsOrComparisons(),
                    m.getDurationFormatted(), m.getSummary()
            });
        }
    }
}
