package smartdelivery.ui;

import smartdelivery.algo.DeliveryAlgorithms.SearchResult;
import smartdelivery.algo.DeliveryAlgorithms.SortResult;
import smartdelivery.ds.CityGraph.CityNode;
import smartdelivery.model.Parcel;
import smartdelivery.model.Parcel.Priority;
import smartdelivery.service.DeliveryManager;
import smartdelivery.service.DeliveryManager.DispatchAction;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;

/**
 * Tab 1: Parcel Intake, Min-Heap Priority Dispatch, Stack Undo,
 * Merge/Quick Sort, and Hash/Binary Search.
 */
public class DispatchPanel extends JPanel {

    private final DeliveryManager manager;
    private final Runnable onDataChanged;
    private final Runnable onLogUpdated;

    private final JLabel kpiQueuedVal = new JLabel("0");
    private final JLabel kpiNextVal = new JLabel("-");
    private final JLabel kpiUndoVal = new JLabel("0");
    private final JLabel kpiTotalVal = new JLabel("0");

    private final JTextField idField = new JTextField();
    private final JTextField recipientField = new JTextField();
    private final JComboBox<String> zoneCombo = new JComboBox<>();
    private final JTextField weightField = new JTextField("2.0");
    private final JComboBox<Priority> priorityCombo = new JComboBox<>(Priority.values());
    private final JTextField deadlineField = new JTextField("45");

    private final JTextField searchField = new JTextField(11);
    private final JComboBox<String> sortAlgoCombo = new JComboBox<>(new String[]{"Merge Sort", "Quick Sort"});
    private final JComboBox<String> sortCriteriaCombo = new JComboBox<>(new String[]{
            "Priority & Deadline", "Distance (km)", "Weight (kg)", "Tracking ID"
    });
    private final JLabel metricsBanner = new JLabel("Ready. Use Search or Sort to inspect live algorithm metrics.");

    private final DefaultTableModel tableModel;
    private final JTable table;

