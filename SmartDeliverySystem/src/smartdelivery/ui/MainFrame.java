package smartdelivery.ui;

import smartdelivery.service.DeliveryManager;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

/**
 * Main application window with modern segmented top navigation.
 */
public class MainFrame extends JFrame {

    private final DeliveryManager manager = new DeliveryManager();
    private final DispatchPanel dispatchPanel;
    private final RouteMapPanel routeMapPanel;
    private final AnalyticsPanel analyticsPanel;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final List<JButton> navButtons = new ArrayList<>();

    public MainFrame() {
        setTitle("Smart Last-Mile Delivery & Dispatch Management System — PDSA-I");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1340, 820);
        setMinimumSize(new java.awt.Dimension(1120, 700));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Top Header + Segmented Navigation
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Theme.BG_HEADER);
        Theme.setPadding(topBar, 14, 22, 14, 22);

        JLabel title = new JLabel("Smart Last-Mile Delivery & Dispatch");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("NIBM HDSE • PDSA-I • Graph, Min-Heap, Queue, Stack, HashMap, LinkedList, Sorting & Searching");
        subtitle.setFont(Theme.FONT_SMALL);
        subtitle.setForeground(new Color(148, 163, 184));

        JPanel titleBox = new JPanel(new BorderLayout(0, 3));
        titleBox.setOpaque(false);
        titleBox.add(title, BorderLayout.NORTH);
        titleBox.add(subtitle, BorderLayout.SOUTH);
        topBar.add(titleBox, BorderLayout.WEST);

        JPanel navBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        navBar.setOpaque(false);
        navBar.add(createNavButton("1. Dispatch & Queue", "DISPATCH", true));
        navBar.add(createNavButton("2. Route Map & Detours", "MAP", false));
        navBar.add(createNavButton("3. Features & Complexity", "ANALYTICS", false));
        topBar.add(navBar, BorderLayout.EAST);

        add(topBar, BorderLayout.NORTH);

        // Content Cards
        analyticsPanel = new AnalyticsPanel(manager);
        dispatchPanel = new DispatchPanel(manager, this::refreshAll, analyticsPanel::refreshData);
        routeMapPanel = new RouteMapPanel(manager, this::refreshAll);

        contentPanel.add(dispatchPanel, "DISPATCH");
        contentPanel.add(routeMapPanel, "MAP");
        contentPanel.add(analyticsPanel, "ANALYTICS");
        add(contentPanel, BorderLayout.CENTER);
    }

    private JButton createNavButton(String label, String cardKey, boolean active) {
        JButton btn = new JButton(label);
        btn.setFont(Theme.FONT_BOLD);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        styleNavButton(btn, active);
        navButtons.add(btn);

        btn.addActionListener(e -> {
            cardLayout.show(contentPanel, cardKey);
            for (JButton b : navButtons) {
                styleNavButton(b, b == btn);
            }
        });
        return btn;
    }

    private void styleNavButton(JButton btn, boolean active) {
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        if (active) {
            btn.setBackground(Theme.PRIMARY);
            btn.setForeground(Color.WHITE);
        } else {
            btn.setBackground(new Color(30, 41, 59));
            btn.setForeground(new Color(203, 213, 225));
        }
    }

    private void refreshAll() {
        dispatchPanel.refreshData();
        analyticsPanel.refreshData();
    }
}
