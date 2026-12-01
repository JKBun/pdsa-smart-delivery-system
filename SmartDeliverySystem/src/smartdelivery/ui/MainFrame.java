package smartdelivery.ui;

import smartdelivery.service.DeliveryManager;
import smartdelivery.ui.Theme.RoundedPanel;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;

/**
 * Main application window with a modern left vertical navigation rail.
 */
public class MainFrame extends JFrame {

    private final DeliveryManager manager = new DeliveryManager();
    private final DispatchPanel dispatchPanel;
    private final RouteMapPanel routeMapPanel;
    private final AnalyticsPanel analyticsPanel;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final List<NavItem> navItems = new ArrayList<>();

    public MainFrame() {
        setTitle("SwiftRoute — Smart Last-Mile Delivery & Dispatch");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1360, 840);
        setMinimumSize(new Dimension(1140, 720));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Left Vertical Sidebar
        JPanel sidebar = new JPanel();
        sidebar.setBackground(Theme.BG_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(245, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        Theme.setPadding(sidebar, 22, 16, 20, 16);

        // Brand Header
        RoundedPanel brandBadge = new RoundedPanel(14, Theme.PRIMARY, null);
        brandBadge.setLayout(new BorderLayout());
        brandBadge.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        brandBadge.setAlignmentX(Component.LEFT_ALIGNMENT);
        Theme.setPadding(brandBadge, 12, 14, 12, 14);

        JLabel brandTitle = new JLabel("SwiftRoute");
        brandTitle.setFont(Theme.FONT_TITLE);
        brandTitle.setForeground(Color.WHITE);
        JLabel brandSub = new JLabel("Colombo Hub • PDSA-I");
        brandSub.setFont(Theme.FONT_SMALL);
        brandSub.setForeground(Theme.PRIMARY_SOFT);
        brandBadge.add(brandTitle, BorderLayout.NORTH);
        brandBadge.add(brandSub, BorderLayout.SOUTH);

        sidebar.add(brandBadge);
        sidebar.add(Box.createVerticalStrut(26));

        JLabel navLabel = new JLabel("WORKSPACE");
        navLabel.setFont(Theme.FONT_TAG);
        navLabel.setForeground(Theme.TEXT_MUTED);
        navLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        Theme.setPadding(navLabel, 0, 8, 6, 0);
        sidebar.add(navLabel);

        sidebar.add(createNavButton("Dispatch & Queue", "DISPATCH", true));
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(createNavButton("Route Map & Detours", "MAP", false));
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(createNavButton("Features & Complexity", "ANALYTICS", false));

        sidebar.add(Box.createVerticalGlue());

        // Bottom Hub Info Card
        RoundedPanel infoCard = new RoundedPanel(14, Theme.BG_SIDEBAR_HOVER, null);
        infoCard.setLayout(new BoxLayout(infoCard, BoxLayout.Y_AXIS));
        infoCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 108));
        Theme.setPadding(infoCard, 12, 14, 12, 14);

        JLabel infoTitle = new JLabel("Active Structures");
        infoTitle.setFont(Theme.FONT_TAG);
        infoTitle.setForeground(Theme.PRIMARY_SOFT);
        JLabel infoBody = new JLabel("<html>Graph · Min-Heap · Stack<br>Queue · HashMap · LinkedList<br>7+ Custom Algorithms</html>");
        infoBody.setFont(Theme.FONT_SMALL);
        infoBody.setForeground(new Color(161, 161, 170));
        infoCard.add(infoTitle);
        infoCard.add(Box.createVerticalStrut(4));
        infoCard.add(infoBody);
        sidebar.add(infoCard);

        add(sidebar, BorderLayout.WEST);

        // Content Area
        analyticsPanel = new AnalyticsPanel(manager);
        dispatchPanel = new DispatchPanel(manager, this::refreshAll, analyticsPanel::refreshData);
        routeMapPanel = new RouteMapPanel(manager, this::refreshAll);

        contentPanel.setBackground(Theme.BG_APP);
        contentPanel.add(dispatchPanel, "DISPATCH");
        contentPanel.add(routeMapPanel, "MAP");
        contentPanel.add(analyticsPanel, "ANALYTICS");
        add(contentPanel, BorderLayout.CENTER);
    }

    private NavItem createNavButton(String label, String cardKey, boolean active) {
        NavItem btn = new NavItem(label, active);
        navItems.add(btn);
        btn.addActionListener(e -> {
            cardLayout.show(contentPanel, cardKey);
            for (NavItem item : navItems) {
                item.setActive(item == btn);
            }
        });
        return btn;
    }

    private static class NavItem extends JButton {
        private boolean active;

        NavItem(String text, boolean active) {
            super(text);
            this.active = active;
            setFont(Theme.FONT_BOLD);
            setHorizontalAlignment(SwingConstants.LEFT);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
            updateColors();
        }

        void setActive(boolean active) {
            this.active = active;
            updateColors();
            repaint();
        }

        private void updateColors() {
            setForeground(active ? Color.WHITE : new Color(161, 161, 170));
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (active) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.PRIMARY);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }

    private void refreshAll() {
        dispatchPanel.refreshData();
        analyticsPanel.refreshData();
    }
}
