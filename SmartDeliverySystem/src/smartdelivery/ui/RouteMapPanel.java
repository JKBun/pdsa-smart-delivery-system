package smartdelivery.ui;

import smartdelivery.algo.DeliveryAlgorithms;
import smartdelivery.algo.DeliveryAlgorithms.RouteResult;
import smartdelivery.ds.CityGraph.CityNode;
import smartdelivery.model.Parcel;
import smartdelivery.service.DeliveryManager;
import smartdelivery.ui.Theme.RoundedPanel;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

/**
 * Tab 2: Dark-mode Interactive City Road Network Map, Dijkstra's Shortest Path,
 * BFS Minimum-Hop Path, and Greedy Multi-Stop Route Optimizer with live Detour Rerouting.
 */
public class RouteMapPanel extends JPanel {

    private final DeliveryManager manager;
    private final Runnable onDataChanged;
    private final MapCanvas mapCanvas;

    private final JComboBox<String> startCombo = new JComboBox<>();
    private final JComboBox<String> endCombo = new JComboBox<>();
    private final JComboBox<String> algoCombo = new JComboBox<>(new String[]{
            "Dijkstra's Shortest Path", "BFS Minimum-Hop Path"
    });

    private final DefaultListModel<String> stopListModel = new DefaultListModel<>();
    private final JList<String> stopList = new JList<>(stopListModel);
    private final JTextArea routeOutput = new JTextArea(6, 20);

    private boolean lastWasMultiStop = false;

