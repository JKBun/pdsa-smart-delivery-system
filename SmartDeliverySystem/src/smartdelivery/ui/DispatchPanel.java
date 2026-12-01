package smartdelivery.ui;

import smartdelivery.algo.DeliveryAlgorithms.SearchResult;
import smartdelivery.algo.DeliveryAlgorithms.SortResult;
import smartdelivery.ds.CityGraph.CityNode;
import smartdelivery.model.Parcel;
import smartdelivery.model.Parcel.Priority;
import smartdelivery.service.DeliveryManager;
import smartdelivery.service.DeliveryManager.DispatchAction;
import smartdelivery.ui.Theme.RoundedPanel;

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
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;

/**
 * Tab 1: Dark-mode manifest-first layout with inline stat pills, Search/Sort,
 * Priority Dispatch, Stack Undo, and right-hand New Parcel panel.
 */
public class DispatchPanel extends JPanel {

    private final DeliveryManager manager;
    private final Runnable onDataChanged;
    private final Runnable onLogUpdated;

    private final JLabel pillQueued = new JLabel("Queued: 0");
    private final JLabel pillNext = new JLabel("Next: -");
    private final JLabel pillUndo = new JLabel("Undo: 0");
    private final JLabel pillTotal = new JLabel("Total: 0");

    private final JTextField idField = Theme.createRoundedField("PKG-109");
    private final JTextField recipientField = Theme.createRoundedField("");
    private final JComboBox<String> zoneCombo = new JComboBox<>();
    private final JTextField weightField = Theme.createRoundedField("2.0");
    private final JComboBox<Priority> priorityCombo = new JComboBox<>(Priority.values());
    private final JTextField deadlineField = Theme.createRoundedField("45");

    private final JTextField searchField = Theme.createRoundedField("");
    private final JComboBox<String> sortAlgoCombo = new JComboBox<>(new String[]{"Merge Sort", "Quick Sort"});
    private final JComboBox<String> sortCriteriaCombo = new JComboBox<>(new String[]{
            "Priority & Deadline", "Distance (km)", "Weight (kg)", "Tracking ID"
    });
    private final JLabel metricsBanner = new JLabel("Ready — try Sort, Hash O(1), Binary Search, or Dispatch Next.");

    private final DefaultTableModel tableModel;
    private final JTable table;

