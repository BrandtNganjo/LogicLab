package com.github.BrandtNganjo.LogicLab.UI;

import com.github.BrandtNganjo.LogicLab.logic.InputNode;
import com.github.BrandtNganjo.LogicLab.logic.NANDNode;
import com.github.BrandtNganjo.LogicLab.logic.OutputNode;
import com.github.BrandtNganjo.LogicLab.logic.SimNode;
import com.github.BrandtNganjo.LogicLab.logic.SimPin;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class NodeView {
    public final SimNode model;
    public int x, y, width, height;

    public final List<PinView> inputViews = new ArrayList<>();
    public final List<PinView> outputViews = new ArrayList<>();

    public NodeView(SimNode model, int x, int y) {
        this.model = model;
        this.x = x;
        this.y = y;

        for(SimPin pin : model.getInputs()) {
            inputViews.add(new PinView(pin));
        }
        for(SimPin pin : model.getOutputs()) {
            outputViews.add(new PinView(pin));
        }

        updateSizeAndPins();
    }

    public void updateSizeAndPins() {
        int pinCount = Math.max(1, Math.max(inputViews.size(), outputViews.size()));
        height = Math.max(40, pinCount * 24);
        width = Math.max(80, height * 2);

        positionPins(inputViews, false);
        positionPins(outputViews, true);
    }

    private void positionPins(List<PinView> pins, boolean isOutput) {
        for(int i = 0; i < pins.size(); i++) {
            PinView pin = pins.get(i);
            pin.x = isOutput ? x + width : x;
            pin.y = y + ((i + 1) * height) / (pins.size() + 1);
        }
    }

    public boolean contains(int px, int py) {
        return px >= x && px <= x + width && py >= y && py <= y + height;
    }

    public PinView getPinAt(int px, int py) {
        for(PinView p : inputViews) {
            if(p.contains(px, py)) return p;
        }
        for(PinView p : outputViews) {
            if(p.contains(px, py)) return p;
        }
        return null;
    }

    public void draw(Graphics2D g2d) {
        if(model instanceof InputNode) {
            g2d.setColor(Color.MAGENTA);
        } else if(model instanceof OutputNode) {
            g2d.setColor(Color.ORANGE);
        } else if(model instanceof NANDNode) {
            g2d.setColor(new Color(75, 45, 95));
        } else {
            g2d.setColor(new Color(60, 80, 110));
        }

        g2d.fillRoundRect(x, y, width, height, 12, 12);
        g2d.setColor(Color.WHITE);
        g2d.drawRoundRect(x, y, width, height, 12, 12);

        FontMetrics fm = g2d.getFontMetrics();
        String label = model.getName();
        int textX = x + (width - fm.stringWidth(label)) / 2;
        int textY = y + (height - fm.getHeight()) / 2 + fm.getAscent();
        g2d.drawString(label, textX, textY);
    }

    public void drawPins(Graphics2D g2d) {
        for(PinView p : inputViews) p.draw(g2d);
        for(PinView p : outputViews) p.draw(g2d);
    }
}