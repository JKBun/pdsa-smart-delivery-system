package smartdelivery.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Point2D;

/**
 * Dark Greyish-Black & Highlight Red theme with gradient backgrounds,
 * true rounded corners, and soft Java2D glow effects.
 */
public final class Theme {

    private Theme() {}

    // Greyish-Black Surfaces
    public static final Color BG_TOP = new Color(15, 17, 21);
    public static final Color BG_BOTTOM = new Color(24, 27, 34);
    public static final Color BG_CARD = new Color(26, 29, 37);
    public static final Color BG_SUBTLE = new Color(33, 37, 47);
    public static final Color BG_DOCK = new Color(18, 20, 26);
    public static final Color BORDER_DARK = new Color(48, 53, 66);

    // Highlight Red Primary + Complementary Accents
    public static final Color PRIMARY = new Color(239, 68, 68);         // Highlight Red
    public static final Color PRIMARY_DARK = new Color(220, 38, 38);
    public static final Color PRIMARY_GLOW = new Color(239, 68, 68, 70);
    public static final Color PRIMARY_SOFT = new Color(69, 24, 29);

    public static final Color ACCENT_CYAN = new Color(56, 189, 248);
    public static final Color ACCENT_CYAN_SOFT = new Color(22, 48, 66);

    public static final Color SUCCESS = new Color(34, 197, 94);
    public static final Color SUCCESS_SOFT = new Color(20, 56, 36);

    public static final Color WARNING = new Color(251, 191, 36);
    public static final Color WARNING_SOFT = new Color(66, 48, 18);

    public static final Color DANGER = new Color(248, 113, 113);
    public static final Color DANGER_SOFT = new Color(75, 25, 30);

    public static final Color SLATE = new Color(63, 68, 81);
    public static final Color TEXT_LIGHT = new Color(244, 244, 245);
    public static final Color TEXT_MUTED = new Color(156, 163, 175);

    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 21);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_TAG = new Font("Segoe UI", Font.BOLD, 11);

    /**
     * Dark gradient canvas with a subtle ambient highlight-red radial glow.
     */
    public static class GradientPanel extends JPanel {
        public GradientPanel() {
            setOpaque(true);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            GradientPaint gp = new GradientPaint(0, 0, BG_TOP, getWidth(), getHeight(), BG_BOTTOM);
            g2.setPaint(gp);
            g2.fillRect(0, 0, getWidth(), getHeight());

            // Subtle ambient red glow top-right
            float radius = Math.max(320f, getWidth() * 0.45f);
            RadialGradientPaint glow = new RadialGradientPaint(
                    new Point2D.Float(getWidth() * 0.85f, 40f),
                    radius,
                    new float[]{0f, 1f},
                    new Color[]{new Color(239, 68, 68, 34), new Color(239, 68, 68, 0)}
            );
            g2.setPaint(glow);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }

    /**
     * Rounded dark card with subtle border and optional soft glow.
     */
    public static class RoundedPanel extends JPanel {
        private final int radius;
        private final Color borderColor;
        private final Color glowColor;

        public RoundedPanel(int radius, Color bg, Color borderColor) {
            this(radius, bg, borderColor, null);
        }

        public RoundedPanel(int radius, Color bg, Color borderColor, Color glowColor) {
            this.radius = radius;
            this.borderColor = borderColor;
            this.glowColor = glowColor;
            setBackground(bg);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (glowColor != null) {
                for (int i = 4; i >= 1; i--) {
                    g2.setColor(new Color(glowColor.getRed(), glowColor.getGreen(), glowColor.getBlue(), 14 * (5 - i)));
                    g2.fillRoundRect(4 - i, 4 - i, getWidth() - 1 - 2 * (4 - i), getHeight() - 1 - 2 * (4 - i),
                            radius + i * 2, radius + i * 2);
                }
            }

            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static JPanel createCard() {
        RoundedPanel panel = new RoundedPanel(18, BG_CARD, BORDER_DARK);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        return panel;
    }

    public static JButton createButton(String text, Color bg) {
        return createButton(text, bg, false);
    }

    public static JButton createButton(String text, Color bg, boolean withGlow) {
        JButton btn = new JButton(text) {
            private boolean hovered = false;

            {
                addMouseListener(new MouseAdapter() {
                    @Override public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                    @Override public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                if (withGlow || hovered) {
                    for (int i = 3; i >= 1; i--) {
                        g2.setColor(new Color(bg.getRed(), bg.getGreen(), bg.getBlue(), (hovered ? 26 : 16) * (4 - i)));
                        g2.fillRoundRect(3 - i, 3 - i, getWidth() - 2 * (3 - i), getHeight() - 2 * (3 - i), 14 + i, 14 + i);
                    }
                }

                g2.setColor(hovered ? bg.brighter() : bg);
                g2.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FONT_BOLD);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
        return btn;
    }

    public static JTextField createRoundedField(String initialText) {
        JTextField field = new JTextField(initialText) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.setColor(BORDER_DARK);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        field.setOpaque(false);
        field.setFont(FONT_BODY);
        field.setBackground(BG_SUBTLE);
        field.setForeground(TEXT_LIGHT);
        field.setCaretColor(PRIMARY);
        field.setBorder(BorderFactory.createEmptyBorder(7, 11, 7, 11));
        return field;
    }

    public static void styleCombo(JComboBox<?> combo) {
        combo.setFont(FONT_BODY);
        combo.setBackground(BG_SUBTLE);
        combo.setForeground(TEXT_LIGHT);
    }

    public static JLabel createSectionLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_SUBTITLE);
        lbl.setForeground(TEXT_LIGHT);
        return lbl;
    }

    public static JLabel createFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_SMALL);
        lbl.setForeground(TEXT_MUTED);
        return lbl;
    }

    public static JLabel createTagLabel(String text, Color bg, Color fg) {
        JLabel lbl = new JLabel(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        lbl.setFont(FONT_TAG);
        lbl.setForeground(fg);
        lbl.setBackground(bg);
        lbl.setOpaque(false);
        lbl.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        return lbl;
    }

    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setRowHeight(36);
        table.setGridColor(new Color(38, 42, 54));
        table.setSelectionBackground(PRIMARY_SOFT);
        table.setSelectionForeground(TEXT_LIGHT);
        table.setShowVerticalLines(false);
        table.setFillsViewportHeight(true);
        table.setBackground(BG_CARD);
        table.setForeground(TEXT_LIGHT);
        table.setIntercellSpacing(new Dimension(0, 1));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean sel,
                                                           boolean focus, int row, int col) {
                JLabel c = (JLabel) super.getTableCellRendererComponent(tbl, val, sel, focus, row, col);
                c.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                if (!sel) {
                    c.setBackground(row % 2 == 0 ? BG_CARD : BG_SUBTLE);
                    c.setForeground(TEXT_LIGHT);
                } else {
                    c.setBackground(PRIMARY_SOFT);
                    c.setForeground(TEXT_LIGHT);
                }
                return c;
            }
        });

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_TAG);
        header.setBackground(BG_DOCK);
        header.setForeground(TEXT_MUTED);
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(header.getWidth(), 38));
    }

    public static JScrollPane wrapTable(JTable table) {
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(BORDER_DARK, 1, true));
        sp.getViewport().setBackground(BG_CARD);
        return sp;
    }

    public static void setPadding(JComponent comp, int top, int left, int bottom, int right) {
        comp.setBorder(BorderFactory.createEmptyBorder(top, left, bottom, right));
    }
}
