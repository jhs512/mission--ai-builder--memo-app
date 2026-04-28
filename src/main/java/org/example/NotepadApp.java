package org.example;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;

public class NotepadApp extends JFrame {
    private JTabbedPane    tabs;
    private EditorToolbar  toolbar;
    private StatusBar      statusBar;
    private ProjectManager pm;
    private ProjectPanel   projectPanel;
    private JToggleButton  projectsBtn;
    private int untitled = 1;

    public NotepadApp() {
        super("Notes");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1200, 860);
        setMinimumSize(new Dimension(720, 520));
        setLocationRelativeTo(null);
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) { exit(); }
        });

        buildUI();
        buildMenu();
        newDoc();
    }

    // ── UI assembly ───────────────────────────────────────────
    private void buildUI() {
        getContentPane().setBackground(MacStyle.WINDOW_BG);
        setLayout(new BorderLayout(0, 0));

        pm           = new ProjectManager();
        projectPanel = new ProjectPanel(this, pm);

        toolbar = new EditorToolbar(this);
        addProjectsButton();
        add(toolbar, BorderLayout.NORTH);

        // Content area: tabs + sliding project panel side by side
        JPanel contentArea = new JPanel(new BorderLayout(0, 0));
        contentArea.setBackground(MacStyle.WINDOW_BG);

        tabs = new JTabbedPane(JTabbedPane.TOP, JTabbedPane.SCROLL_TAB_LAYOUT);
        tabs.setBackground(MacStyle.WINDOW_BG);
        tabs.setFont(MacStyle.systemFont(12f));
        tabs.addChangeListener(e -> onTabChange());
        contentArea.add(tabs,         BorderLayout.CENTER);
        contentArea.add(projectPanel, BorderLayout.EAST);

        add(contentArea, BorderLayout.CENTER);

        statusBar = new StatusBar();
        add(statusBar, BorderLayout.SOUTH);
    }

    private void addProjectsButton() {
        projectsBtn = new JToggleButton(ToolIcons.projects());
        projectsBtn.setPreferredSize(new Dimension(34, 28));
        projectsBtn.setToolTipText("Projects");
        MacStyle.styleToggleBtn(projectsBtn);
        projectsBtn.addActionListener(e -> {
            if (projectsBtn.isSelected()) projectPanel.open();
            else                          projectPanel.close();
        });

        // When the panel's internal × is clicked, sync the button state
        projectPanel.setOnCloseCallback(() ->
            SwingUtilities.invokeLater(() -> projectsBtn.setSelected(false))
        );

        toolbar.addRight(projectsBtn);
    }

    // ── Menu bar ──────────────────────────────────────────────
    private void buildMenu() {
        int ctrl = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();
        JMenuBar mb = new JMenuBar();
        mb.setBackground(MacStyle.TOOLBAR_BG);
        mb.setFont(MacStyle.systemFont(13f));

        JMenu file = menu("File");
        item(file, "New",        KeyEvent.VK_N, ctrl, e -> newDoc());
        item(file, "Open…",      KeyEvent.VK_O, ctrl, e -> openDoc());
        file.addSeparator();
        item(file, "Save",       KeyEvent.VK_S, ctrl, e -> save());
        item(file, "Save As…",   KeyEvent.VK_S, ctrl | InputEvent.SHIFT_DOWN_MASK, e -> saveAs());
        file.addSeparator();
        item(file, "Close Tab",  KeyEvent.VK_W, ctrl, e -> closeCurrentTab());
        file.addSeparator();
        item(file, "Print…",     KeyEvent.VK_P, ctrl, e -> print());
        mb.add(file);

        JMenu edit = menu("Edit");
        item(edit, "Undo",       KeyEvent.VK_Z, ctrl, e -> currentTab().ifPresent(DocumentTab::undo));
        item(edit, "Redo",       KeyEvent.VK_Z, ctrl | InputEvent.SHIFT_DOWN_MASK, e -> currentTab().ifPresent(DocumentTab::redo));
        edit.addSeparator();
        item(edit, "Cut",        KeyEvent.VK_X, ctrl, e -> currentTab().ifPresent(t -> t.getTextPane().cut()));
        item(edit, "Copy",       KeyEvent.VK_C, ctrl, e -> currentTab().ifPresent(t -> t.getTextPane().copy()));
        item(edit, "Paste",      KeyEvent.VK_V, ctrl, e -> currentTab().ifPresent(t -> t.getTextPane().paste()));
        item(edit, "Select All", KeyEvent.VK_A, ctrl, e -> currentTab().ifPresent(t -> t.getTextPane().selectAll()));
        edit.addSeparator();
        item(edit, "Find & Replace…", KeyEvent.VK_F, ctrl, e -> findReplace());
        mb.add(edit);

        JMenu fmt = menu("Format");
        item(fmt, "Bold",         KeyEvent.VK_B,      ctrl, e -> toolbar.toggleBold());
        item(fmt, "Italic",       KeyEvent.VK_I,      ctrl, e -> toolbar.toggleItalic());
        item(fmt, "Underline",    KeyEvent.VK_U,      ctrl, e -> toolbar.toggleUnderline());
        fmt.addSeparator();
        item(fmt, "Larger Text",  KeyEvent.VK_PERIOD, ctrl, e -> toolbar.increaseFontSize());
        item(fmt, "Smaller Text", KeyEvent.VK_COMMA,  ctrl, e -> toolbar.decreaseFontSize());
        mb.add(fmt);

        JMenu view = menu("View");
        item(view, "Zoom In",    KeyEvent.VK_EQUALS, ctrl, e -> statusBar.zoomIn());
        item(view, "Zoom Out",   KeyEvent.VK_MINUS,  ctrl, e -> statusBar.zoomOut());
        item(view, "Reset Zoom", KeyEvent.VK_0,      ctrl, e -> statusBar.resetZoom());
        view.addSeparator();
        JCheckBoxMenuItem showStatus = new JCheckBoxMenuItem("Show Status Bar", true);
        showStatus.addActionListener(e -> statusBar.setVisible(showStatus.isSelected()));
        view.add(showStatus);
        view.addSeparator();
        JMenuItem showProjects = new JMenuItem("Toggle Projects Panel");
        showProjects.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_P,
                ctrl | InputEvent.SHIFT_DOWN_MASK));
        showProjects.addActionListener(e -> {
            projectsBtn.setSelected(!projectsBtn.isSelected());
            projectsBtn.doClick(0);
        });
        view.add(showProjects);
        mb.add(view);

        setJMenuBar(mb);
    }

    private JMenu menu(String text) {
        JMenu m = new JMenu(text); m.setFont(MacStyle.systemFont(13f)); return m;
    }

    private void item(JMenu menu, String text, int key, int mask, ActionListener al) {
        JMenuItem it = new JMenuItem(text);
        it.setFont(MacStyle.systemFont(13f));
        it.setAccelerator(KeyStroke.getKeyStroke(key, mask));
        it.addActionListener(al);
        menu.add(it);
    }

    // ── Project management ────────────────────────────────────

    /** Opens all files from the project's folder as tabs. */
    public void openProject(ProjectManager.Project p) {
        // Warn about unsaved changes
        boolean dirty = false;
        for (int i = 0; i < tabs.getTabCount(); i++)
            if (((DocumentTab) tabs.getComponentAt(i)).isModified()) { dirty = true; break; }

        if (dirty) {
            int r = JOptionPane.showConfirmDialog(this,
                "Save unsaved changes before switching projects?",
                "Switch Project", JOptionPane.YES_NO_CANCEL_OPTION);
            if (r == JOptionPane.CANCEL_OPTION) return;
            if (r == JOptionPane.YES_OPTION) {
                for (int i = 0; i < tabs.getTabCount(); i++) {
                    tabs.setSelectedIndex(i);
                    save();
                }
            }
        }

        // Close all tabs
        while (tabs.getTabCount() > 0) tabs.removeTabAt(0);

        // Load files from folder
        File dir = new File(p.path);
        if (dir.exists() && dir.isDirectory()) {
            File[] files = dir.listFiles(f -> {
                String n = f.getName().toLowerCase();
                return n.endsWith(".rtf") || n.endsWith(".txt");
            });
            if (files != null) {
                Arrays.sort(files, Comparator.comparing(File::getName));
                for (File f : files) {
                    DocumentTab tab = new DocumentTab(f.getName(), this);
                    try {
                        tab.loadFile(f);
                        addTab(f.getName(), tab);
                    } catch (IOException ignored) {}
                }
            }
        }

        if (tabs.getTabCount() == 0) newDoc();
        setTitle("Notes — " + p.name);
    }

    // ── Document lifecycle ────────────────────────────────────
    public void newDoc() {
        String title = "Untitled " + untitled++;
        DocumentTab tab = new DocumentTab(title, this);
        addTab(title, tab);
        tabs.setSelectedIndex(tabs.getTabCount() - 1);
    }

    public void openDoc() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Open Document");
        fc.setFileFilter(new FileNameExtensionFilter("Text & RTF (*.txt, *.rtf)", "txt", "rtf"));
        if (pm.getCurrent() != null) fc.setCurrentDirectory(new File(pm.getCurrent().path));
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File f = fc.getSelectedFile();
        for (int i = 0; i < tabs.getTabCount(); i++) {
            DocumentTab t = (DocumentTab) tabs.getComponentAt(i);
            if (f.getAbsolutePath().equals(t.getFilePath())) { tabs.setSelectedIndex(i); return; }
        }

        DocumentTab tab = new DocumentTab(f.getName(), this);
        try { tab.loadFile(f); }
        catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Cannot open:\n" + ex.getMessage(),
                "Open Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        addTab(f.getName(), tab);
        tabs.setSelectedIndex(tabs.getTabCount() - 1);
    }

    public void save() {
        currentTab().ifPresent(tab -> {
            if (tab.getFilePath() == null) saveAs();
            else doSave(tab, new File(tab.getFilePath()));
        });
    }

    public void saveAs() {
        currentTab().ifPresent(tab -> {
            JFileChooser fc = new JFileChooser();
            fc.setDialogTitle("Save Document");
            if (pm.getCurrent() != null) fc.setCurrentDirectory(new File(pm.getCurrent().path));
            fc.addChoosableFileFilter(new FileNameExtensionFilter("Rich Text (*.rtf)", "rtf"));
            fc.addChoosableFileFilter(new FileNameExtensionFilter("Plain Text (*.txt)", "txt"));
            fc.setSelectedFile(new File(tab.getTitle().replaceAll("\\..*$", "") + ".rtf"));
            if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
            File f = fc.getSelectedFile();
            if (!f.getName().contains(".")) f = new File(f.getAbsolutePath() + ".rtf");
            doSave(tab, f);
        });
    }

    private void doSave(DocumentTab tab, File f) {
        try {
            tab.saveFile(f);
            int idx = tabs.indexOfComponent(tab);
            if (idx >= 0) updateTabLabel(idx, f.getName(), false);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Save failed:\n" + ex.getMessage(),
                "Save Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void closeCurrentTab() {
        int idx = tabs.getSelectedIndex();
        if (idx >= 0) closeTab(idx);
    }

    public void closeTab(int idx) {
        DocumentTab tab = (DocumentTab) tabs.getComponentAt(idx);
        if (tab.isModified()) {
            int r = JOptionPane.showConfirmDialog(this,
                "Save changes to \"" + tab.getTitle() + "\"?",
                "Unsaved Changes", JOptionPane.YES_NO_CANCEL_OPTION);
            if (r == JOptionPane.YES_OPTION) save();
            else if (r == JOptionPane.CANCEL_OPTION) return;
        }
        tabs.removeTabAt(idx);
        if (tabs.getTabCount() == 0) newDoc();
    }

    private void print() {
        currentTab().ifPresent(tab -> {
            try { tab.getTextPane().print(); }
            catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Print error:\n" + ex.getMessage(),
                    "Print", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private void findReplace() {
        currentTab().ifPresent(tab ->
            new FindReplaceDialog(this, tab.getTextPane()).setVisible(true));
    }

    private void exit() {
        for (int i = tabs.getTabCount() - 1; i >= 0; i--) {
            DocumentTab tab = (DocumentTab) tabs.getComponentAt(i);
            if (tab.isModified()) {
                tabs.setSelectedIndex(i);
                int r = JOptionPane.showConfirmDialog(this,
                    "Save \"" + tab.getTitle() + "\" before quitting?",
                    "Quit", JOptionPane.YES_NO_CANCEL_OPTION);
                if (r == JOptionPane.YES_OPTION) save();
                else if (r == JOptionPane.CANCEL_OPTION) return;
            }
        }
        System.exit(0);
    }

    // ── Tab management ────────────────────────────────────────
    private void addTab(String title, DocumentTab tab) {
        tabs.addTab(title, tab);
        int idx = tabs.getTabCount() - 1;
        tabs.setTabComponentAt(idx, makeTabHeader(title, tab));
    }

    private JPanel makeTabHeader(String title, DocumentTab tab) {
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        header.setOpaque(false);

        JLabel lbl = new JLabel(title);
        lbl.setFont(MacStyle.systemFont(12f));
        lbl.setForeground(MacStyle.TEXT_PRIMARY);

        JButton close = new JButton("×");
        close.setPreferredSize(new Dimension(18, 18));
        close.setFont(MacStyle.systemFont(14f));
        close.setForeground(MacStyle.TEXT_SECONDARY);
        close.setToolTipText("Close");
        MacStyle.styleBtn(close);
        close.addActionListener(e -> {
            int idx = tabs.indexOfComponent(tab);
            if (idx >= 0) closeTab(idx);
        });

        header.add(lbl);
        header.add(close);
        return header;
    }

    public void refreshTabTitle(DocumentTab tab) {
        int idx = tabs.indexOfComponent(tab);
        if (idx < 0) return;
        updateTabLabel(idx, tab.getTitle() + (tab.isModified() ? " ●" : ""), tab.isModified());
    }

    private void updateTabLabel(int idx, String text, boolean modified) {
        Component comp = tabs.getTabComponentAt(idx);
        if (comp instanceof JPanel p) {
            for (Component c : p.getComponents()) {
                if (c instanceof JLabel lbl) {
                    lbl.setText(text);
                    lbl.setForeground(modified ? MacStyle.ACCENT : MacStyle.TEXT_PRIMARY);
                    p.revalidate();
                    break;
                }
            }
        }
    }

    private void onTabChange() {
        currentTab().ifPresent(tab -> {
            toolbar.syncWith(tab.getTextPane());
            updateStatus();
        });
    }

    // ── Public helpers ────────────────────────────────────────
    public Optional<DocumentTab> currentTab() {
        int idx = tabs.getSelectedIndex();
        if (idx < 0) return Optional.empty();
        return Optional.of((DocumentTab) tabs.getComponentAt(idx));
    }

    public void updateStatus() {
        currentTab().ifPresent(statusBar::update);
    }

    public EditorToolbar getToolbar() { return toolbar; }
}
