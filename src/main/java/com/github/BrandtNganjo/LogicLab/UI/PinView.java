package com.github.BrandtNganjo.LogicLab.UI;

import com.github.BrandtNganjo.LogicLab.logic.LogicState;
import com.github.BrandtNganjo.LogicLab.logic.SimPin;

import java.awt.*;

public class PinView {
    public static final int RADIUS = 6;
    public final SimPin model;
    public int x;
    public int y;

    public PinView(SimPin model) {
        this.model = model;
    }

    public boolean contains(int px, int py) {
        int dx = px - x;
        int dy = py - y;
        return (dx * dx) + (dy * dy) <= (RADIUS * RADIUS);
    }

    public void draw(Graphics2D g2d) {
        LogicState state = model.getState();
        if(state == LogicState.HIGH) {
            g2d.setColor(new Color(96, 204, 108));
        } else if(state == LogicState.UNKNOWN) {
            g2d.setColor(Color.YELLOW);
        } else {
            g2d.setColor(new Color(40, 40, 40));
        }

        g2d.fillOval(x - RADIUS, y - RADIUS, RADIUS * 2, RADIUS * 2);
    }
}
