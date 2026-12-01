package smartdelivery.ui;

import smartdelivery.algo.AlgorithmMetrics;
import smartdelivery.model.Parcel;
import smartdelivery.service.DeliveryManager;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;

/**
 * Tab 3: Feature -> Data Structure -> Algorithm -> Complexity mapping,
 * Delivery/Cancellation History (CustomLinkedList), and Live Execution Log.
 */
public class AnalyticsPanel extends JPanel {

    private final DeliveryManager manager;
    private final DefaultTableModel historyModel;
    private final DefaultTableModel logModel;

    public AnalyticsPanel(DeliveryManager manager) {
        this.manager = manager;
        setLayout(new BorderLayout(16, 14));
        setBackground(Theme.BG_APP);
        Theme.setPadding(this, 18, 20, 18, 20);

        // Top Page Header
        JPanel topHeader = new JPanel(new BorderLayout());
        topHeader.setOpaque(false);
        JPanel titleStack = new JPanel(new BorderLayout(0, 2));
        titleStack.setOpaque(false);
        JLabel pageTitle = new JLabel("Features, History & Complexity");
        pageTitle.setFont(Theme.FONT_TITLE);
        pageTitle.setForeground(Theme.TEXT_DARK);
        JLabel pageSub = new JLabel("Live Big-O analysis, Linked List history, and Feature-to-Algorithm mapping");
        pageSub.setFont(Theme.FONT_SMALL);
        pageSub.setForeground(Theme.TEXT_MUTED);
        titleStack.add(pageTitle, BorderLayout.NORTH);
        titleStack.add(pageSub, BorderLayout.SOUTH);
        topHeader.add(titleStack, BorderLayout.WEST);

        JPanel badgeRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        badgeRow.setOpaque(false);
        badgeRow.add(Theme.createTagLabel("6 Data Structures", Theme.PRIMARY_SOFT, Theme.PRIMARY_DARK));
        badgeRow.add(Theme.createTagLabel("7+ Algorithms", Theme.ACCENT_INDIGO_SOFT, Theme.ACCENT_INDIGO));
        topHeader.add(badgeRow, BorderLayout.EAST);

        // Center Content Stack
        JPanel body = new JPanel(new BorderLayout(14, 14));
        body.setOpaque(false);

        JPanel refCard = Theme.createCard();
        refCard.setLayout(new BorderLayout(0, 10));
        JPanel refHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        refHeader.setOpaque(false);
        refHeader.add(Theme.createSectionLabel("Feature-to-Data Structure & Algorithm Map"));
        refHeader.add(Theme.createTagLabel("Viva Reference", Theme.SUCCESS_SOFT, Theme.SUCCESS));
        refCard.add(refHeader, BorderLayout.NORTH);

        String[] refCols = {
                "Application Feature", "Data Structure Used", "Algorithm Used",
                "Time Complexity", "Space Complexity"
        };
        DefaultTableModel refModel = new DefaultTableModel(refCols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        refModel.addRow(new Object[]{"Register New Parcel", "CustomQueue (FIFO) + CustomHashMap + MinHeap", "FIFO Enqueue + Hash Put + Heap Insert", "O(log n)", "O(n)"});
        refModel.addRow(new Object[]{"Smart Express Priority Dispatch", "MinHeapPriorityQueue (Binary Heap)", "Min-Heap Extract + Aging Fairness", "O(log n)", "O(n)"});
        refModel.addRow(new Object[]{"Cancel & Undo Rollback", "CustomStack (LIFO) + CustomLinkedList", "Stack Push / Pop Rollback", "O(1)", "O(n)"});
        refModel.addRow(new Object[]{"Instant Tracking ID Lookup", "CustomHashMap (Separate Chaining)", "Hash Bucket Lookup", "O(1) avg", "O(n)"});
        refModel.addRow(new Object[]{"Sorted Tracking ID Search", "Sorted Parcel ArrayList", "Binary Search", "O(log n)", "O(1)"});
        refModel.addRow(new Object[]{"Sort Manifest (Priority/Deadline/ID)", "Parcel ArrayList", "Merge Sort (Stable Divide & Conquer)", "O(n log n)", "O(n)"});
        refModel.addRow(new Object[]{"Sort Manifest (Distance / Weight)", "Parcel ArrayList", "Quick Sort (In-Place Partition)", "O(n log n) avg", "O(log n)"});
        refModel.addRow(new Object[]{"Shortest Delivery Route & Detour", "CityGraph (Adjacency List) + MinHeap", "Dijkstra's Shortest Path", "O((V + E) log V)", "O(V + E)"});
        refModel.addRow(new Object[]{"Minimum-Hop Zone Route", "CityGraph + CustomQueue (FIFO)", "Breadth-First Search (BFS)", "O(V + E)", "O(V)"});
        refModel.addRow(new Object[]{"Multi-Stop Rider Route Optimizer", "CityGraph + Dijkstra Pairwise", "Greedy Nearest-Neighbor Heuristic", "O(k^2 (V + E) log V)", "O(V + k)"});

        JTable refTable = new JTable(refModel);
        Theme.styleTable(refTable);
        JScrollPane refScroll = Theme.wrapTable(refTable);
        refScroll.setPreferredSize(new Dimension(0, 310));
        refCard.add(refScroll, BorderLayout.CENTER);
        body.add(refCard, BorderLayout.NORTH);

        // Bottom Split
        JPanel histCard = Theme.createCard();
        histCard.setLayout(new BorderLayout(0, 8));
        JPanel histHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        histHeader.setOpaque(false);
        histHeader.add(Theme.createSectionLabel("Dispatch & Cancel History"));
        histHeader.add(Theme.createTagLabel("CustomLinkedList", Theme.WARNING_SOFT, Theme.WARNING));
        histCard.add(histHeader, BorderLayout.NORTH);

        historyModel = new DefaultTableModel(new String[]{"Tracking ID", "Recipient", "Zone", "Priority", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable histTable = new JTable(historyModel);
        Theme.styleTable(histTable);
        histCard.add(Theme.wrapTable(histTable), BorderLayout.CENTER);

        JPanel logCard = Theme.createCard();
        logCard.setLayout(new BorderLayout(0, 8));
        JPanel logHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        logHeader.setOpaque(false);
        logHeader.add(Theme.createSectionLabel("Live Algorithm Execution Log"));
        logHeader.add(Theme.createTagLabel("Real-Time Steps & µs", Theme.PRIMARY_SOFT, Theme.PRIMARY_DARK));
        logCard.add(logHeader, BorderLayout.NORTH);

        logModel = new DefaultTableModel(new String[]{"Algorithm", "Time Complexity", "Steps", "Duration", "Summary"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable logTable = new JTable(logModel);
        Theme.styleTable(logTable);
        logCard.add(Theme.wrapTable(logTable), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, histCard, logCard);
        split.setResizeWeight(0.40);
        split.setDividerSize(12);
        split.setBorder(null);
        split.setOpaque(false);
        body.add(split, BorderLayout.CENTER);

        add(topHeader, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);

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