    public RouteMapPanel(DeliveryManager manager, Runnable onDataChanged) {
        this.manager = manager;
        this.onDataChanged = onDataChanged;
        this.mapCanvas = new MapCanvas(manager.getCityGraph());

        setLayout(new BorderLayout(16, 14));
        setOpaque(false);
        Theme.setPadding(this, 18, 20, 10, 20);

        // Top Page Header + Legend Pills
        JPanel topHeader = new JPanel(new BorderLayout());
        topHeader.setOpaque(false);
        JPanel titleStack = new JPanel(new BorderLayout(0, 2));
        titleStack.setOpaque(false);
        JLabel pageTitle = new JLabel("Route Map & Detour Optimizer");
        pageTitle.setFont(Theme.FONT_TITLE);
        pageTitle.setForeground(Theme.TEXT_LIGHT);
        JLabel pageSub = new JLabel("Click any road segment on the map to block / unblock it and test live rerouting");
        pageSub.setFont(Theme.FONT_SMALL);
        pageSub.setForeground(Theme.TEXT_MUTED);
        titleStack.add(pageTitle, BorderLayout.NORTH);
        titleStack.add(pageSub, BorderLayout.SOUTH);
        topHeader.add(titleStack, BorderLayout.WEST);

        JPanel legend = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        legend.setOpaque(false);
        legend.add(Theme.createTagLabel("● Hub", Theme.ACCENT_CYAN_SOFT, Theme.ACCENT_CYAN));
        legend.add(Theme.createTagLabel("● Stop", Theme.SUCCESS_SOFT, Theme.SUCCESS));
        legend.add(Theme.createTagLabel("● Route", Theme.PRIMARY_SOFT, Theme.PRIMARY));
        legend.add(Theme.createTagLabel("● Blocked", Theme.WARNING_SOFT, Theme.WARNING));
        topHeader.add(legend, BorderLayout.EAST);
        add(topHeader, BorderLayout.NORTH);

        // Map Card
        JPanel mapCard = Theme.createCard();
        mapCard.setLayout(new BorderLayout());
        mapCanvas.setBorder(BorderFactory.createLineBorder(Theme.BORDER_DARK, 1, true));
        mapCard.add(mapCanvas, BorderLayout.CENTER);
        add(mapCard, BorderLayout.CENTER);

        // Right Control Sidebar
        JPanel sideCard = Theme.createCard();
        sideCard.setLayout(new BoxLayout(sideCard, BoxLayout.Y_AXIS));
        sideCard.setPreferredSize(new Dimension(345, 0));

        for (CityNode n : manager.getCityGraph().getAllNodes()) {
            String item = n.getId() + " - " + n.getName();
            startCombo.addItem(item);
            endCombo.addItem(item);
            if (!"HUB".equals(n.getId())) {
                stopListModel.addElement(item);
            }
        }
        endCombo.setSelectedIndex(8);

        Theme.styleCombo(startCombo);
        Theme.styleCombo(endCombo);
        Theme.styleCombo(algoCombo);
        startCombo.setAlignmentX(Component.LEFT_ALIGNMENT);
        endCombo.setAlignmentX(Component.LEFT_ALIGNMENT);
        algoCombo.setAlignmentX(Component.LEFT_ALIGNMENT);

        sideCard.add(leftAlign(Theme.createSectionLabel("Single-Destination Route")));
        sideCard.add(Box.createVerticalStrut(4));
        sideCard.add(leftAlign(Theme.createTagLabel("Weighted Graph + Dijkstra / BFS", Theme.PRIMARY_SOFT, Theme.DANGER)));
        sideCard.add(Box.createVerticalStrut(8));

        sideCard.add(leftAlign(Theme.createFieldLabel("Start Node:")));
        sideCard.add(startCombo);
        sideCard.add(Box.createVerticalStrut(6));
        sideCard.add(leftAlign(Theme.createFieldLabel("Destination Node:")));
        sideCard.add(endCombo);
        sideCard.add(Box.createVerticalStrut(6));
        sideCard.add(leftAlign(Theme.createFieldLabel("Algorithm:")));
        sideCard.add(algoCombo);
        sideCard.add(Box.createVerticalStrut(8));

        JButton findBtn = Theme.createButton("Find Shortest Route", Theme.PRIMARY, true);
        findBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        findBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        findBtn.addActionListener(e -> runSingleRoute());
        sideCard.add(findBtn);

        sideCard.add(Box.createVerticalStrut(14));
        sideCard.add(leftAlign(Theme.createSectionLabel("Multi-Stop Optimizer")));
        sideCard.add(Box.createVerticalStrut(4));
        sideCard.add(leftAlign(Theme.createTagLabel("Greedy Nearest-Neighbor + Dijkstra", Theme.ACCENT_CYAN_SOFT, Theme.ACCENT_CYAN)));
        sideCard.add(Box.createVerticalStrut(6));

        stopList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        stopList.setFont(Theme.FONT_SMALL);
        stopList.setBackground(Theme.BG_SUBTLE);
        stopList.setForeground(Theme.TEXT_LIGHT);
        stopList.setSelectionBackground(Theme.PRIMARY_SOFT);
        stopList.setSelectionForeground(Theme.TEXT_LIGHT);
        JScrollPane stopScroll = new JScrollPane(stopList);
        stopScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        stopScroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER_DARK, 1, true));
        stopScroll.setPreferredSize(new Dimension(305, 110));
        sideCard.add(stopScroll);
        sideCard.add(Box.createVerticalStrut(8));

        JButton loadQueuedBtn = Theme.createButton("Select Queued Parcel Zones", Theme.SLATE);
        loadQueuedBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        loadQueuedBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        loadQueuedBtn.addActionListener(e -> selectQueuedZones());
        sideCard.add(loadQueuedBtn);
        sideCard.add(Box.createVerticalStrut(6));

        JButton multiBtn = Theme.createButton("Optimize Multi-Stop Route", Theme.PRIMARY, true);
        multiBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        multiBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        multiBtn.addActionListener(e -> runMultiStopRoute());
        sideCard.add(multiBtn);
        sideCard.add(Box.createVerticalStrut(6));

        JButton clearBlocksBtn = Theme.createButton("Clear All Roadblocks", Theme.SLATE);
        clearBlocksBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        clearBlocksBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        clearBlocksBtn.addActionListener(e -> {
            manager.getCityGraph().clearAllRoadblocks();
            rerunActiveRoute();
            onDataChanged.run();
        });
        sideCard.add(clearBlocksBtn);

        sideCard.add(Box.createVerticalStrut(12));
        RoundedPanel outWrap = new RoundedPanel(12, Theme.BG_SUBTLE, Theme.BORDER_DARK);
        outWrap.setLayout(new BorderLayout(0, 4));
        outWrap.setAlignmentX(Component.LEFT_ALIGNMENT);
        Theme.setPadding(outWrap, 10, 12, 10, 12);
        outWrap.add(Theme.createSectionLabel("Route Output"), BorderLayout.NORTH);
        routeOutput.setEditable(false);
        routeOutput.setLineWrap(true);
        routeOutput.setWrapStyleWord(true);
        routeOutput.setOpaque(false);
        routeOutput.setForeground(Theme.TEXT_LIGHT);
        routeOutput.setFont(Theme.FONT_SMALL);
        outWrap.add(routeOutput, BorderLayout.CENTER);
        sideCard.add(outWrap);

        add(sideCard, BorderLayout.EAST);

        mapCanvas.setOnRoadToggled(() -> {
            rerunActiveRoute();
            onDataChanged.run();
        });

        runSingleRoute();
    }

    private Component leftAlign(Component c) {
        if (c instanceof javax.swing.JComponent jc) jc.setAlignmentX(Component.LEFT_ALIGNMENT);
        return c;
    }

    private String getSelectedId(JComboBox<String> combo) {
        return ((String) combo.getSelectedItem()).split(" - ")[0];
    }

    private void runSingleRoute() {
        lastWasMultiStop = false;
        String start = getSelectedId(startCombo);
        String end = getSelectedId(endCombo);
        String algo = (String) algoCombo.getSelectedItem();

        RouteResult res = algo.startsWith("BFS")
                ? DeliveryAlgorithms.bfsMinimumHopPath(manager.getCityGraph(), start, end)
                : DeliveryAlgorithms.dijkstraShortestPath(manager.getCityGraph(), start, end);

        manager.logMetric(res.getMetrics());
        mapCanvas.setHighlightedRoute(res.getPathNodeIds(), List.of(end));
        displayResult(res);
    }

    private void selectQueuedZones() {
        List<Parcel> queued = manager.getActiveQueuedParcels();
        List<Integer> indices = new ArrayList<>();
        for (int i = 0; i < stopListModel.size(); i++) {
            String zoneId = stopListModel.get(i).split(" - ")[0];
            boolean match = queued.stream().anyMatch(p -> p.getDestinationNodeId().equals(zoneId));
            if (match) indices.add(i);
        }
        int[] arr = indices.stream().mapToInt(Integer::intValue).toArray();
        stopList.setSelectedIndices(arr);
        runMultiStopRoute();
    }

    private void runMultiStopRoute() {
        lastWasMultiStop = true;
        List<String> selected = stopList.getSelectedValuesList();
        if (selected.isEmpty()) {
            routeOutput.setText("Select 1 or more stop zones above, or click 'Select Queued Parcel Zones'.");
            return;
        }
        List<String> stops = new ArrayList<>();
        for (String s : selected) stops.add(s.split(" - ")[0]);
        String start = getSelectedId(startCombo);
        RouteResult res = DeliveryAlgorithms.greedyMultiStopRoute(manager.getCityGraph(), start, stops);
        manager.logMetric(res.getMetrics());
        mapCanvas.setHighlightedRoute(res.getPathNodeIds(), stops);
        displayResult(res);
    }

    private void rerunActiveRoute() {
        if (lastWasMultiStop) runMultiStopRoute();
        else runSingleRoute();
    }

    private void displayResult(RouteResult res) {
        if (!res.isReachable()) {
            routeOutput.setText("UNREACHABLE! Roadblocks cut off one or more destinations.\n"
                    + "Algorithm: " + res.getMetrics().getAlgorithmName() + "\n"
                    + "Complexity: " + res.getMetrics().getTimeComplexity());
            return;
        }
        routeOutput.setText(
                "Algorithm: " + res.getMetrics().getAlgorithmName() + "\n"
                + "Path: " + String.join(" -> ", res.getPathNodeIds()) + "\n"
                + String.format("Total Distance: %.1f km\n", res.getTotalDistanceKm())
                + "Time Complexity: " + res.getMetrics().getTimeComplexity() + "\n"
                + "Execution: " + res.getMetrics().getDurationFormatted()
        );
    }
}
