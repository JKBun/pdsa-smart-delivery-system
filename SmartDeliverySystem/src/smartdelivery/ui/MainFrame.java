package smartdelivery.ui;

import smartdelivery.service.DeliveryManager;
import smartdelivery.ui.Theme.GradientPanel;
import smartdelivery.ui.Theme.RoundedPanel;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;

/**
 * Main application window with a gradient dark canvas and a floating bottom navigation dock.
 */
public class MainFrame extends JFrame {

    private final DeliveryManager manager = new DeliveryManager();
    private final DispatchPanel dispatchPanel;
    private final RouteMapPanel routeMapPanel;
    private final AnalyticsPanel analyticsPanel;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final List<DockNavButton> navItems = new ArrayList<>();

    public MainFrame() {
        setTitle("SwiftRoute — Smart Last-Mile Delivery & Dispatch");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1360, 860);
        setMinimumSize(new Dimension(1140, 740));
        setLocationRelativeTo(null);

        GradientPanel root = new GradientPanel();
        root.setLayout(new BorderLayout(0, 0));
        setContentPane(root);

        // Content Area (transparent so gradient shines through)
        analyticsPanel = new AnalyticsPanel(manager);
        dispatchPanel = new DispatchPanel(manager, this::refreshAll, analyticsPanel::refreshData);
        routeMapPanel = new RouteMapPanel(manager, this::refreshAll);

        contentPanel.setOpaque(false);
        contentPanel.add(dispatchPanel, "DISPATCH");
        contentPanel.add(routeMapPanel, "MAP");
        contentPanel.add(analyticsPanel, "ANALYTICS");
        root.add(contentPanel, BorderLayout.CENTER);

        // Floating Bottom Navigation Dock
        JPanel dockContainer = new JPanel(new BorderLayout());
        dockContainer.setOpaque(false);
        Theme.setPadding(dockContainer, 4, 20, 16, 20);

        RoundedPanel bottomDock = new RoundedPanel(20, Theme.BG_DOCK, Theme.BORDER_DARK, Theme.PRIMARY);
        bottomDock.setLayout(new BorderLayout(12, 0));
        Theme.setPadding(bottomDock, 10, 18, 10, 18);

        // Left: Brand Pill
        JPanel brandBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        brandBox.setOpaque(false);
        JLabel dot = Theme.createTagLabel("SR", Theme.PRIMARY, Color.WHITE);
        JLabel brandTitle = new JLabel("SwiftRoute");
        brandTitle.setFont(Theme.FONT_SUBTITLE);
        brandTitle.setForeground(Theme.TEXT_LIGHT);
        JLabel brandSub = new JLabel("Colombo Hub • PDSA-I");
        brandSub.setFont(Theme.FONT_SMALL);
        brandSub.setForeground(Theme.TEXT_MUTED);
        brandBox.add(dot);
        brandBox.add(brandTitle);
        brandBox.add(brandSub);
        bottomDock.add(brandBox, BorderLayout.WEST);

        // Center: Glowing Dock Nav Buttons
        JPanel navCenter = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        navCenter.setOpaque(false);
        navCenter.add(createNavButton("1. Dispatch & Queue", "DISPATCH", true));
        navCenter.add(createNavButton("2. Route Map & Detours", "MAP", false));
        navCenter.add(createNavButton("3. Features & Complexity", "ANALYTICS", false));
        bottomDock.add(navCenter, BorderLayout.CENTER);

        // Right: Active DS Pill
        JPanel rightBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 2));
        rightBox.setOpaque(false);
        rightBox.add(Theme.createTagLabel("6 Data Structures · 7+ Algorithms", Theme.BG_SUBTLE, Theme.TEXT_MUTED));
        bottomDock.add(rightBox, BorderLayout.EAST);

        dockContainer.add(bottomDock, BorderLayout.CENTER);
        root.add(dockContainer, BorderLayout.SOUTH);
    }

    private DockNavButton createNavButton(String label, String cardKey, boolean active) {
        DockNavButton btn = new DockNavButton(label, active);
        navItems.add(btn);
        btn.addActionListener(e -> {
            cardLayout.show(contentPanel, cardKey);
            for (DockNavButton item : navItems) {
                item.setActive(item == btn);
            }
        });
        return btn;
    }

    private static class DockNavButton extends JButton {
        private boolean active;

        DockNavButton(String text, boolean active) {
            super(text);
            this.active = active;
            setFont(Theme.FONT_BOLD);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
            setForeground(active ? Color.WHITE : Theme.TEXT_MUTED);
        }

        void setActive(boolean active) {
            this.active = active;
            setForeground(active ? Color.WHITE : Theme.TEXT_MUTED);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (active) {
                for (int i = 3; i >= 1; i--) {
                    g2.setColor(new Color(239, 68, 68, 28 * (4 - i)));
                    g2.fillRoundRect(3 - i, 3 - i, getWidth() - 2 * (3 - i), getHeight() - 2 * (3 - i), 14 + i, 14 + i);
                }
                g2.setColor(Theme.PRIMARY);
                g2.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 12, 12);
            } else {
                g2.setColor(Theme.BG_SUBTLE);
                g2.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 12, 12);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private void refreshAll() {
        dispatchPanel.refreshData();
        analyticsPanel.refreshData();
    }
}
