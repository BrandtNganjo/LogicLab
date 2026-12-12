package com.github.BrandtNganjo.LogicLab.UI;

import com.github.BrandtNganjo.LogicLab.logic.*;
import com.github.BrandtNganjo.LogicLab.serialization.ChipLibrary;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;

public class SandboxScreen extends JPanel{

    private final ChipLibrary chipLibrary;
    private final GraphPanel graphPanel;
    private int spawnOffset = 0;

    public SandboxScreen(ChipLibrary chipLibrary) {
        this.chipLibrary = chipLibrary;
        setLayout(new BorderLayout());
        this.graphPanel = new GraphPanel();
        add(graphPanel, BorderLayout.CENTER);
    }

    public void spawnBuiltin(String type) {
        switch(type) {
            case "INPUT": {
                String name = JOptionPane.showInputDialog(this, "Input pin name:", "IN");
                if(name != null && !name.isBlank()) {
                    InputNode node = new InputNode();
                    node.setName(name.trim());
                    spawnNode(node);
                }
            }
                break;
            case "OUTPUT": {
                String name = JOptionPane.showInputDialog(this, "Input pin name:", "OUT");
                if(name != null && !name.isBlank()) {
                    OutputNode node = new OutputNode();
                    node.setName(name.trim());
                    spawnNode(node);
                }
            }
                break;
            case "NAND": {
                spawnNode(new NANDNode());
            }
                break;
        }
    }

    public void spawnCustomChip(String chipName) {
        try {
            CustomChipNode chip = chipLibrary.instantiate(chipName);
            spawnNode(chip);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Failed to load chip: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean saveCurrentAsChip() {
        String chipName = JOptionPane.showInputDialog(this, "Enter chip name (e.g. NOT, AND, SR_LATCH):");
        if(chipName == null || chipName.isBlank()) return false;

        chipName = chipName.trim().replaceAll("[^a-zA-Z0-9_-]+", "_");

        try {
            chipLibrary.saveChip(chipName, graphPanel.circuit, graphPanel.getNodePositions());
            JOptionPane.showMessageDialog(this, "Saved chip: " + chipName, "Saved Chip Successfully!", JOptionPane.INFORMATION_MESSAGE);
            return true;
        } catch(IOException ex) {
            JOptionPane.showMessageDialog(this, "Failed to save chip: " + ex.getMessage(), "ERROR", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    public void clearWorkspace() {
        graphPanel.clear();
        spawnOffset = 0;
    }

    private void spawnNode(SimNode node) {
        int x = 100 + (spawnOffset % 6) * 30;
        int y = 100 + (spawnOffset % 6) * 30;
        spawnOffset++;
        graphPanel.addNode(node, x, y);
    }
}
