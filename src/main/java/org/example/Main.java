package org.example;

import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.*;
import java.awt.*;

public class Main {
    public static void main(String[] args) {
        System.setProperty("apple.laf.useScreenMenuBar", "true");
        System.setProperty("apple.awt.application.name", "Notes");

        SwingUtilities.invokeLater(() -> {
            FlatLightLaf.setup();

            // macOS-inspired FlatLaf tweaks
            UIManager.put("Button.arc", 8);
            UIManager.put("Component.arc", 8);
            UIManager.put("TextComponent.arc", 6);
            UIManager.put("TabbedPane.tabHeight", 36);
            UIManager.put("TabbedPane.selectedBackground", Color.WHITE);
            UIManager.put("TabbedPane.hoverBackground", new Color(0, 0, 0, 12));
            UIManager.put("ScrollBar.width", 8);
            UIManager.put("ScrollBar.thumbInsets", new Insets(2, 2, 2, 2));
            UIManager.put("ScrollBar.thumbArc", 999);
            UIManager.put("ComboBox.padding", new Insets(2, 6, 2, 6));
            UIManager.put("defaultFont", MacStyle.systemFont(13f));

            new NotepadApp().setVisible(true);
        });
    }
}
