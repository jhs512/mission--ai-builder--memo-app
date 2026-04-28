package org.example;

import javax.swing.*;
import javax.swing.event.*;
import javax.swing.text.*;
import javax.swing.text.rtf.RTFEditorKit;
import javax.swing.undo.UndoManager;
import java.awt.*;
import java.io.*;

public class DocumentTab extends JPanel {
    private JTextPane textPane;
    private JScrollPane scrollPane;
    private UndoManager undoManager;
    private String filePath;
    private String title;
    private boolean modified;
    private NotepadApp app;

    public DocumentTab(String title, NotepadApp app) {
        this.title = title;
        this.app = app;
        setLayout(new BorderLayout());

        textPane = buildTextPane();
        undoManager = new UndoManager();
        undoManager.setLimit(500);
        textPane.getDocument().addUndoableEditListener(undoManager);
        textPane.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { onModified(); }
            public void removeUpdate(DocumentEvent e)  { onModified(); }
            public void changedUpdate(DocumentEvent e) { app.updateStatus(); }
        });
        textPane.addCaretListener(e -> {
            app.getToolbar().syncWith(textPane);
            app.updateStatus();
        });

        scrollPane = buildScrollPane();
        add(scrollPane, BorderLayout.CENTER);
    }

    private JTextPane buildTextPane() {
        JTextPane pane = new JTextPane();
        pane.setFont(new Font("Georgia", Font.PLAIN, 13));
        pane.setBackground(Color.WHITE);
        pane.setForeground(MacStyle.TEXT_PRIMARY);
        pane.setCaretColor(new Color(0x1D1D1F));
        pane.setSelectionColor(new Color(0x007AFF44, true));
        pane.setSelectedTextColor(null);

        // Default paragraph line spacing
        MutableAttributeSet paraStyle = new SimpleAttributeSet();
        StyleConstants.setLineSpacing(paraStyle, 0.15f);
        StyleConstants.setSpaceBelow(paraStyle, 3);
        pane.getDocument().putProperty("i18n", Boolean.FALSE);

        return pane;
    }

    private JScrollPane buildScrollPane() {
        // Canvas that paints gray bg + white floating page
        JPanel canvas = new JPanel(null) {
            @Override
            public Dimension getPreferredSize() {
                int contentH = textPane.getUI().getPreferredSize(textPane).height;
                int pageH = Math.max(contentH + MacStyle.PAGE_MARGIN * 2,
                        (getParent() != null ? getParent().getHeight() : 600) - MacStyle.PAGE_GAP * 2);
                return new Dimension(MacStyle.PAGE_W + MacStyle.PAGE_GAP * 2,
                        pageH + MacStyle.PAGE_GAP * 2);
            }

            @Override
            public void doLayout() {
                int w = getWidth();
                int pageX = Math.max(MacStyle.PAGE_GAP, (w - MacStyle.PAGE_W) / 2);
                int textX = pageX + MacStyle.PAGE_MARGIN;
                int textY = MacStyle.PAGE_GAP + MacStyle.PAGE_MARGIN;
                int textW = MacStyle.PAGE_W - MacStyle.PAGE_MARGIN * 2;
                int contentH = textPane.getUI().getPreferredSize(textPane).height;
                int textH = Math.max(contentH,
                        (getParent() != null ? getParent().getHeight() : 600)
                                - MacStyle.PAGE_GAP * 2 - MacStyle.PAGE_MARGIN * 2);
                textPane.setBounds(textX, textY, textW, textH);
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(MacStyle.DOC_AREA_BG);
                g2.fillRect(0, 0, getWidth(), getHeight());

                int w = getWidth();
                int contentH = textPane.getUI().getPreferredSize(textPane).height;
                int pageX = Math.max(MacStyle.PAGE_GAP, (w - MacStyle.PAGE_W) / 2);
                int pageY = MacStyle.PAGE_GAP;
                int pageH = Math.max(contentH + MacStyle.PAGE_MARGIN * 2,
                        (getParent() != null ? getParent().getHeight() : 600) - MacStyle.PAGE_GAP * 2);

                // Drop shadow
                for (int i = 6; i >= 1; i--) {
                    g2.setColor(new Color(0, 0, 0, 6 * i));
                    g2.fillRect(pageX + i, pageY + i, MacStyle.PAGE_W, pageH);
                }

                // Page
                g2.setColor(MacStyle.PAGE_BG);
                g2.fillRect(pageX, pageY, MacStyle.PAGE_W, pageH);

                g2.dispose();
            }
        };
        canvas.setBackground(MacStyle.DOC_AREA_BG);
        canvas.add(textPane);

        // Revalidate canvas when text changes
        textPane.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { canvas.revalidate(); canvas.repaint(); }
            public void removeUpdate(DocumentEvent e)  { canvas.revalidate(); canvas.repaint(); }
            public void changedUpdate(DocumentEvent e) {}
        });

        JScrollPane sp = new JScrollPane(canvas);
        sp.setBorder(null);
        sp.getVerticalScrollBar().setUnitIncrement(20);
        sp.getViewport().setBackground(MacStyle.DOC_AREA_BG);
        sp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        return sp;
    }

    private void onModified() {
        if (!modified) {
            modified = true;
            app.refreshTabTitle(this);
        }
        app.updateStatus();
    }

    // ── Undo / Redo ──────────────────────────────────────────
    public void undo() { if (undoManager.canUndo()) { try { undoManager.undo(); } catch (Exception ignored) {} } }
    public void redo() { if (undoManager.canRedo()) { try { undoManager.redo(); } catch (Exception ignored) {} } }
    public boolean canUndo() { return undoManager.canUndo(); }
    public boolean canRedo() { return undoManager.canRedo(); }

    // ── File I/O ─────────────────────────────────────────────
    public void loadFile(File file) throws IOException {
        filePath = file.getAbsolutePath();
        title = file.getName();
        StyledDocument fresh = new DefaultStyledDocument();
        textPane.setDocument(fresh);

        if (file.getName().toLowerCase().endsWith(".rtf")) {
            RTFEditorKit kit = new RTFEditorKit();
            try (FileInputStream fis = new FileInputStream(file)) {
                kit.read(fis, fresh, 0);
            } catch (BadLocationException e) {
                throw new IOException("RTF parse error: " + e.getMessage());
            }
        } else {
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) sb.append(line).append('\n');
                textPane.setText(sb.toString());
            }
        }
        modified = false;
        // Re-attach undo manager
        undoManager.discardAllEdits();
        textPane.getDocument().addUndoableEditListener(undoManager);
    }

    public void saveFile(File file) throws IOException {
        if (file.getName().toLowerCase().endsWith(".rtf")) {
            RTFEditorKit kit = new RTFEditorKit();
            try (FileOutputStream fos = new FileOutputStream(file)) {
                kit.write(fos, textPane.getDocument(), 0, textPane.getDocument().getLength());
            } catch (BadLocationException e) {
                throw new IOException("RTF write error: " + e.getMessage());
            }
        } else {
            try (FileWriter fw = new FileWriter(file)) {
                fw.write(textPane.getText());
            }
        }
        filePath = file.getAbsolutePath();
        title = file.getName();
        modified = false;
        app.refreshTabTitle(this);
    }

    // ── Statistics ────────────────────────────────────────────
    public int wordCount() {
        String t = textPane.getText().trim();
        return t.isEmpty() ? 0 : t.split("\\s+").length;
    }

    public int charCount() { return textPane.getText().length(); }

    // ── Getters / setters ─────────────────────────────────────
    public JTextPane getTextPane()  { return textPane; }
    public String getFilePath()     { return filePath; }
    public String getTitle()        { return title; }
    public boolean isModified()     { return modified; }

    public void setTitle(String t) {
        title = t;
        app.refreshTabTitle(this);
    }
}
