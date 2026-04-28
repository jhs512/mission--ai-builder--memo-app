package org.example;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

public class StatusBar extends JPanel {
    private JLabel wordLabel;
    private JLabel charLabel;
    private JLabel posLabel;
    private JLabel zoomLabel;
    private float zoom = 1.0f;

    public StatusBar() {
        setBackground(MacStyle.TOOLBAR_BG);
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, MacStyle.TOOLBAR_BORDER),
            BorderFactory.createEmptyBorder(4, 12, 4, 12)
        ));
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(0, 28));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        left.setOpaque(false);

        wordLabel = label("Words: 0");
        charLabel = label("Chars: 0");
        posLabel  = label("Ln 1, Col 1");

        left.add(wordLabel);
        left.add(separator());
        left.add(charLabel);
        left.add(separator());
        left.add(posLabel);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        right.setOpaque(false);

        JButton zoomOut = zoomBtn("−", e -> { zoom = Math.max(0.5f, zoom - 0.1f); updateZoom(); });
        zoomLabel = label("100%");
        JButton zoomIn  = zoomBtn("+", e -> { zoom = Math.min(3.0f, zoom + 0.1f); updateZoom(); });

        right.add(zoomOut);
        right.add(zoomLabel);
        right.add(zoomIn);

        add(left, BorderLayout.WEST);
        add(right, BorderLayout.EAST);
    }

    private JLabel label(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(MacStyle.systemFont(11f));
        lbl.setForeground(MacStyle.TEXT_SECONDARY);
        return lbl;
    }

    private JSeparator separator() {
        JSeparator sep = new JSeparator(JSeparator.VERTICAL);
        sep.setForeground(MacStyle.SEPARATOR);
        sep.setPreferredSize(new Dimension(1, 14));
        return sep;
    }

    private JButton zoomBtn(String text, ActionListener al) {
        JButton btn = new JButton(text);
        btn.setFont(MacStyle.systemFont(Font.BOLD, 14f));
        btn.setForeground(MacStyle.TEXT_SECONDARY);
        btn.setPreferredSize(new Dimension(22, 20));
        MacStyle.styleBtn(btn);
        btn.addActionListener(al);
        return btn;
    }

    public void update(DocumentTab tab) {
        if (tab == null) return;
        wordLabel.setText("Words: " + tab.wordCount());
        charLabel.setText("Chars: " + tab.charCount());

        // Cursor position
        javax.swing.text.JTextComponent tp = tab.getTextPane();
        int pos = tp.getCaretPosition();
        String text = tp.getText();
        int line = 1, col = 1;
        for (int i = 0; i < Math.min(pos, text.length()); i++) {
            if (text.charAt(i) == '\n') { line++; col = 1; } else { col++; }
        }
        posLabel.setText("Ln " + line + ", Col " + col);
    }

    private void updateZoom() {
        zoomLabel.setText(Math.round(zoom * 100) + "%");
    }

    public void zoomIn()    { zoom = Math.min(3.0f, zoom + 0.1f); updateZoom(); }
    public void zoomOut()   { zoom = Math.max(0.5f, zoom - 0.1f); updateZoom(); }
    public void resetZoom() { zoom = 1.0f; updateZoom(); }
}
