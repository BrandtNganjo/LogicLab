package com.github.BrandtNganjo.LogicLab.UI;

import com.github.BrandtNganjo.LogicLab.serialization.ChipLibrary;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.IOException;
import java.util.function.Consumer;
import java.util.List;

public class ChipPaletteDialogue extends JDialog{
    private final ChipLibrary chipLibrary;
    private final Consumer<String> onBuiltinSelected;
    private final Consumer<String> onCustomChipSelected;
    private final JPanel customChipsPanel = new JPanel();

    public ChipPaletteDialogue(
            JFrame owner,
            ChipLibrary chipLibrary,
            Consumer<String> onBuiltinSelected,
            Consumer<String> onCustomChipSelected
    ) {
        super(owner, "Chips", false);
        this.chipLibrary = chipLibrary;
        this.onBuiltinSelected = onBuiltinSelected;
        this.onCustomChipSelected = onCustomChipSelected;

        setSize(220, 480);
        setLayout(new BorderLayout(0, 8));

        JPanel builtinsPanel = new JPanel(new GridLayout(0, 1, 0, 6));
        builtinsPanel.setBorder(new EmptyBorder(10, 10, 6, 10));
        builtinsPanel.add(new JLabel("Primitives"));
        builtinsPanel.add(makeChipButton("+ Input", () -> onBuiltinSelected.accept("INPUT")));
        builtinsPanel.add(makeChipButton("+ Output", () -> onBuiltinSelected.accept("OUTPUT")));
        builtinsPanel.add(makeChipButton("+ NAND", () -> onBuiltinSelected.accept("NAND")));

        add(builtinsPanel, BorderLayout.NORTH);

        customChipsPanel.setLayout(new BoxLayout(customChipsPanel, BoxLayout.Y_AXIS));
        customChipsPanel.setBorder(new EmptyBorder(6, 10, 10, 10));

        JScrollPane scrollPane = new JScrollPane(customChipsPanel);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Saved Chips"));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);

        refreshChips();
    }

    public void refreshChips() {
        customChipsPanel.removeAll();
        try {
            List<String> chips = chipLibrary.listChips();
            if(chips.isEmpty()) {
                JLabel empty = new JLabel("No saved chips yet");
                empty.setForeground(Color.GRAY);
                customChipsPanel.add(empty);
            } else {
                for(String chipName : chips) {
                    JButton btn = makeChipButton(chipName, () -> onCustomChipSelected.accept(chipName));
                    btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
                    customChipsPanel.add(btn);
                    customChipsPanel.add(Box.createVerticalStrut(6));
                }
            }
        } catch (IOException ex) {
            customChipsPanel.add(new JLabel("Error loading chips"));
        }
        customChipsPanel.revalidate();
        customChipsPanel.repaint();
    }

    private JButton makeChipButton(String text, Runnable action) {
        JButton btn = new JButton(text);
        btn.setFocusable(false);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.addActionListener(e -> action.run());
        return btn;
    }
}
