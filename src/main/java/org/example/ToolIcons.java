package org.example;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

/**
 * All toolbar icons drawn with Graphics2D — no Unicode, no image files.
 * Icon foreground follows the component's getForeground() so selected
 * (white-on-blue) toggle buttons automatically invert the icon colour.
 */
public class ToolIcons {
    private static final int SZ = 16;

    @FunctionalInterface
    interface Painter { void paint(Graphics2D g, Color fg); }

    public static Icon of(Painter p) {
        return new Icon() {
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.translate(x, y);
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL,
                        RenderingHints.VALUE_STROKE_PURE);
                Color fg = (c != null) ? c.getForeground() : MacStyle.TEXT_PRIMARY;
                p.paint(g2, fg);
                g2.dispose();
            }
            public int getIconWidth()  { return SZ; }
            public int getIconHeight() { return SZ; }
        };
    }

    // ── Undo / Redo ───────────────────────────────────────────
    // J-shape: horizontal bar then curves downward, arrowhead at the open end.

    public static Icon undo() {
        return of((g, fg) -> {
            g.setColor(fg);
            g.setStroke(stroke(1.8f));
            // Curved path: right horizontal, then curve down
            Path2D.Float p = new Path2D.Float();
            p.moveTo(2, 6);
            p.lineTo(10, 6);
            p.quadTo(14, 6, 14, 10);
            p.quadTo(14, 14, 9, 14);
            g.draw(p);
            // Arrowhead at (2, 6) pointing left
            g.setStroke(stroke(1.5f));
            g.drawLine(2, 6, 5, 3);
            g.drawLine(2, 6, 5, 9);
        });
    }

    public static Icon redo() {
        return of((g, fg) -> {
            g.setColor(fg);
            g.setStroke(stroke(1.8f));
            // Mirror of undo
            Path2D.Float p = new Path2D.Float();
            p.moveTo(14, 6);
            p.lineTo(6, 6);
            p.quadTo(2, 6, 2, 10);
            p.quadTo(2, 14, 7, 14);
            g.draw(p);
            // Arrowhead at (14, 6) pointing right
            g.setStroke(stroke(1.5f));
            g.drawLine(14, 6, 11, 3);
            g.drawLine(14, 6, 11, 9);
        });
    }

    // ── Bold / Italic / Underline / Strikethrough ─────────────
    // Drawn with Graphics2D so colour follows the selection state.

    public static Icon bold() {
        return of((g, fg) -> {
            g.setColor(fg);
            g.setFont(new Font("Arial", Font.BOLD, 13));
            FontMetrics fm = g.getFontMetrics();
            g.drawString("B", (SZ - fm.stringWidth("B")) / 2, 12);
        });
    }

    public static Icon italic() {
        return of((g, fg) -> {
            g.setColor(fg);
            g.setFont(new Font("Arial", Font.ITALIC, 13));
            FontMetrics fm = g.getFontMetrics();
            g.drawString("I", (SZ - fm.stringWidth("I")) / 2, 12);
        });
    }

    public static Icon underline() {
        return of((g, fg) -> {
            g.setColor(fg);
            Font f = new Font("Arial", Font.PLAIN, 12);
            g.setFont(f);
            FontMetrics fm = g.getFontMetrics();
            int x = (SZ - fm.stringWidth("U")) / 2;
            g.drawString("U", x, 11);
            g.setStroke(stroke(1.5f));
            g.drawLine(x - 1, 14, x + fm.stringWidth("U") + 1, 14);
        });
    }

    public static Icon strikethrough() {
        return of((g, fg) -> {
            g.setColor(fg);
            Font f = new Font("Arial", Font.PLAIN, 12);
            g.setFont(f);
            FontMetrics fm = g.getFontMetrics();
            int x = (SZ - fm.stringWidth("S")) / 2;
            g.drawString("S", x, 12);
            g.setStroke(stroke(1.5f));
            g.drawLine(1, 8, 15, 8);
        });
    }

    // ── Alignment ─────────────────────────────────────────────
    // Four horizontal bars at y = 2, 6, 10, 14.

    public static Icon alignLeft()    { return alignIcon(0); }
    public static Icon alignCenter()  { return alignIcon(1); }
    public static Icon alignRight()   { return alignIcon(2); }
    public static Icon alignJustify() { return alignIcon(3); }

    private static Icon alignIcon(int type) {
        return of((g, fg) -> {
            g.setColor(fg);
            g.setStroke(stroke(1.5f));
            int full = 12;
            int[] widths, starts;
            switch (type) {
                case 1  -> { widths = new int[]{full, 8, full, 6};  starts = new int[]{2, 4, 2, 5}; } // center
                case 2  -> { widths = new int[]{full, 8, full, 5};  starts = new int[]{2, 6, 2, 9}; } // right
                case 3  -> { widths = new int[]{full,full,full, 6}; starts = new int[]{2, 2, 2, 2}; } // justify
                default -> { widths = new int[]{full, 8, full, 5};  starts = new int[]{2, 2, 2, 2}; } // left
            }
            int[] ys = {2, 6, 10, 14};
            for (int i = 0; i < 4; i++) {
                g.drawLine(starts[i], ys[i], starts[i] + widths[i], ys[i]);
            }
        });
    }

    // ── Lists ─────────────────────────────────────────────────

    public static Icon bulletList() {
        return of((g, fg) -> {
            g.setColor(fg);
            g.setStroke(stroke(1.4f));
            int[] ys = {3, 8, 13};
            for (int y : ys) {
                g.fillOval(1, y - 1, 3, 3);
                g.drawLine(6, y, 15, y);
            }
        });
    }

    public static Icon numberedList() {
        return of((g, fg) -> {
            g.setColor(fg);
            g.setStroke(stroke(1.4f));
            Font font = new Font("Arial", Font.PLAIN, 7);
            g.setFont(font);
            int[] ys = {4, 9, 14};
            String[] nums = {"1.", "2.", "3."};
            for (int i = 0; i < 3; i++) {
                g.drawString(nums[i], 0, ys[i]);
                g.drawLine(7, ys[i] - 1, 15, ys[i] - 1);
            }
        });
    }

    // ── Text color "A" with colour bar ───────────────────────

    public static Icon textColor(Color barColor) {
        return of((g, fg) -> {
            g.setColor(fg);
            g.setFont(new Font("Arial", Font.BOLD, 12));
            FontMetrics fm = g.getFontMetrics();
            int x = (SZ - fm.stringWidth("A")) / 2;
            g.drawString("A", x, 11);
            g.setColor(barColor);
            g.fillRect(1, 13, 14, 3);
        });
    }

    // ── Font size ─────────────────────────────────────────────

    public static Icon fontLarger() {
        return of((g, fg) -> {
            g.setColor(fg);
            g.setFont(new Font("Arial", Font.BOLD, 13));
            g.drawString("A", 0, 12);
            g.setFont(new Font("Arial", Font.PLAIN, 8));
            g.drawString("+", 11, 9);
        });
    }

    public static Icon fontSmaller() {
        return of((g, fg) -> {
            g.setColor(fg);
            g.setFont(new Font("Arial", Font.BOLD, 13));
            g.drawString("A", 0, 12);
            g.setStroke(stroke(1.5f));
            g.drawLine(11, 7, 15, 7);  // minus sign
        });
    }

    // ── Projects grid icon ────────────────────────────────────
    public static Icon projects() {
        return of((g, fg) -> {
            g.setColor(fg);
            // 3×3 grid of rounded squares
            for (int row = 0; row < 3; row++) {
                for (int col = 0; col < 3; col++) {
                    g.fillRoundRect(1 + col * 5, 1 + row * 5, 4, 4, 2, 2);
                }
            }
        });
    }

    // ── Utility ───────────────────────────────────────────────
    private static Stroke stroke(float w) {
        return new BasicStroke(w, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
    }
}
