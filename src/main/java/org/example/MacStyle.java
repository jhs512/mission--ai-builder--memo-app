package org.example;

import javax.swing.*;
import java.awt.*;

public class MacStyle {
    public static final Color WINDOW_BG        = new Color(0xF2F2F7);
    public static final Color TOOLBAR_BG       = new Color(0xF5F5F7);
    public static final Color TOOLBAR_BORDER   = new Color(0xC6C6C8);
    public static final Color DOC_AREA_BG      = new Color(0xE0E0E5);
    public static final Color PAGE_BG          = Color.WHITE;
    public static final Color ACCENT           = new Color(0x007AFF);
    public static final Color TEXT_PRIMARY     = new Color(0x1D1D1F);
    public static final Color TEXT_SECONDARY   = new Color(0x6E6E73);
    public static final Color SEPARATOR        = new Color(0xC6C6C8);
    public static final Color BTN_HOVER        = new Color(0, 0, 0, 18);
    public static final Color BTN_PRESSED      = new Color(0, 0, 0, 35);
    public static final Color SELECTED_BG      = new Color(0x007AFF);

    public static final int PAGE_W      = 816;
    public static final int PAGE_MARGIN = 72;
    public static final int PAGE_GAP    = 36;

    public static Font systemFont(float size) {
        for (String name : new String[]{"Segoe UI", "Helvetica Neue", "Arial"}) {
            Font f = new Font(name, Font.PLAIN, 12);
            if (!f.getFamily().equals("Dialog")) return f.deriveFont(size);
        }
        return new Font(Font.SANS_SERIF, Font.PLAIN, (int) size);
    }

    public static Font systemFont(int style, float size) {
        return systemFont(size).deriveFont(style, size);
    }

    public static void styleBtn(AbstractButton btn) {
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setFont(systemFont(13f));
        btn.setForeground(TEXT_PRIMARY);

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                if (!isSelectedToggle(btn)) { btn.setOpaque(true); btn.setBackground(BTN_HOVER); }
                btn.repaint();
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                if (!isSelectedToggle(btn)) { btn.setOpaque(false); }
                btn.repaint();
            }
            public void mousePressed(java.awt.event.MouseEvent e) {
                btn.setOpaque(true); btn.setBackground(BTN_PRESSED); btn.repaint();
            }
            public void mouseReleased(java.awt.event.MouseEvent e) {
                if (!isSelectedToggle(btn)) { btn.setOpaque(false); }
                btn.repaint();
            }
        });
    }

    public static void styleToggleBtn(JToggleButton btn) {
        styleBtn(btn);
        btn.addChangeListener(e -> {
            if (btn.isSelected()) {
                btn.setOpaque(true);
                btn.setBackground(SELECTED_BG);
                btn.setForeground(Color.WHITE);
            } else {
                btn.setOpaque(false);
                btn.setForeground(TEXT_PRIMARY);
            }
        });
    }

    private static boolean isSelectedToggle(AbstractButton btn) {
        return (btn instanceof JToggleButton) && ((JToggleButton) btn).isSelected();
    }

    public static JSeparator vSep() {
        JSeparator sep = new JSeparator(JSeparator.VERTICAL);
        sep.setForeground(SEPARATOR);
        sep.setPreferredSize(new Dimension(1, 22));
        return sep;
    }
}
