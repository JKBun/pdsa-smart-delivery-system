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
 * Interactive 2D City Road Network Map rendered with Java2D.
 * Users can click any road segment to toggle a roadblock and trigger live rerouting.
 */
public class MapCanvas extends JPanel {

    private final CityGraph graph;
    private List<String> highlightedPath = new ArrayList<>();
    private Set<String> stopNodeIds = new HashSet<>();
    private Runnable onRoadToggled;

    public MapCanvas(CityGraph graph) {
        this.graph = graph;
        setBackground(new Color(248, 250, 252));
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

        // Subtle grid background
        g2.setColor(new Color(236, 241, 248));
        for (int x = 0; x < getWidth(); x += 40) g2.drawLine(x, 0, x, getHeight());
        for (int y = 0; y < getHeight(); y += 40) g2.drawLine(0, y, getWidth(), y);

        // Draw edges
        for (RoadEdge edge : graph.getAllEdges()) {
            Point a = toScreen(graph.getNode(edge.getFromId()));
            Point b = toScreen(graph.getNode(edge.getToId()));
            boolean inPath = isEdgeInHighlightedPath(edge);

            if (edge.isBlocked()) {
                g2.setColor(Theme.DANGER);
                g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL,
                        0, new float[]{8, 6}, 0));
            } else if (inPath) {
                g2.setColor(Theme.PRIMARY);
                g2.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            } else {
                g2.setColor(new Color(148, 163, 184));
                g2.setStroke(new BasicStroke(2.2f));
            }
            g2.drawLine(a.x, a.y, b.x, b.y);

            // Edge weight pill
            int mx = (a.x + b.x) / 2;
            int my = (a.y + b.y) / 2;
            String label = edge.isBlocked() ? "BLOCKED" : String.format("%.1f km", edge.getDistanceKm());
            g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
            FontMetrics fm = g2.getFontMetrics();
            int lw = fm.stringWidth(label) + 10;
            int lh = 16;

            g2.setColor(edge.isBlocked() ? new Color(254, 226, 226) : Color.WHITE);
            g2.fillRoundRect(mx - lw / 2, my - lh / 2, lw, lh, 8, 8);
            g2.setColor(edge.isBlocked() ? Theme.DANGER : (inPath ? Theme.PRIMARY : Theme.TEXT_MUTED));
            g2.drawRoundRect(mx - lw / 2, my - lh / 2, lw, lh, 8, 8);
            g2.drawString(label, mx - fm.stringWidth(label) / 2, my + 4);
        }

        // Draw nodes
        for (CityNode node : graph.getAllNodes()) {
            Point p = toScreen(node);
            boolean isHub = "HUB".equals(node.getId());
            boolean isStop = stopNodeIds.contains(node.getId());
            boolean isInPath = highlightedPath.contains(node.getId());

            int r = isHub ? 20 : 16;
            Color fill = isHub ? Theme.ACCENT_INDIGO : (isStop ? Theme.SUCCESS : (isInPath ? Theme.PRIMARY : Color.WHITE));
            Color border = isHub ? Theme.ACCENT_INDIGO : (isStop ? Theme.SUCCESS : Theme.PRIMARY);

            g2.setColor(new Color(0, 0, 0, 25));
            g2.fillOval(p.x - r + 2, p.y - r + 3, r * 2, r * 2);

            g2.setColor(fill);
            g2.fillOval(p.x - r, p.y - r, r * 2, r * 2);
            g2.setStroke(new BasicStroke(2.5f));
            g2.setColor(border);
            g2.drawOval(p.x - r, p.y - r, r * 2, r * 2);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            g2.setColor((isHub || isStop || isInPath) ? Color.WHITE : Theme.TEXT_DARK);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(node.getId(), p.x - fm.stringWidth(node.getId()) / 2, p.y + 4);

            // City zone name below node
            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            g2.setColor(Theme.TEXT_DARK);
            fm = g2.getFontMetrics();
            g2.drawString(node.getName(), p.x - fm.stringWidth(node.getName()) / 2, p.y + r + 15);
        }

        // Map hint
        g2.setFont(Theme.FONT_SMALL);
        g2.setColor(Theme.TEXT_MUTED);
        g2.drawString("Tip: Click any road segment to block / unblock it and test live detour rerouting.", 14, getHeight() - 10);
        g2.dispose();
    }
}
