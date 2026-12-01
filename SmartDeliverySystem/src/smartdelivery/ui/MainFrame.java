package smartdelivery.ui;

import smartdelivery.service.DeliveryManager;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;
import java.awt.Color;

/**
 * Main application window for Smart Last-Mile Delivery & Dispatch Management System.
 */
public class MainFrame extends JFrame {

    private final DeliveryManager manager = new DeliveryManager();
    private final DispatchPanel dispatchPanel;
    private final RouteMapPanel routeMapPanel;
    private final AnalyticsPanel analyticsPanel;

    public MainFrame() {
        setTitle("Smart Last-Mile Delivery & Dispatch Management System — PDSA-I");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 780);
        setMinimumSize(new java.awt.Dimension(1060, 680));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Top Header Bar
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.BG_HEADER);
        Theme.setPadding(header, 14, 20, 14, 20);

        JLabel title = new JLabel("Smart Last-Mile Delivery & Dispatch Management System");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("NIBM HDSE | PDSA-I | 7+ Custom Algorithms (Dijkstra, BFS, Multi-Stop, Merge/Quick Sort, Binary Search, Min-Heap, Stack, HashMap)");
        subtitle.setFont(Theme.FONT_SMALL);
        subtitle.setForeground(new Color(148, 163, 184));

        JPanel titleBox = new JPanel(new BorderLayout(0, 2));
        titleBox.setOpaque(false);
        titleBox.add(title, BorderLayout.NORTH);
        titleBox.add(subtitle, BorderLayout.SOUTH);
        header.add(titleBox, BorderLayout.WEST);

        add(header, BorderLayout.NORTH);

        // Tabs
        analyticsPanel = new AnalyticsPanel(manager);
        dispatchPanel = new DispatchPanel(manager, this::refreshAll, analyticsPanel::refreshData);
        routeMapPanel = new RouteMapPanel(manager, this::refreshAll);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(Theme.FONT_BOLD);
        tabs.addTab("  1. Parcel Intake & Priority Dispatch  ", dispatchPanel);
        tabs.addTab("  2. Route Map & Multi-Stop Optimizer  ", routeMapPanel);
        tabs.addTab("  3. History & Complexity Analyzer  ", analyticsPanel);

        add(tabs, BorderLayout.CENTER);
    }

    private void refreshAll() {
        dispatchPanel.refreshData();
        analyticsPanel.refreshData();
    }
}
