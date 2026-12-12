package com.github.BrandtNganjo.LogicLab.UI;

import com.github.BrandtNganjo.LogicLab.serialization.ChipLibrary;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;

public class AppWindow extends JFrame {
    private static final String SANDBOX = "SANDBOX";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel container = new JPanel(cardLayout);
    private final SandboxScreen sandboxScreen;
    private final ChipPaletteDialogue chipPalette;

    public AppWindow(ChipLibrary chipLibrary) {
        super("LogicLab");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);

        this.sandboxScreen = new SandboxScreen(chipLibrary);
        container.add(sandboxScreen, SANDBOX);

        this.chipPalette = new ChipPaletteDialogue(
                this,
                chipLibrary,
                sandboxScreen::spawnBuiltin,
                sandboxScreen::spawnCustomChip
        );

        setJMenuBar(createMenuBar());
        add(container);
        showSandbox();
        setVisible(true);

        chipPalette.setLocation(getX() + getWidth() + 10, getY());
        chipPalette.setVisible(true);
    }

    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        int shortcutMask = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();

        JMenu fileMenu = new JMenu("File");

        JMenuItem saveChipItem = new JMenuItem("Save as Chip...");
        saveChipItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, shortcutMask));
        saveChipItem.addActionListener(e -> {
            if(sandboxScreen.saveCurrentAsChip()) {
                chipPalette.refreshChips();
            }
        });

        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> dispose());

        fileMenu.add(saveChipItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        JMenu editMenu = new JMenu("Edit");
        JMenuItem clearItem = new JMenuItem("Clear Workspace");
        clearItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, shortcutMask));
        clearItem.addActionListener(e -> sandboxScreen.clearWorkspace());
        editMenu.add(clearItem);

        JMenu viewMenu = new JMenu("View");
        JCheckBoxMenuItem togglePalette = new JCheckBoxMenuItem("Chip Palette", true);
        togglePalette.addActionListener(e -> chipPalette.setVisible(togglePalette.isSelected()));
        viewMenu.add(togglePalette);

        menuBar.add(fileMenu);
        menuBar.add(editMenu);
        menuBar.add(viewMenu);

        return menuBar;
    }

    public void showSandbox() {
        cardLayout.show(container, SANDBOX);
    }
}
