package manajemenkos.util;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.Timer;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

public class UITheme {
    public static final Color BG_LIGHT = new Color(240, 253, 250);
    public static final Color CARD_BG = Color.WHITE;
    public static final Color PRIMARY = new Color(20, 184, 166);
    public static final Color PRIMARY_HOVER = new Color(13, 148, 136);
    public static final Color SECONDARY_BG = new Color(204, 251, 241);
    public static final Color SECONDARY_HOVER = new Color(153, 246, 228);
    public static final Color TEXT_DARK = new Color(15, 23, 42);
    public static final Color TEXT_MUTED = new Color(100, 116, 139);
    public static final Color BORDER_COLOR = new Color(153, 246, 228);

    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_REGULAR = new Font("Segoe UI", Font.PLAIN, 13);

    private UITheme() {
    }

    public static JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD);
        btn.setForeground(Color.WHITE);
        btn.setBackground(PRIMARY);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width + 24, 36));
        attachHoverAnimation(btn, PRIMARY, PRIMARY_HOVER);
        return btn;
    }

    public static JButton createSecondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD);
        btn.setForeground(PRIMARY_HOVER);
        btn.setBackground(SECONDARY_BG);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width + 20, 36));
        attachHoverAnimation(btn, SECONDARY_BG, SECONDARY_HOVER);
        return btn;
    }

    private static void attachHoverAnimation(JButton btn, Color normal, Color hover) {
        btn.addMouseListener(new MouseAdapter() {
            private Timer timer;
            private float progress = 0f;

            @Override
            public void mouseEntered(MouseEvent e) {
                animate(true);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                animate(false);
            }

            private void animate(boolean entering) {
                if (timer != null && timer.isRunning()) {
                    timer.stop();
                }
                timer = new Timer(15, evt -> {
                    progress += entering ? 0.15f : -0.15f;
                    if (progress >= 1f) {
                        progress = 1f;
                        ((Timer) evt.getSource()).stop();
                    } else if (progress <= 0f) {
                        progress = 0f;
                        ((Timer) evt.getSource()).stop();
                    }
                    int r = (int) (normal.getRed() + (hover.getRed() - normal.getRed()) * progress);
                    int g = (int) (normal.getGreen() + (hover.getGreen() - normal.getGreen()) * progress);
                    int b = (int) (normal.getBlue() + (hover.getBlue() - normal.getBlue()) * progress);
                    btn.setBackground(new Color(r, g, b));
                });
                timer.start();
            }
        });
    }

    public static void styleTextField(JTextField field) {
        field.setFont(FONT_REGULAR);
        field.setForeground(TEXT_DARK);
        field.setBackground(Color.WHITE);
        Border normalBorder = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        );
        Border focusBorder = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(PRIMARY, 2),
            BorderFactory.createEmptyBorder(5, 9, 5, 9)
        );
        field.setBorder(normalBorder);
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(focusBorder);
            }

            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(normalBorder);
            }
        });
    }

    public static void styleComboBox(JComboBox<?> combo) {
        combo.setFont(FONT_REGULAR);
        combo.setBackground(Color.WHITE);
        combo.setForeground(TEXT_DARK);
    }

    public static void styleTable(JTable table) {
        table.setFont(FONT_REGULAR);
        table.setForeground(TEXT_DARK);
        table.setRowHeight(30);
        table.setShowVerticalLines(false);
        table.setGridColor(SECONDARY_BG);
        table.setSelectionBackground(SECONDARY_BG);
        table.setSelectionForeground(TEXT_DARK);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_BOLD);
        header.setBackground(PRIMARY);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(header.getWidth(), 34));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : BG_LIGHT);
                }
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return c;
            }
        });
    }

    public static void fadeIn(JFrame frame) {
        if (!frame.isUndecorated()) {
            frame.setVisible(true);
            return;
        }
        try {
            frame.setOpacity(0f);
            frame.setVisible(true);
            Timer timer = new Timer(20, null);
            timer.addActionListener(e -> {
                float opacity = frame.getOpacity() + 0.08f;
                if (opacity >= 1f) {
                    frame.setOpacity(1f);
                    timer.stop();
                } else {
                    frame.setOpacity(opacity);
                }
            });
            timer.start();
        } catch (UnsupportedOperationException ex) {
            frame.setVisible(true);
        }
    }
}
