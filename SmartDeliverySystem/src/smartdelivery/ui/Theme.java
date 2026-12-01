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
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Modern bespoke color palette (Charcoal, Teal-Emerald, Warm Coral)
 * and custom-painted rounded UI components.
 */
public final class Theme {

    private Theme() {}

    // Cool Charcoal + Teal + Warm Coral Logistics Theme
    public static final Color BG_APP = new Color(244, 245, 247);        // Soft warm-cool grey
    public static final Color BG_CARD = Color.WHITE;
    public static final Color BG_SIDEBAR = new Color(24, 24, 27);       // Deep zinc/charcoal
    public static final Color BG_SIDEBAR_HOVER = new Color(39, 39, 42);
    public static final Color BG_SUBTLE = new Color(249, 250, 251);
    public static final Color BORDER_LIGHT = new Color(228, 228, 231);

    public static final Color PRIMARY = new Color(13, 148, 136);        // Modern Teal
    public static final Color PRIMARY_DARK = new Color(15, 118, 110);
    public static final Color PRIMARY_SOFT = new Color(204, 251, 241);

    public static final Color ACCENT_CORAL = new Color(234, 88, 12);    // Warm Coral-Orange
    public static final Color ACCENT_CORAL_SOFT = new Color(255, 237, 213);

    public static final Color ACCENT_INDIGO = new Color(79, 70, 229);   // Deep Indigo
    public static final Color ACCENT_INDIGO_SOFT = new Color(224, 231, 255);

    public static final Color SUCCESS = new Color(22, 163, 74);
    public static final Color SUCCESS_SOFT = new Color(220, 252, 231);

    public static final Color WARNING = new Color(217, 119, 6);
    public static final Color WARNING_SOFT = new Color(254, 243, 199);

    public static final Color DANGER = new Color(220, 38, 38);
    public static final Color DANGER_SOFT = new Color(254, 226, 226);

    public static final Color SLATE = new Color(82, 82, 91);
    public static final Color TEXT_DARK = new Color(24, 24, 27);
    public static final Color TEXT_MUTED = new Color(113, 113, 122);

    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_TAG = new Font("Segoe UI", Font.BOLD, 11);

    /**
     * Custom JPanel with true anti-aliased rounded corners and subtle border.
     */
    public static class RoundedPanel extends JPanel {
        private final int radius;
        private final Color borderColor;

        public RoundedPanel(int radius, Color bg, Color borderColor) {
            this.radius = radius;
            this.borderColor = borderColor;
            setBackground(bg);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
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
        RoundedPanel panel = new RoundedPanel(18, BG_CARD, BORDER_LIGHT);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        return panel;
    }

    public static JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text) {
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
        btn.setFont(FONT_BOLD);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(9, 15, 9, 15));

        Color hover = bg.darker();
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { btn.setBackground(hover); }
            @Override public void mouseExited(MouseEvent e) { btn.setBackground(bg); }
        });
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
                g2.setColor(BORDER_LIGHT);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        field.setOpaque(false);
        field.setFont(FONT_BODY);
        field.setBackground(BG_SUBTLE);
        field.setForeground(TEXT_DARK);
        field.setBorder(BorderFactory.createEmptyBorder(7, 11, 7, 11));
        return field;
    }

    public static void styleCombo(JComboBox<?> combo) {
        combo.setFont(FONT_BODY);
        combo.setBackground(Color.WHITE);
        combo.setForeground(TEXT_DARK);
    }

    public static JLabel createSectionLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_SUBTITLE);
        lbl.setForeground(TEXT_DARK);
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
        table.setGridColor(new Color(244, 244, 245));
        table.setSelectionBackground(PRIMARY_SOFT);
        table.setSelectionForeground(TEXT_DARK);
        table.setShowVerticalLines(false);
        table.setFillsViewportHeight(true);
        table.setBackground(Color.WHITE);
        table.setIntercellSpacing(new Dimension(0, 1));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean sel,
                                                           boolean focus, int row, int col) {
                JLabel c = (JLabel) super.getTableCellRendererComponent(tbl, val, sel, focus, row, col);
                c.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                if (!sel) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : BG_SUBTLE);
                    c.setForeground(TEXT_DARK);
                }
                return c;
            }
        });

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_TAG);
        header.setBackground(BG_SUBTLE);
        header.setForeground(TEXT_MUTED);
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(header.getWidth(), 38));
    }

    public static JScrollPane wrapTable(JTable table) {
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(BORDER_LIGHT, 1, true));
        sp.getViewport().setBackground(Color.WHITE);
        return sp;
    }

    public static void setPadding(JComponent comp, int top, int left, int bottom, int right) {
        comp.setBorder(BorderFactory.createEmptyBorder(top, left, bottom, right));
    }
}
