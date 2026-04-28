package org.example;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.util.List;

public class ProjectPanel extends JPanel {

    private static final int PANEL_W   = 280;
    private static final Color BG      = new Color(0xF7F7FA);
    private static final Color ITEM_BG = new Color(0xEFEFF4);
    private static final Color SEL_BG  = new Color(0xDDE6FB);

    private final NotepadApp     app;
    private final ProjectManager pm;
    private final JPanel         listPanel;

    private int     curWidth   = 0;
    private Timer   animTimer;
    private Runnable onCloseCallback;

    public ProjectPanel(NotepadApp app, ProjectManager pm) {
        this.app = app;
        this.pm  = pm;
        setLayout(new BorderLayout(0, 0));
        setBackground(BG);
        setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, MacStyle.TOOLBAR_BORDER));
        setPreferredSize(new Dimension(0, 0));
        setMinimumSize(new Dimension(0, 0));

        // ── Header ────────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(MacStyle.TOOLBAR_BG);
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, MacStyle.TOOLBAR_BORDER),
            new EmptyBorder(0, 16, 0, 8)));
        header.setPreferredSize(new Dimension(0, 48));

        JLabel title = new JLabel("Projects");
        title.setFont(MacStyle.systemFont(Font.BOLD, 14f));
        title.setForeground(MacStyle.TEXT_PRIMARY);

        JButton closeBtn = new JButton("×");
        closeBtn.setFont(MacStyle.systemFont(18f));
        closeBtn.setForeground(MacStyle.TEXT_SECONDARY);
        closeBtn.setPreferredSize(new Dimension(32, 32));
        closeBtn.setToolTipText("Close panel");
        MacStyle.styleBtn(closeBtn);
        closeBtn.addActionListener(e -> close());

        header.add(title,    BorderLayout.CENTER);
        header.add(closeBtn, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // ── Content ───────────────────────────────────────────
        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBackground(BG);
        content.setBorder(new EmptyBorder(14, 12, 14, 12));

        // "New Project" button
        JButton newBtn = new JButton("+ New Project");
        newBtn.setFont(MacStyle.systemFont(Font.BOLD, 13f));
        newBtn.setForeground(Color.WHITE);
        newBtn.setBackground(MacStyle.ACCENT);
        newBtn.setOpaque(true);
        newBtn.setBorderPainted(false);
        newBtn.setFocusPainted(false);
        newBtn.setPreferredSize(new Dimension(0, 36));
        newBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        newBtn.setBorder(new EmptyBorder(0, 12, 0, 12));
        newBtn.addActionListener(e -> createProject());

        // Hover darken for newBtn
        newBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { newBtn.setBackground(new Color(0x006AEE)); }
            public void mouseExited(MouseEvent e)  { newBtn.setBackground(MacStyle.ACCENT); }
        });

        content.add(newBtn, BorderLayout.NORTH);

        // Project list
        listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(BG);

        JScrollPane scroll = new JScrollPane(listPanel);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BG);
        scroll.getVerticalScrollBar().setUnitIncrement(12);
        content.add(scroll, BorderLayout.CENTER);

        add(content, BorderLayout.CENTER);
        refreshList();
    }

    // ── Public API ────────────────────────────────────────────

    public void setOnCloseCallback(Runnable r) { this.onCloseCallback = r; }

    public boolean isOpen() { return curWidth > 0; }

    public void open() {
        refreshList();
        animateTo(PANEL_W);
    }

    public void close() {
        animateTo(0);
        if (onCloseCallback != null) onCloseCallback.run();
    }

    public void toggle() {
        if (curWidth < PANEL_W / 2) open(); else close();
    }

    // ── List rendering ────────────────────────────────────────

    public void refreshList() {
        listPanel.removeAll();
        List<ProjectManager.Project> list = pm.getProjects();

        if (list.isEmpty()) {
            JLabel empty = new JLabel("No projects yet.");
            empty.setFont(MacStyle.systemFont(12f));
            empty.setForeground(MacStyle.TEXT_SECONDARY);
            empty.setBorder(new EmptyBorder(16, 4, 0, 0));
            empty.setAlignmentX(Component.LEFT_ALIGNMENT);
            listPanel.add(empty);
        } else {
            for (ProjectManager.Project p : list) {
                listPanel.add(buildItem(p));
                listPanel.add(Box.createVerticalStrut(6));
            }
        }
        listPanel.revalidate();
        listPanel.repaint();
    }

    private JPanel buildItem(ProjectManager.Project p) {
        boolean isCurrent = (p == pm.getCurrent());
        Color baseBg = isCurrent ? SEL_BG : ITEM_BG;

        // Rounded card
        JPanel card = new JPanel(new BorderLayout(8, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
            }
            @Override public boolean isOpaque() { return false; }
        };
        card.setBackground(baseBg);
        card.setBorder(new EmptyBorder(10, 12, 10, 10));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Info section
        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);

        JLabel nameLabel = new JLabel(p.name);
        nameLabel.setFont(MacStyle.systemFont(Font.BOLD, 13f));
        nameLabel.setForeground(isCurrent ? MacStyle.ACCENT : MacStyle.TEXT_PRIMARY);
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        String display = p.path;
        if (display.length() > 28) display = "…" + display.substring(display.length() - 25);
        JLabel pathLabel = new JLabel(display);
        pathLabel.setFont(MacStyle.systemFont(11f));
        pathLabel.setForeground(MacStyle.TEXT_SECONDARY);
        pathLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        pathLabel.setToolTipText(p.path);

        info.add(nameLabel);
        info.add(Box.createVerticalStrut(2));
        info.add(pathLabel);

        // Remove button (×)
        JButton removeBtn = new JButton("×");
        removeBtn.setFont(MacStyle.systemFont(15f));
        removeBtn.setForeground(MacStyle.TEXT_SECONDARY);
        removeBtn.setPreferredSize(new Dimension(22, 22));
        removeBtn.setToolTipText("Remove from list");
        MacStyle.styleBtn(removeBtn);
        removeBtn.addActionListener(e -> {
            pm.remove(p);
            if (isCurrent) app.setTitle("Notes");
            refreshList();
        });

        card.add(info,      BorderLayout.CENTER);
        card.add(removeBtn, BorderLayout.EAST);

        // Hover + click
        Color hoverBg = isCurrent ? SEL_BG : new Color(0xE2E2EA);
        card.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { card.setBackground(hoverBg); card.repaint(); }
            public void mouseExited(MouseEvent e)  { card.setBackground(baseBg);  card.repaint(); }
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.getDeepestComponentAt(card, e.getX(), e.getY()) == removeBtn) return;
                if (!isCurrent) switchTo(p);
            }
        });

        return card;
    }

    // ── Project actions ───────────────────────────────────────

    private void createProject() {
        // Step 1: name
        String name = (String) JOptionPane.showInputDialog(
            app, "Project name:", "New Project",
            JOptionPane.PLAIN_MESSAGE, null, null, "My Project");
        if (name == null || name.isBlank()) return;

        // Step 2: folder
        JFileChooser fc = new JFileChooser();
        fc.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        fc.setDialogTitle("Choose folder for \"" + name.trim() + "\"");
        if (fc.showOpenDialog(app) != JFileChooser.APPROVE_OPTION) return;

        ProjectManager.Project p =
            new ProjectManager.Project(name.trim(), fc.getSelectedFile().getAbsolutePath());
        pm.add(p);
        switchTo(p);
    }

    private void switchTo(ProjectManager.Project p) {
        pm.setCurrent(p);
        app.openProject(p);
        refreshList();
    }

    // ── Slide animation (ease-out) ────────────────────────────

    private void animateTo(int target) {
        if (animTimer != null && animTimer.isRunning()) animTimer.stop();
        animTimer = new Timer(14, null);
        animTimer.addActionListener(e -> {
            int dist = target - curWidth;
            if (Math.abs(dist) <= 4) {
                curWidth = target;
                setPreferredSize(new Dimension(curWidth, 0));
                revalidateParent();
                animTimer.stop();
                return;
            }
            // Ease-out: step proportional to remaining distance
            curWidth += dist / 4;
            setPreferredSize(new Dimension(curWidth, 0));
            revalidateParent();
        });
        animTimer.start();
    }

    private void revalidateParent() {
        Container p = getParent();
        if (p != null) { p.revalidate(); p.repaint(); }
    }
}
