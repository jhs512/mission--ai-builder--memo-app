package org.example;

import javax.swing.*;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;

public class FindReplaceDialog extends JDialog {
    private final JTextComponent target;
    private JTextField findField, replaceField;
    private JCheckBox caseBox;
    private JLabel resultLabel;

    public FindReplaceDialog(Frame owner, JTextComponent target) {
        super(owner, "Find & Replace", false);
        this.target = target;
        buildUI();
        pack();
        setLocationRelativeTo(owner);
        setResizable(false);
    }

    private void buildUI() {
        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(MacStyle.WINDOW_BG);
        root.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(4, 4, 4, 4);
        gc.fill = GridBagConstraints.HORIZONTAL;

        Font f = MacStyle.systemFont(13f);

        gc.gridx = 0; gc.gridy = 0; gc.weightx = 0;
        root.add(lbl("Find:", f), gc);
        gc.gridx = 1; gc.weightx = 1;
        findField = field(f);
        root.add(findField, gc);

        gc.gridx = 0; gc.gridy = 1; gc.weightx = 0;
        root.add(lbl("Replace:", f), gc);
        gc.gridx = 1; gc.weightx = 1;
        replaceField = field(f);
        root.add(replaceField, gc);

        gc.gridx = 1; gc.gridy = 2;
        caseBox = new JCheckBox("Match case");
        caseBox.setFont(f);
        caseBox.setOpaque(false);
        root.add(caseBox, gc);

        gc.gridy = 3;
        resultLabel = new JLabel(" ");
        resultLabel.setFont(MacStyle.systemFont(11f));
        resultLabel.setForeground(MacStyle.TEXT_SECONDARY);
        root.add(resultLabel, gc);

        // Buttons
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);

        JButton findNext    = btn("Find Next",    f, e -> findNext());
        JButton replaceOne  = btn("Replace",       f, e -> replaceOne());
        JButton replaceAll  = btn("Replace All",   f, e -> replaceAll());
        JButton close       = btn("Close",         f, e -> dispose());

        buttons.add(close);
        buttons.add(replaceAll);
        buttons.add(replaceOne);
        buttons.add(findNext);

        gc.gridx = 0; gc.gridy = 4; gc.gridwidth = 2; gc.weightx = 1;
        root.add(buttons, gc);

        setContentPane(root);

        getRootPane().setDefaultButton(findNext);
        findField.addActionListener(e -> findNext());

        // ESC closes
        getRootPane().registerKeyboardAction(e -> dispose(),
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
            JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private JLabel lbl(String text, Font f) {
        JLabel l = new JLabel(text);
        l.setFont(f);
        l.setForeground(MacStyle.TEXT_PRIMARY);
        return l;
    }

    private JTextField field(Font f) {
        JTextField tf = new JTextField(22);
        tf.setFont(f);
        tf.setPreferredSize(new Dimension(220, 28));
        return tf;
    }

    private JButton btn(String text, Font f, ActionListener al) {
        JButton b = new JButton(text);
        b.setFont(f);
        b.addActionListener(al);
        return b;
    }

    private void findNext() {
        String query = findField.getText();
        if (query.isEmpty()) return;
        String content = target.getText();
        if (!caseBox.isSelected()) { query = query.toLowerCase(); content = content.toLowerCase(); }

        int from = target.getSelectionEnd();
        int idx = content.indexOf(query, from);
        if (idx < 0) idx = content.indexOf(query, 0); // wrap around
        if (idx >= 0) {
            target.setSelectionStart(idx);
            target.setSelectionEnd(idx + findField.getText().length());
            target.requestFocusInWindow();
            resultLabel.setText(" ");
        } else {
            resultLabel.setText("Not found.");
        }
    }

    private void replaceOne() {
        if (target.getSelectedText() != null && !target.getSelectedText().isEmpty()) {
            target.replaceSelection(replaceField.getText());
        }
        findNext();
    }

    private void replaceAll() {
        String query   = findField.getText();
        String replace = replaceField.getText();
        if (query.isEmpty()) return;

        String content = target.getText();
        String pattern = caseBox.isSelected() ? query : "(?i)" + java.util.regex.Pattern.quote(query);
        String result  = content.replaceAll(pattern, java.util.regex.Matcher.quoteReplacement(replace));
        target.setText(result);
        int count = (content.split(caseBox.isSelected() ? query : "(?i)" + java.util.regex.Pattern.quote(query), -1).length) - 1;
        resultLabel.setText(count + " replacement(s) made.");
    }
}