    public DispatchPanel(DeliveryManager manager, Runnable onDataChanged, Runnable onLogUpdated) {
        this.manager = manager;
        this.onDataChanged = onDataChanged;
        this.onLogUpdated = onLogUpdated;

        setLayout(new BorderLayout(14, 14));
        setBackground(Theme.BG_APP);
        Theme.setPadding(this, 16, 16, 16, 16);

        // Top KPI Row with Data Structure subtitles
        JPanel kpiRow = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiRow.setOpaque(false);
        kpiRow.add(buildKpiCard("Queued Parcels", "CustomQueue (FIFO)", kpiQueuedVal, Theme.PRIMARY));
        kpiRow.add(buildKpiCard("Next Priority Dispatch", "MinHeapPriorityQueue", kpiNextVal, Theme.PURPLE));
        kpiRow.add(buildKpiCard("Undo Stack Depth", "CustomStack (LIFO)", kpiUndoVal, Theme.WARNING));
        kpiRow.add(buildKpiCard("Total Registered", "CustomHashMap O(1)", kpiTotalVal, Theme.SUCCESS));
        add(kpiRow, BorderLayout.NORTH);

        // Left Form + Dispatch Actions (wider so button labels never truncate)
        JPanel leftPanel = Theme.createCard();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setPreferredSize(new Dimension(330, 0));

        leftPanel.add(leftAlign(Theme.createSectionLabel("Register New Parcel")));
        leftPanel.add(Box.createVerticalStrut(4));
        leftPanel.add(leftAlign(Theme.createTagLabel("Uses: FIFO Queue + Min-Heap + HashMap")));
        leftPanel.add(Box.createVerticalStrut(10));

        for (CityNode n : manager.getCityGraph().getAllNodes()) {
            if (!"HUB".equals(n.getId())) {
                zoneCombo.addItem(n.getId() + " - " + n.getName());
            }
        }
        idField.setText("PKG-109");

        Theme.styleField(idField);
        Theme.styleField(recipientField);
        Theme.styleCombo(zoneCombo);
        Theme.styleField(weightField);
        Theme.styleCombo(priorityCombo);
        Theme.styleField(deadlineField);

        leftPanel.add(labeledField("Tracking ID", idField));
        leftPanel.add(labeledField("Recipient Name", recipientField));
        leftPanel.add(labeledField("Destination Zone", zoneCombo));
        leftPanel.add(labeledField("Weight (kg)", weightField));
        leftPanel.add(labeledField("Priority Tier", priorityCombo));
        leftPanel.add(labeledField("Deadline (mins)", deadlineField));

        JButton addBtn = Theme.createButton("+ Add Parcel to Queue", Theme.PRIMARY);
        addBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        addBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        addBtn.addActionListener(e -> handleAddParcel());
        leftPanel.add(Box.createVerticalStrut(6));
        leftPanel.add(addBtn);

        leftPanel.add(Box.createVerticalStrut(18));
        leftPanel.add(leftAlign(Theme.createSectionLabel("Dispatch & Undo Controls")));
        leftPanel.add(Box.createVerticalStrut(4));
        leftPanel.add(leftAlign(Theme.createTagLabel("Uses: Min-Heap Extract + Stack (LIFO)")));
        leftPanel.add(Box.createVerticalStrut(8));

        JButton dispatchBtn = Theme.createButton("Dispatch Next (Min-Heap)", Theme.SUCCESS);
        dispatchBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        dispatchBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        dispatchBtn.addActionListener(e -> handleDispatchNext());
        leftPanel.add(dispatchBtn);
        leftPanel.add(Box.createVerticalStrut(8));

        JButton undoBtn = Theme.createButton("Undo Last Action (Stack Pop)", Theme.WARNING);
        undoBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        undoBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        undoBtn.addActionListener(e -> handleUndo());
        leftPanel.add(undoBtn);
        leftPanel.add(Box.createVerticalStrut(8));

        JButton cancelBtn = Theme.createButton("Cancel Selected Parcel", Theme.DANGER);
        cancelBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        cancelBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        cancelBtn.addActionListener(e -> handleCancelSelected());
        leftPanel.add(cancelBtn);
        leftPanel.add(Box.createVerticalGlue());

        add(leftPanel, BorderLayout.WEST);

        // Right Manifest Table + Search/Sort Bar
        JPanel rightCard = Theme.createCard();
        rightCard.setLayout(new BorderLayout(10, 10));

        JPanel topRightHeader = new JPanel(new BorderLayout(0, 8));
        topRightHeader.setOpaque(false);

        JPanel titleTagRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        titleTagRow.setOpaque(false);
        titleTagRow.add(Theme.createSectionLabel("Parcel Manifest"));
        titleTagRow.add(Theme.createTagLabel("Search: HashMap O(1) / Binary Search O(log n)"));
        titleTagRow.add(Theme.createTagLabel("Sort: Merge Sort / Quick Sort O(n log n)"));
        topRightHeader.add(titleTagRow, BorderLayout.NORTH);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        toolbar.setOpaque(false);
        Theme.styleField(searchField);
        Theme.styleCombo(sortAlgoCombo);
        Theme.styleCombo(sortCriteriaCombo);

        toolbar.add(new JLabel("Tracking ID:"));
        toolbar.add(searchField);

        JButton hashBtn = Theme.createButton("Hash O(1)", Theme.PURPLE);
        hashBtn.addActionListener(e -> handleHashSearch());
        toolbar.add(hashBtn);

        JButton binBtn = Theme.createButton("Binary O(log n)", Theme.PRIMARY);
        binBtn.addActionListener(e -> handleBinarySearch());
        toolbar.add(binBtn);

        toolbar.add(Box.createHorizontalStrut(8));
        toolbar.add(sortAlgoCombo);
        toolbar.add(sortCriteriaCombo);

        JButton sortBtn = Theme.createButton("Sort", Theme.BG_HEADER);
        sortBtn.addActionListener(e -> handleSort());
        toolbar.add(sortBtn);

        JButton resetBtn = Theme.createButton("Reset", Theme.SLATE);
        resetBtn.addActionListener(e -> refreshData());
        toolbar.add(resetBtn);

        topRightHeader.add(toolbar, BorderLayout.CENTER);
        rightCard.add(topRightHeader, BorderLayout.NORTH);

        String[] cols = {"Tracking ID", "Recipient", "Zone", "Weight (kg)", "Distance (km)", "Priority", "Deadline", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        Theme.styleTable(table);
        table.getColumnModel().getColumn(5).setCellRenderer(new BadgeRenderer());
        table.getColumnModel().getColumn(7).setCellRenderer(new BadgeRenderer());

        rightCard.add(Theme.wrapTable(table), BorderLayout.CENTER);

        metricsBanner.setFont(Theme.FONT_BOLD);
        metricsBanner.setForeground(Theme.PRIMARY_DARK);
        metricsBanner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(191, 219, 254), 1, true),
                BorderFactory.createEmptyBorder(9, 12, 9, 12)
        ));
        metricsBanner.setOpaque(true);
        metricsBanner.setBackground(new Color(239, 246, 255));
        rightCard.add(metricsBanner, BorderLayout.SOUTH);

        add(rightCard, BorderLayout.CENTER);

        refreshData();
    }

    private Component leftAlign(Component c) {
        if (c instanceof javax.swing.JComponent jc) {
            jc.setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        return c;
    }

    private JPanel buildKpiCard(String title, String dsHint, JLabel valueLabel, Color accent) {
        JPanel card = Theme.createCard();
        card.setLayout(new BorderLayout(4, 2));
        JLabel t = new JLabel(title);
        t.setFont(Theme.FONT_SMALL);
        t.setForeground(Theme.TEXT_MUTED);
        valueLabel.setFont(Theme.FONT_TITLE);
        valueLabel.setForeground(accent);
        JLabel ds = new JLabel(dsHint);
        ds.setFont(Theme.FONT_TAG);
        ds.setForeground(Theme.TEXT_MUTED);
        card.add(t, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        card.add(ds, BorderLayout.SOUTH);
        return card;
    }

    private JPanel labeledField(String label, Component field) {
        JPanel p = new JPanel(new BorderLayout(0, 3));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        JLabel l = new JLabel(label);
        l.setFont(Theme.FONT_SMALL);
        l.setForeground(Theme.TEXT_MUTED);
        p.add(l, BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    private void handleAddParcel() {
        try {
            String id = idField.getText();
            String rec = recipientField.getText().isBlank() ? "Walk-in Customer" : recipientField.getText();
            String zone = ((String) zoneCombo.getSelectedItem()).split(" - ")[0];
            double weight = Double.parseDouble(weightField.getText().trim());
            Priority prio = (Priority) priorityCombo.getSelectedItem();
            int deadline = Integer.parseInt(deadlineField.getText().trim());

            Parcel p = manager.registerParcel(id, rec, zone, weight, prio, deadline);
            metricsBanner.setText("Registered " + p.getTrackingId() + " -> " + zone + " | Inserted into FIFO Queue, Min-Heap & Hash Table.");
            int nextNum = 110 + manager.getAllParcels().size();
            idField.setText("PKG-" + nextNum);
            recipientField.setText("");
            refreshData();
            onDataChanged.run();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid input: " + ex.getMessage(), "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleDispatchNext() {
        Parcel p = manager.dispatchNextPriority();
        if (p == null) {
            JOptionPane.showMessageDialog(this, "No queued parcels available to dispatch.");
            return;
        }
        metricsBanner.setText("Min-Heap Dispatch: " + p.getTrackingId() + " (" + p.getPriority() + ") dispatched! Pushed to Undo Stack.");
        refreshData();
        onDataChanged.run();
    }

    private void handleUndo() {
        DispatchAction action = manager.undoLastAction();
        if (action == null) {
            JOptionPane.showMessageDialog(this, "Undo Stack is empty.");
            return;
        }
        metricsBanner.setText("Stack Undo: Restored " + action.getParcel().getTrackingId() + " back to " + action.getPreviousStatus() + ".");
        refreshData();
        onDataChanged.run();
    }

    private void handleCancelSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a parcel row from the table first.");
            return;
        }
        String trackingId = (String) tableModel.getValueAt(row, 0);
        if (manager.cancelParcel(trackingId)) {
            metricsBanner.setText("Cancelled " + trackingId + " and pushed action to Undo Stack.");
            refreshData();
            onDataChanged.run();
        } else {
            JOptionPane.showMessageDialog(this, trackingId + " is already cancelled.");
        }
    }

    private void handleHashSearch() {
        String q = searchField.getText().trim();
        if (q.isEmpty()) return;
        Parcel found = manager.hashLookup(q);
        if (found != null) {
            populateTable(List.of(found));
            metricsBanner.setText("Hash Table Lookup O(1): Found " + found.getTrackingId() + " in 1 bucket probe.");
        } else {
            JOptionPane.showMessageDialog(this, "Tracking ID not found: " + q);
        }
        onLogUpdated.run();
    }

    private void handleBinarySearch() {
        String q = searchField.getText().trim();
        if (q.isEmpty()) return;
        SearchResult res = manager.binarySearchLookup(q);
        if (res.getFoundParcel() != null) {
            populateTable(List.of(res.getFoundParcel()));
        } else {
            JOptionPane.showMessageDialog(this, "Tracking ID not found: " + q);
        }
        metricsBanner.setText(res.getMetrics().getAlgorithmName() + " [" + res.getMetrics().getTimeComplexity() + "]: " + res.getMetrics().getSummary());
        onLogUpdated.run();
    }

    private void handleSort() {
        String algo = (String) sortAlgoCombo.getSelectedItem();
        String crit = (String) sortCriteriaCombo.getSelectedItem();
        SortResult res = manager.sortParcels(algo, crit);
        populateTable(res.getSortedList());
        metricsBanner.setText(res.getMetrics().getAlgorithmName() + " [" + res.getMetrics().getTimeComplexity() + "]: "
                + res.getMetrics().getSummary() + " (" + res.getMetrics().getDurationFormatted() + ")");
        onLogUpdated.run();
    }

    public void refreshData() {
        manager.refreshDistancesFromHub();
        populateTable(manager.getAllParcels());

        kpiQueuedVal.setText(String.valueOf(manager.getActiveQueuedParcels().size()));
        Parcel next = manager.getPriorityQueue().peek();
        kpiNextVal.setText(next != null ? next.getTrackingId() : "None");
        kpiUndoVal.setText(String.valueOf(manager.getUndoStack().size()));
        kpiTotalVal.setText(String.valueOf(manager.getAllParcels().size()));
    }

    private void populateTable(List<Parcel> parcels) {
        tableModel.setRowCount(0);
        for (Parcel p : parcels) {
            tableModel.addRow(new Object[]{
                    p.getTrackingId(),
                    p.getRecipientName(),
                    p.getDestinationNodeId(),
                    String.format("%.1f", p.getWeightKg()),
                    p.getDistanceFromHubKm() >= 99.0 ? "Blocked" : String.format("%.1f", p.getDistanceFromHubKm()),
                    p.getPriority(),
                    p.getDeadlineMinutes() + "m",
                    p.getStatus()
            });
        }
    }

    private static class BadgeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            lbl.setHorizontalAlignment(CENTER);
            lbl.setFont(Theme.FONT_BOLD);
            String txt = String.valueOf(value);
            if (!isSelected) {
                lbl.setBackground(row % 2 == 0 ? Color.WHITE : Theme.BG_SUBTLE);
                switch (txt) {
                    case "Express", "Cancelled" -> lbl.setForeground(Theme.DANGER);
                    case "Perishable" -> lbl.setForeground(Theme.WARNING);
                    case "Dispatched", "Delivered" -> lbl.setForeground(Theme.SUCCESS);
                    case "Queued" -> lbl.setForeground(Theme.PRIMARY);
                    default -> lbl.setForeground(Theme.TEXT_DARK);
                }
            }
            return lbl;
        }
    }
}
