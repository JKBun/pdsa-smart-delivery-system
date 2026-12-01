package smartdelivery.ui;

import smartdelivery.ds.CityGraph;
import smartdelivery.ds.CityGraph.CityNode;
import smartdelivery.ds.CityGraph.RoadEdge;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Line2D;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Interactive dark-mode 2D City Road Network Map with glowing route highlights.
 */
public class MapCanvas extends JPanel {

    private final CityGraph graph;
    private List<String> highlightedPath = new ArrayList<>();
    private Set<String> stopNodeIds = new HashSet<>();
    private Runnable onRoadToggled;

    public MapCanvas(CityGraph graph) {
        this.graph = graph;
        setBackground(Theme.BG_TOP);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                RoadEdge clicked = findEdgeNear(e.getPoint());
                if (clicked != null) {
                    clicked.setBlocked(!clicked.isBlocked());
                    repaint();
                    if (onRoadToggled != null) {
                        onRoadToggled.run();
                    }
                }
            }
        });
    }

    public void setOnRoadToggled(Runnable onRoadToggled) {
        this.onRoadToggled = onRoadToggled;
    }

    public void setHighlightedRoute(List<String> path, List<String> stops) {
        this.highlightedPath = path != null ? new ArrayList<>(path) : new ArrayList<>();
        this.stopNodeIds = stops != null ? new HashSet<>(stops) : new HashSet<>();
        repaint();
    }

    private Point toScreen(CityNode node) {
        int pad = 55;
        int w = Math.max(200, getWidth() - pad * 2);
        int h = Math.max(200, getHeight() - pad * 2);
        int sx = pad + (int) ((node.getX() / 960.0) * w);
        int sy = pad + (int) ((node.getY() / 600.0) * h);
        return new Point(sx, sy);
    }

    private RoadEdge findEdgeNear(Point p) {
        RoadEdge closest = null;
        double minDist = 14.0;
        for (RoadEdge edge : graph.getAllEdges()) {
            Point a = toScreen(graph.getNode(edge.getFromId()));
            Point b = toScreen(graph.getNode(edge.getToId()));
            double d = Line2D.ptSegDist(a.x, a.y, b.x, b.y, p.x, p.y);
            if (d < minDist) {
                minDist = d;
                closest = edge;
            }
        }
        return closest;
    }

    private boolean isEdgeInHighlightedPath(RoadEdge edge) {
        for (int i = 0; i < highlightedPath.size() - 1; i++) {
            String u = highlightedPath.get(i);
            String v = highlightedPath.get(i + 1);
            if ((edge.getFromId().equals(u) && edge.getToId().equals(v)) ||
                (edge.getFromId().equals(v) && edge.getToId().equals(u))) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Subtle dark grid
        g2.setColor(new Color(28, 32, 42));
        for (int x = 0; x < getWidth(); x += 40) g2.drawLine(x, 0, x, getHeight());
        for (int y = 0; y < getHeight(); y += 40) g2.drawLine(0, y, getWidth(), y);

        // Draw edges
        for (RoadEdge edge : graph.getAllEdges()) {
            Point a = toScreen(graph.getNode(edge.getFromId()));
            Point b = toScreen(graph.getNode(edge.getToId()));
            boolean inPath = isEdgeInHighlightedPath(edge);

            if (edge.isBlocked()) {
                g2.setColor(Theme.WARNING);
                g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL,
                        0, new float[]{8, 6}, 0));
                g2.drawLine(a.x, a.y, b.x, b.y);
            } else if (inPath) {
                // Soft highlight-red glow halo behind active route
                g2.setColor(new Color(239, 68, 68, 55));
                g2.setStroke(new BasicStroke(12f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(a.x, a.y, b.x, b.y);

                g2.setColor(Theme.PRIMARY);
                g2.setStroke(new BasicStroke(4.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(a.x, a.y, b.x, b.y);
            } else {
                g2.setColor(new Color(58, 65, 82));
                g2.setStroke(new BasicStroke(2.2f));
                g2.drawLine(a.x, a.y, b.x, b.y);
            }

            // Edge weight pill
            int mx = (a.x + b.x) / 2;
            int my = (a.y + b.y) / 2;
            String label = edge.isBlocked() ? "BLOCKED" : String.format("%.1f km", edge.getDistanceKm());
            g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
            FontMetrics fm = g2.getFontMetrics();
            int lw = fm.stringWidth(label) + 12;
            int lh = 18;

            g2.setColor(edge.isBlocked() ? Theme.WARNING_SOFT : Theme.BG_CARD);
            g2.fillRoundRect(mx - lw / 2, my - lh / 2, lw, lh, 9, 9);
            g2.setColor(edge.isBlocked() ? Theme.WARNING : (inPath ? Theme.PRIMARY : Theme.BORDER_DARK));
            g2.drawRoundRect(mx - lw / 2, my - lh / 2, lw, lh, 9, 9);
            g2.setColor(edge.isBlocked() ? Theme.WARNING : (inPath ? Theme.TEXT_LIGHT : Theme.TEXT_MUTED));
            g2.drawString(label, mx - fm.stringWidth(label) / 2, my + 4);
        }

        // Draw nodes with subtle glow
        for (CityNode node : graph.getAllNodes()) {
            Point p = toScreen(node);
            boolean isHub = "HUB".equals(node.getId());
            boolean isStop = stopNodeIds.contains(node.getId());
            boolean isInPath = highlightedPath.contains(node.getId());

            int r = isHub ? 20 : 16;
            Color fill = isHub ? Theme.ACCENT_CYAN : (isStop ? Theme.SUCCESS : (isInPath ? Theme.PRIMARY : Theme.BG_SUBTLE));
            Color border = isHub ? Theme.ACCENT_CYAN : (isStop ? Theme.SUCCESS : (isInPath ? Theme.PRIMARY : Theme.BORDER_DARK));

            if (isHub || isStop || isInPath) {
                g2.setColor(new Color(fill.getRed(), fill.getGreen(), fill.getBlue(), 55));
                g2.fillOval(p.x - r - 6, p.y - r - 6, (r + 6) * 2, (r + 6) * 2);
            }

            g2.setColor(fill);
            g2.fillOval(p.x - r, p.y - r, r * 2, r * 2);
            g2.setStroke(new BasicStroke(2.2f));
            g2.setColor(border);
            g2.drawOval(p.x - r, p.y - r, r * 2, r * 2);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            g2.setColor((isHub || isStop || isInPath) ? Color.WHITE : Theme.TEXT_LIGHT);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(node.getId(), p.x - fm.stringWidth(node.getId()) / 2, p.y + 4);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            g2.setColor(Theme.TEXT_MUTED);
            fm = g2.getFontMetrics();
            g2.drawString(node.getName(), p.x - fm.stringWidth(node.getName()) / 2, p.y + r + 15);
        }

        g2.setFont(Theme.FONT_SMALL);
        g2.setColor(Theme.TEXT_MUTED);
        g2.drawString("Tip: Click any road segment to block / unblock it and test live detour rerouting.", 14, getHeight() - 10);
        g2.dispose();
    }
}