    public DispatchPanel(DeliveryManager manager, Runnable onDataChanged, Runnable onLogUpdated) {
        this.manager = manager;
        this.onDataChanged = onDataChanged;
        this.onLogUpdated = onLogUpdated;

        setLayout(new BorderLayout(16, 14));
        setOpaque(false);
        Theme.setPadding(this, 18, 20, 10, 20);

        // Top Bar: Page Title + Inline Stat Pills
        JPanel topHeader = new JPanel(new BorderLayout());
        topHeader.setOpaque(false);

        JPanel titleStack = new JPanel(new BorderLayout(0, 2));
        titleStack.setOpaque(false);
        JLabel pageTitle = new JLabel("Dispatch & Parcel Queue");
        pageTitle.setFont(Theme.FONT_TITLE);
        pageTitle.setForeground(Theme.TEXT_LIGHT);
        JLabel pageSub = new JLabel("Manage intake, express priority scheduling, search, sort & rollback");
        pageSub.setFont(Theme.FONT_SMALL);
        pageSub.setForeground(Theme.TEXT_MUTED);
        titleStack.add(pageTitle, BorderLayout.NORTH);
        titleStack.add(pageSub, BorderLayout.SOUTH);
        topHeader.add(titleStack, BorderLayout.WEST);

        JPanel statsStrip = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        statsStrip.setOpaque(false);
        statsStrip.add(wrapStatPill(pillQueued, Theme.PRIMARY_SOFT, Theme.PRIMARY, "Queue"));
        statsStrip.add(wrapStatPill(pillNext, Theme.ACCENT_CYAN_SOFT, Theme.ACCENT_CYAN, "Min-Heap"));
        statsStrip.add(wrapStatPill(pillUndo, Theme.WARNING_SOFT, Theme.WARNING, "Stack"));
        statsStrip.add(wrapStatPill(pillTotal, Theme.SUCCESS_SOFT, Theme.SUCCESS, "HashMap"));
        topHeader.add(statsStrip, BorderLayout.EAST);

        add(topHeader, BorderLayout.NORTH);

        // Center-Left: Main Parcel Manifest Card
        JPanel manifestCard = Theme.createCard();
        manifestCard.setLayout(new BorderLayout(0, 12));

        JPanel toolsRow = new JPanel(new BorderLayout(8, 10));
        toolsRow.setOpaque(false);

        JPanel searchSortBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchSortBar.setOpaque(false);
        searchField.setPreferredSize(new Dimension(115, 34));
        Theme.styleCombo(sortAlgoCombo);
        Theme.styleCombo(sortCriteriaCombo);

        JLabel idSearchLbl = new JLabel("ID:");
        idSearchLbl.setForeground(Theme.TEXT_MUTED);
        searchSortBar.add(idSearchLbl);
        searchSortBar.add(searchField);

        JButton hashBtn = Theme.createButton("Hash O(1)", Theme.SLATE);
        hashBtn.addActionListener(e -> handleHashSearch());
        searchSortBar.add(hashBtn);

        JButton binBtn = Theme.createButton("Binary O(log n)", Theme.SLATE);
        binBtn.addActionListener(e -> handleBinarySearch());
        searchSortBar.add(binBtn);

        searchSortBar.add(Box.createHorizontalStrut(6));
        searchSortBar.add(sortAlgoCombo);
        searchSortBar.add(sortCriteriaCombo);

        JButton sortBtn = Theme.createButton("Sort", Theme.PRIMARY, true);
        sortBtn.addActionListener(e -> handleSort());
        searchSortBar.add(sortBtn);

        JButton resetBtn = Theme.createButton("Reset", Theme.SLATE);
        resetBtn.addActionListener(e -> refreshData());
        searchSortBar.add(resetBtn);

        toolsRow.add(searchSortBar, BorderLayout.NORTH);

        // Dispatch & Undo Action Bar
        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actionBar.setOpaque(false);
        JButton dispatchBtn = Theme.createButton("Dispatch Next (Min-Heap)", Theme.PRIMARY, true);
        dispatchBtn.addActionListener(e -> handleDispatchNext());
        JButton undoBtn = Theme.createButton("Undo Last (Stack Pop)", Theme.SLATE);
        undoBtn.addActionListener(e -> handleUndo());
        JButton cancelBtn = Theme.createButton("Cancel Selected", Theme.PRIMARY_DARK);
        cancelBtn.addActionListener(e -> handleCancelSelected());

        actionBar.add(dispatchBtn);
        actionBar.add(undoBtn);
        actionBar.add(cancelBtn);
        actionBar.add(Box.createHorizontalStrut(8));
        actionBar.add(Theme.createTagLabel("Min-Heap + Stack (LIFO)", Theme.BG_SUBTLE, Theme.TEXT_MUTED));
        toolsRow.add(actionBar, BorderLayout.SOUTH);

        manifestCard.add(toolsRow, BorderLayout.NORTH);

        String[] cols = {"Tracking ID", "Recipient", "Zone", "Weight (kg)", "Distance (km)", "Priority", "Deadline", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        Theme.styleTable(table);
        table.getColumnModel().getColumn(5).setCellRenderer(new PillBadgeRenderer());
        table.getColumnModel().getColumn(7).setCellRenderer(new PillBadgeRenderer());
        manifestCard.add(Theme.wrapTable(table), BorderLayout.CENTER);

        RoundedPanel bannerWrap = new RoundedPanel(12, Theme.PRIMARY_SOFT, new Color(127, 29, 29));
        bannerWrap.setLayout(new BorderLayout());
        Theme.setPadding(bannerWrap, 9, 14, 9, 14);
        metricsBanner.setFont(Theme.FONT_BOLD);
        metricsBanner.setForeground(new Color(254, 202, 202));
        bannerWrap.add(metricsBanner, BorderLayout.CENTER);
        manifestCard.add(bannerWrap, BorderLayout.SOUTH);

        add(manifestCard, BorderLayout.CENTER);

        // Right Side: Register New Parcel Card
        JPanel formCard = Theme.createCard();
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setPreferredSize(new Dimension(310, 0));

        formCard.add(leftAlign(Theme.createSectionLabel("New Parcel Intake")));
        formCard.add(Box.createVerticalStrut(4));
        formCard.add(leftAlign(Theme.createTagLabel("Queue + Min-Heap + HashMap", Theme.PRIMARY_SOFT, Theme.DANGER)));
        formCard.add(Box.createVerticalStrut(14));

        for (CityNode n : manager.getCityGraph().getAllNodes()) {
            if (!"HUB".equals(n.getId())) {
                zoneCombo.addItem(n.getId() + " - " + n.getName());
            }
        }
        Theme.styleCombo(zoneCombo);
        Theme.styleCombo(priorityCombo);

        formCard.add(labeledField("Tracking ID", idField));
        formCard.add(labeledField("Recipient Name", recipientField));
        formCard.add(labeledField("Destination Zone", zoneCombo));
        formCard.add(labeledField("Weight (kg)", weightField));
        formCard.add(labeledField("Priority Tier", priorityCombo));
        formCard.add(labeledField("Deadline (mins)", deadlineField));

        formCard.add(Box.createVerticalStrut(10));
        JButton addBtn = Theme.createButton("+ Add Parcel to Queue", Theme.PRIMARY, true);
        addBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        addBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        addBtn.addActionListener(e -> handleAddParcel());
        formCard.add(addBtn);
        formCard.add(Box.createVerticalGlue());

        add(formCard, BorderLayout.EAST);

        refreshData();
    }

    private JPanel wrapStatPill(JLabel valueLbl, Color bg, Color fg, String dsName) {
        RoundedPanel pill = new RoundedPanel(14, bg, null);
        pill.setLayout(new FlowLayout(FlowLayout.CENTER, 6, 6));
        valueLbl.setFont(Theme.FONT_BOLD);
        valueLbl.setForeground(fg);
        JLabel ds = new JLabel("• " + dsName);
        ds.setFont(Theme.FONT_SMALL);
        ds.setForeground(fg);
        pill.add(valueLbl);
        pill.add(ds);
        return pill;
    }

    private Component leftAlign(Component c) {
        if (c instanceof javax.swing.JComponent jc) jc.setAlignmentX(Component.LEFT_ALIGNMENT);
        return c;
    }

    private JPanel labeledField(String label, Component field) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        p.add(Theme.createFieldLabel(label), BorderLayout.NORTH);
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
            metricsBanner.setText("Registered " + p.getTrackingId() + " -> " + zone + " | Added to FIFO Queue, Min-Heap & HashMap.");
            idField.setText("PKG-" + (110 + manager.getAllParcels().size()));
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
        metricsBanner.setText("Min-Heap Dispatch: " + p.getTrackingId() + " (" + p.getPriority() + ") dispatched & pushed to Undo Stack.");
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

        pillQueued.setText("Queued: " + manager.getActiveQueuedParcels().size());
        Parcel next = manager.getPriorityQueue().peek();
        pillNext.setText("Next: " + (next != null ? next.getTrackingId() : "None"));
        pillUndo.setText("Undo: " + manager.getUndoStack().size());
        pillTotal.setText("Total: " + manager.getAllParcels().size());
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

    private static class PillBadgeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            String txt = String.valueOf(value);
            Color bg = Theme.BG_SUBTLE;
            Color fg = Theme.TEXT_LIGHT;
            switch (txt) {
                case "Express", "Cancelled" -> { bg = Theme.DANGER_SOFT; fg = Theme.DANGER; }
                case "Perishable" -> { bg = Theme.WARNING_SOFT; fg = Theme.WARNING; }
                case "Dispatched", "Delivered" -> { bg = Theme.SUCCESS_SOFT; fg = Theme.SUCCESS; }
                case "Queued" -> { bg = Theme.ACCENT_CYAN_SOFT; fg = Theme.ACCENT_CYAN; }
                case "Standard" -> { bg = Theme.BG_SUBTLE; fg = Theme.TEXT_MUTED; }
            }

            final Color pillBg = bg;
            final Color pillFg = fg;
            final Color rowBg = isSelected ? Theme.PRIMARY_SOFT : (row % 2 == 0 ? Theme.BG_CARD : Theme.BG_SUBTLE);

            JPanel cell = new JPanel(new java.awt.GridBagLayout());
            cell.setBackground(rowBg);
            JLabel badge = new JLabel(txt) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(pillBg);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            badge.setFont(Theme.FONT_TAG);
            badge.setForeground(pillFg);
            badge.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
            cell.add(badge);
            return cell;
        }
    }
}
