package smartdelivery.ui;

import smartdelivery.algo.DeliveryAlgorithms;
import smartdelivery.algo.DeliveryAlgorithms.RouteResult;
import smartdelivery.ds.CityGraph.CityNode;
import smartdelivery.model.Parcel;
import smartdelivery.service.DeliveryManager;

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
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

/**
 * Tab 2: Interactive City Road Network Map, Dijkstra's Shortest Path,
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

        setLayout(new BorderLayout(14, 14));
        setBackground(Theme.BG_APP);
        Theme.setPadding(this, 16, 16, 16, 16);

        // Map Card + Legend
        JPanel mapCard = Theme.createCard();
        mapCard.setLayout(new BorderLayout(0, 10));

        JPanel mapHeader = new JPanel(new BorderLayout());
        mapHeader.setOpaque(false);
        mapHeader.add(Theme.createSectionLabel("Interactive City Delivery Network (Click Any Road to Block / Unblock)"), BorderLayout.WEST);

        JPanel legend = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        legend.setOpaque(false);
        legend.add(legendDot("Hub", Theme.PURPLE));
        legend.add(legendDot("Stop", Theme.SUCCESS));
        legend.add(legendDot("Route", Theme.PRIMARY));
        legend.add(legendDot("Blocked", Theme.DANGER));
        mapHeader.add(legend, BorderLayout.EAST);

        mapCard.add(mapHeader, BorderLayout.NORTH);
        mapCanvas.setBorder(BorderFactory.createLineBorder(Theme.BORDER_LIGHT, 1, true));
        mapCard.add(mapCanvas, BorderLayout.CENTER);
        add(mapCard, BorderLayout.CENTER);

        // Right Control Sidebar
        JPanel sideCard = Theme.createCard();
        sideCard.setLayout(new BoxLayout(sideCard, BoxLayout.Y_AXIS));
        sideCard.setPreferredSize(new Dimension(350, 0));

        for (CityNode n : manager.getCityGraph().getAllNodes()) {
            String item = n.getId() + " - " + n.getName();
            startCombo.addItem(item);
            endCombo.addItem(item);
            if (!"HUB".equals(n.getId())) {
                stopListModel.addElement(item);
            }
        }
        endCombo.setSelectedIndex(8); // Z8

        Theme.styleCombo(startCombo);
        Theme.styleCombo(endCombo);
        Theme.styleCombo(algoCombo);
        startCombo.setAlignmentX(Component.LEFT_ALIGNMENT);
        endCombo.setAlignmentX(Component.LEFT_ALIGNMENT);
        algoCombo.setAlignmentX(Component.LEFT_ALIGNMENT);

        sideCard.add(leftAlign(Theme.createSectionLabel("Single-Destination Routing")));
        sideCard.add(Box.createVerticalStrut(4));
        sideCard.add(leftAlign(Theme.createTagLabel("Uses: Weighted Graph + Dijkstra / BFS")));
        sideCard.add(Box.createVerticalStrut(8));

        sideCard.add(leftAlign(new JLabel("Start Node:")));
        sideCard.add(startCombo);
        sideCard.add(Box.createVerticalStrut(6));
        sideCard.add(leftAlign(new JLabel("Destination Node:")));
        sideCard.add(endCombo);
        sideCard.add(Box.createVerticalStrut(6));
        sideCard.add(leftAlign(new JLabel("Algorithm:")));
        sideCard.add(algoCombo);
        sideCard.add(Box.createVerticalStrut(8));

        JButton findBtn = Theme.createButton("Find Shortest Route", Theme.PRIMARY);
        findBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        findBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        findBtn.addActionListener(e -> runSingleRoute());
        sideCard.add(findBtn);

        sideCard.add(Box.createVerticalStrut(14));
        sideCard.add(leftAlign(Theme.createSectionLabel("Multi-Stop Optimizer")));
        sideCard.add(Box.createVerticalStrut(4));
        sideCard.add(leftAlign(Theme.createTagLabel("Uses: Greedy Nearest-Neighbor + Dijkstra")));
        sideCard.add(Box.createVerticalStrut(6));

        stopList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        stopList.setFont(Theme.FONT_SMALL);
        JScrollPane stopScroll = new JScrollPane(stopList);
        stopScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        stopScroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER_LIGHT, 1, true));
        stopScroll.setPreferredSize(new Dimension(310, 115));
        sideCard.add(stopScroll);
        sideCard.add(Box.createVerticalStrut(8));

        JButton loadQueuedBtn = Theme.createButton("Select Queued Parcel Zones", Theme.PURPLE);
        loadQueuedBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        loadQueuedBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        loadQueuedBtn.addActionListener(e -> selectQueuedZones());
        sideCard.add(loadQueuedBtn);
        sideCard.add(Box.createVerticalStrut(6));

        JButton multiBtn = Theme.createButton("Optimize Multi-Stop Route", Theme.SUCCESS);
        multiBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        multiBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        multiBtn.addActionListener(e -> runMultiStopRoute());
        sideCard.add(multiBtn);
        sideCard.add(Box.createVerticalStrut(6));

        JButton clearBlocksBtn = Theme.createButton("Clear All Roadblocks", Theme.DANGER);
        clearBlocksBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        clearBlocksBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        clearBlocksBtn.addActionListener(e -> {
            manager.getCityGraph().clearAllRoadblocks();
            rerunActiveRoute();
            onDataChanged.run();
        });
        sideCard.add(clearBlocksBtn);

        sideCard.add(Box.createVerticalStrut(12));
        sideCard.add(leftAlign(Theme.createSectionLabel("Route & Complexity Output")));
        sideCard.add(Box.createVerticalStrut(4));
        routeOutput.setEditable(false);
        routeOutput.setLineWrap(true);
        routeOutput.setWrapStyleWord(true);
        routeOutput.setFont(Theme.FONT_SMALL);
        routeOutput.setBackground(Theme.BG_SUBTLE);
        JScrollPane outScroll = new JScrollPane(routeOutput);
        outScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        outScroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER_LIGHT, 1, true));
        sideCard.add(outScroll);

        add(sideCard, BorderLayout.EAST);

        mapCanvas.setOnRoadToggled(() -> {
            rerunActiveRoute();
            onDataChanged.run();
        });

        runSingleRoute();
    }

    private Component leftAlign(Component c) {
        if (c instanceof javax.swing.JComponent jc) {
            jc.setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        return c;
    }

    private JLabel legendDot(String text, Color color) {
        JLabel lbl = new JLabel("● " + text);
        lbl.setFont(Theme.FONT_TAG);
        lbl.setForeground(color);
        return lbl;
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
        for (String s : selected) {
            stops.add(s.split(" - ")[0]);
        }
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
            routeOutput.setText("UNREACHABLE!\nRoadblocks cut off one or more destinations.\n"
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
