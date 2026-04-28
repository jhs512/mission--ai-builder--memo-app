package org.example;

import javax.swing.*;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;

public class EditorToolbar extends JPanel {
    private final NotepadApp app;
    private JPanel leftArea;
    private JPanel rightArea;

    private JButton undoBtn, redoBtn;
    private JComboBox<String> fontCombo, sizeCombo, styleCombo;
    private JToggleButton boldBtn, italicBtn, underlineBtn, strikeBtn;
    private JToggleButton alignLeft, alignCenter, alignRight, alignJustify;
    private JButton colorBtn;
    private Color currentColor = MacStyle.TEXT_PRIMARY;

    private boolean syncing = false;

    private static final String[] FONTS = {
        "Georgia", "Times New Roman", "Arial", "Segoe UI",
        "Verdana", "Calibri", "Tahoma", "Courier New", "Consolas"
    };
    private static final String[] SIZES = {
        "8","9","10","11","12","14","16","18","20","24","28","32","36","48","60","72"
    };
    private static final String[] STYLES = {
        "Normal", "Title", "Heading 1", "Heading 2", "Heading 3", "Subtitle"
    };

    public EditorToolbar(NotepadApp app) {
        this.app = app;
        setBackground(MacStyle.TOOLBAR_BG);
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, MacStyle.TOOLBAR_BORDER),
            BorderFactory.createEmptyBorder(6, 10, 6, 8)
        ));
        setLayout(new BorderLayout(0, 0));
        setPreferredSize(new Dimension(0, 52));

        leftArea = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        leftArea.setOpaque(false);

        rightArea = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        rightArea.setOpaque(false);

        add(leftArea,  BorderLayout.CENTER);
        add(rightArea, BorderLayout.EAST);

        build();
    }

    /** Adds a component to the right side of the toolbar. */
    public void addRight(JComponent c) {
        rightArea.add(c);
        rightArea.revalidate();
    }

    private void build() {
        // ── Undo / Redo (vector icons) ────────────────────────
        undoBtn = iconBtn(ToolIcons.undo(), "Undo (Ctrl+Z)",
                e -> app.currentTab().ifPresent(DocumentTab::undo));
        redoBtn = iconBtn(ToolIcons.redo(), "Redo (Ctrl+Shift+Z)",
                e -> app.currentTab().ifPresent(DocumentTab::redo));
        leftArea.add(undoBtn); leftArea.add(redoBtn);
        leftArea.add(MacStyle.vSep());

        // ── Paragraph style ───────────────────────────────────
        styleCombo = new JComboBox<>(STYLES);
        styleCombo.setFont(MacStyle.systemFont(12f));
        styleCombo.setPreferredSize(new Dimension(110, 28));
        styleCombo.setFocusable(false);
        styleCombo.setToolTipText("Paragraph Style");
        styleCombo.addActionListener(e -> {
            if (!syncing) applyParagraphStyle((String) styleCombo.getSelectedItem());
        });
        leftArea.add(styleCombo);
        leftArea.add(Box.createHorizontalStrut(4));

        // ── Font family ───────────────────────────────────────
        fontCombo = new JComboBox<>(FONTS);
        fontCombo.setEditable(true);
        fontCombo.setFont(MacStyle.systemFont(12f));
        fontCombo.setPreferredSize(new Dimension(130, 28));
        fontCombo.setToolTipText("Font Family");
        fontCombo.addActionListener(e -> {
            if (!syncing)
                applyAttr(a -> StyleConstants.setFontFamily(a, (String) fontCombo.getSelectedItem()));
        });
        leftArea.add(fontCombo);

        // ── Font size ─────────────────────────────────────────
        sizeCombo = new JComboBox<>(SIZES);
        sizeCombo.setEditable(true);
        sizeCombo.setFont(MacStyle.systemFont(12f));
        sizeCombo.setPreferredSize(new Dimension(56, 28));
        sizeCombo.setSelectedItem("13");
        sizeCombo.setToolTipText("Font Size");
        sizeCombo.addActionListener(e -> {
            if (!syncing) {
                try {
                    int sz = Integer.parseInt(((String) sizeCombo.getSelectedItem()).trim());
                    applyAttr(a -> StyleConstants.setFontSize(a, sz));
                } catch (NumberFormatException ignored) {}
            }
        });
        leftArea.add(sizeCombo);
        leftArea.add(MacStyle.vSep());

        // ── Bold / Italic / Underline / Strikethrough (vector icons) ──
        boldBtn      = iconToggle(ToolIcons.bold(),          "Bold (Ctrl+B)",
                e -> applyAttr(a -> StyleConstants.setBold(a, boldBtn.isSelected())));
        italicBtn    = iconToggle(ToolIcons.italic(),        "Italic (Ctrl+I)",
                e -> applyAttr(a -> StyleConstants.setItalic(a, italicBtn.isSelected())));
        underlineBtn = iconToggle(ToolIcons.underline(),     "Underline (Ctrl+U)",
                e -> applyAttr(a -> StyleConstants.setUnderline(a, underlineBtn.isSelected())));
        strikeBtn    = iconToggle(ToolIcons.strikethrough(), "Strikethrough",
                e -> applyAttr(a -> StyleConstants.setStrikeThrough(a, strikeBtn.isSelected())));
        leftArea.add(boldBtn); leftArea.add(italicBtn);
        leftArea.add(underlineBtn); leftArea.add(strikeBtn);
        leftArea.add(MacStyle.vSep());

        // ── Text color ────────────────────────────────────────
        colorBtn = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                ToolIcons.textColor(currentColor).paintIcon(this, g,
                    (getWidth() - 16) / 2, (getHeight() - 16) / 2);
            }
        };
        colorBtn.setPreferredSize(new Dimension(32, 28));
        colorBtn.setToolTipText("Text Color");
        MacStyle.styleBtn(colorBtn);
        colorBtn.addActionListener(e -> pickColor());
        leftArea.add(colorBtn);
        leftArea.add(MacStyle.vSep());

        // ── Alignment (vector icons) ──────────────────────────
        ButtonGroup alignGroup = new ButtonGroup();
        alignLeft    = alignToggle(ToolIcons.alignLeft(),    "Align Left",    StyleConstants.ALIGN_LEFT,      alignGroup);
        alignCenter  = alignToggle(ToolIcons.alignCenter(),  "Align Center",  StyleConstants.ALIGN_CENTER,    alignGroup);
        alignRight   = alignToggle(ToolIcons.alignRight(),   "Align Right",   StyleConstants.ALIGN_RIGHT,     alignGroup);
        alignJustify = alignToggle(ToolIcons.alignJustify(), "Justify",       StyleConstants.ALIGN_JUSTIFIED, alignGroup);
        alignLeft.setSelected(true);
        leftArea.add(alignLeft); leftArea.add(alignCenter);
        leftArea.add(alignRight); leftArea.add(alignJustify);
        leftArea.add(MacStyle.vSep());

        // ── Lists (vector icons) ──────────────────────────────
        leftArea.add(iconBtn(ToolIcons.bulletList(),   "Bullet List",   e -> insertList(false)));
        leftArea.add(iconBtn(ToolIcons.numberedList(), "Numbered List", e -> insertList(true)));
        leftArea.add(MacStyle.vSep());

        // ── Font size ± (vector icons) ────────────────────────
        leftArea.add(iconBtn(ToolIcons.fontLarger(),  "Increase Font Size (Ctrl+.)", e -> changeFontSize(+2)));
        leftArea.add(iconBtn(ToolIcons.fontSmaller(), "Decrease Font Size (Ctrl+,)", e -> changeFontSize(-2)));
    }

    // ── Button factory helpers ────────────────────────────────

    private JButton iconBtn(Icon icon, String tooltip, ActionListener al) {
        JButton btn = new JButton(icon);
        btn.setPreferredSize(new Dimension(30, 28));
        btn.setToolTipText(tooltip);
        MacStyle.styleBtn(btn);
        btn.addActionListener(al);
        return btn;
    }

    private JToggleButton iconToggle(Icon icon, String tooltip, ActionListener al) {
        JToggleButton btn = new JToggleButton(icon);
        btn.setPreferredSize(new Dimension(30, 28));
        btn.setToolTipText(tooltip);
        MacStyle.styleToggleBtn(btn);
        btn.addActionListener(al);
        return btn;
    }

    private JToggleButton alignToggle(Icon icon, String tooltip, int alignment, ButtonGroup group) {
        JToggleButton btn = new JToggleButton(icon);
        btn.setPreferredSize(new Dimension(30, 28));
        btn.setToolTipText(tooltip);
        MacStyle.styleToggleBtn(btn);
        btn.addActionListener(e -> applyParagraphAttr(a -> StyleConstants.setAlignment(a, alignment)));
        group.add(btn);
        return btn;
    }

    // ── Formatting helpers ────────────────────────────────────

    @FunctionalInterface interface AttrSetter { void set(MutableAttributeSet a); }

    private void applyAttr(AttrSetter setter) {
        app.currentTab().ifPresent(tab -> {
            JTextPane tp = tab.getTextPane();
            MutableAttributeSet attrs = new SimpleAttributeSet();
            setter.set(attrs);
            int start = tp.getSelectionStart(), end = tp.getSelectionEnd();
            if (start == end) {
                tp.setCharacterAttributes(attrs, false);
            } else {
                tp.getStyledDocument().setCharacterAttributes(start, end - start, attrs, false);
            }
            tp.requestFocusInWindow();
        });
    }

    private void applyParagraphAttr(AttrSetter setter) {
        app.currentTab().ifPresent(tab -> {
            JTextPane tp = tab.getTextPane();
            MutableAttributeSet attrs = new SimpleAttributeSet();
            setter.set(attrs);
            StyledDocument doc = tp.getStyledDocument();
            int start = tp.getSelectionStart();
            int end = Math.max(tp.getSelectionEnd(), start + 1);
            doc.setParagraphAttributes(start, end - start, attrs, false);
            tp.requestFocusInWindow();
        });
    }

    private void applyParagraphStyle(String style) {
        if (style == null) return;
        app.currentTab().ifPresent(tab -> {
            JTextPane tp = tab.getTextPane();
            MutableAttributeSet attrs = new SimpleAttributeSet();
            switch (style) {
                case "Title"     -> { StyleConstants.setFontSize(attrs, 28); StyleConstants.setBold(attrs, true); StyleConstants.setFontFamily(attrs, "Georgia"); }
                case "Heading 1" -> { StyleConstants.setFontSize(attrs, 24); StyleConstants.setBold(attrs, true); }
                case "Heading 2" -> { StyleConstants.setFontSize(attrs, 20); StyleConstants.setBold(attrs, true); }
                case "Heading 3" -> { StyleConstants.setFontSize(attrs, 16); StyleConstants.setBold(attrs, true); }
                case "Subtitle"  -> { StyleConstants.setFontSize(attrs, 14); StyleConstants.setItalic(attrs, true); StyleConstants.setForeground(attrs, MacStyle.TEXT_SECONDARY); }
                default          -> { StyleConstants.setFontSize(attrs, 13); StyleConstants.setBold(attrs, false); StyleConstants.setItalic(attrs, false); StyleConstants.setForeground(attrs, MacStyle.TEXT_PRIMARY); StyleConstants.setFontFamily(attrs, "Georgia"); }
            }
            StyledDocument doc = tp.getStyledDocument();
            int start = tp.getSelectionStart();
            int end = Math.max(tp.getSelectionEnd(), start + 1);
            doc.setCharacterAttributes(start, end - start, attrs, false);
            tp.requestFocusInWindow();
        });
    }

    private void pickColor() {
        Color chosen = JColorChooser.showDialog(app, "Text Color", currentColor);
        if (chosen != null) {
            currentColor = chosen;
            colorBtn.repaint();
            applyAttr(a -> StyleConstants.setForeground(a, chosen));
        }
    }

    private void insertList(boolean numbered) {
        app.currentTab().ifPresent(tab -> {
            JTextPane tp = tab.getTextPane();
            try {
                String prefix = numbered ? "1. " : "• ";
                tp.getDocument().insertString(tp.getCaretPosition(), prefix, null);
                tp.requestFocusInWindow();
            } catch (BadLocationException ignored) {}
        });
    }

    private void changeFontSize(int delta) {
        app.currentTab().ifPresent(tab -> {
            JTextPane tp = tab.getTextPane();
            int pos = Math.max(0, tp.getCaretPosition() - 1);
            AttributeSet attrs = tp.getStyledDocument().getCharacterElement(pos).getAttributes();
            int newSize = Math.max(4, StyleConstants.getFontSize(attrs) + delta);
            applyAttr(a -> StyleConstants.setFontSize(a, newSize));
        });
    }

    // ── Public API (menu shortcuts) ───────────────────────────
    public void toggleBold()       { boldBtn.doClick(); }
    public void toggleItalic()     { italicBtn.doClick(); }
    public void toggleUnderline()  { underlineBtn.doClick(); }
    public void increaseFontSize() { changeFontSize(+2); }
    public void decreaseFontSize() { changeFontSize(-2); }

    // ── Sync toolbar state with editor caret ──────────────────
    public void syncWith(JTextPane tp) {
        if (tp == null) return;
        syncing = true;
        try {
            int pos = Math.max(0, tp.getCaretPosition() - 1);
            StyledDocument doc = tp.getStyledDocument();
            AttributeSet ca = doc.getCharacterElement(pos).getAttributes();

            boldBtn.setSelected(StyleConstants.isBold(ca));
            italicBtn.setSelected(StyleConstants.isItalic(ca));
            underlineBtn.setSelected(StyleConstants.isUnderline(ca));
            strikeBtn.setSelected(StyleConstants.isStrikeThrough(ca));

            fontCombo.setSelectedItem(StyleConstants.getFontFamily(ca));
            sizeCombo.setSelectedItem(String.valueOf(StyleConstants.getFontSize(ca)));

            Color fg = StyleConstants.getForeground(ca);
            if (fg != null) { currentColor = fg; colorBtn.repaint(); }

            AttributeSet pa = doc.getParagraphElement(tp.getCaretPosition()).getAttributes();
            int align = StyleConstants.getAlignment(pa);
            alignLeft.setSelected(align == StyleConstants.ALIGN_LEFT || align == 0);
            alignCenter.setSelected(align == StyleConstants.ALIGN_CENTER);
            alignRight.setSelected(align == StyleConstants.ALIGN_RIGHT);
            alignJustify.setSelected(align == StyleConstants.ALIGN_JUSTIFIED);
        } finally {
            syncing = false;
        }
    }
}
