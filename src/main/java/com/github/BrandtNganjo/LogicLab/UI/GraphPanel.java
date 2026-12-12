package com.github.BrandtNganjo.LogicLab.UI;

import com.github.BrandtNganjo.LogicLab.logic.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.CubicCurve2D;
import java.util.*;
import java.util.List;

public class GraphPanel extends JPanel {

    private static final int PIN_HIT_RADIUS = PinView.RADIUS + 5;

    public Circuit circuit;
    public LogicSim simulator;

    private final List<NodeView> nodeViews = new ArrayList<>();
    private final Map<SimPin, PinView> pinViews = new HashMap<>();

    private NodeView draggedNode;
    private int dragOffsetX;
    private int dragOffsetY;

    private PinView wiringFrom;
    private PinView hoveredPin;
    private SimWire hoveredWire;

    private int mouseX;
    private int mouseY;

    public GraphPanel() {
        this(new Circuit(), Map.of());
    }

    public GraphPanel(Circuit circuit) {
        this(circuit, Map.of());
    }

    public GraphPanel(Circuit circuit, Map<UUID, Point> positions) {
        setBackground(new Color(30, 30, 30));
        this.circuit = circuit;
        this.simulator = new LogicSim(circuit);

        int defaultX = 60;
        for(SimNode node : circuit.getNodes()) {
            Point pos = positions.getOrDefault(node.getId(), new Point(defaultX, 100));
            registerView(new NodeView(node, pos.x, pos.y));
            defaultX += 120;
        }

        simulator.evaluateAll();
        initiateMouseListeners();
    }

    public void clear() {
        this.circuit = new Circuit();
        this.simulator = new LogicSim(circuit);
        nodeViews.clear();
        pinViews.clear();
        draggedNode = null;
        wiringFrom = null;
        hoveredPin = null;
        hoveredWire = null;
        repaint();
    }

    public void addNode(SimNode node, int x, int y) {
        circuit.addNode(node);
        registerView(new NodeView(node, x, y));
        simulator.markDirty(node);
        simulator.settle();
        repaint();
    }

    public Map<UUID, Point> getNodePositions() {
        Map<UUID, Point> positions = new HashMap<>();
        for(NodeView view : nodeViews) {
            positions.put(view.model.getId(), new Point(view.x, view.y));
        }
        return positions;
    }

    private void registerView(NodeView view) {
        nodeViews.add(view);
        for(PinView pv : view.inputViews) pinViews.put(pv.model, pv);
        for(PinView pv : view.outputViews) pinViews.put(pv.model, pv);
    }

    private void initiateMouseListeners() {
        MouseAdapter ma = new MouseAdapter() {

            @Override
            public void mousePressed(MouseEvent e) {
                mouseX = e.getX();
                mouseY = e.getY();

                if(SwingUtilities.isRightMouseButton(e)) {
                    handleRightClick(mouseX, mouseY);
                    return;
                }

                if(SwingUtilities.isLeftMouseButton(e)) {
                    PinView pin = getPinAt(mouseX, mouseY);
                    if(pin != null) {
                        wiringFrom = pin;
                        hoveredPin = null;
                        repaint();
                        return;
                    }

                    for(int i = nodeViews.size() - 1; i >= 0; i--) {
                        NodeView view = nodeViews.get(i);
                        if(view.contains(mouseX, mouseY)) {
                            draggedNode = view;
                            dragOffsetX = mouseX - view.x;
                            dragOffsetY = mouseY - view.y;
                            nodeViews.remove(i);
                            nodeViews.add(view);
                            repaint();
                            return;
                        }
                    }
                }
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                mouseX = e.getX();
                mouseY = e.getY();

                if(wiringFrom != null) {
                    hoveredPin = findCompatibleTargetAt(mouseX, mouseY, wiringFrom);
                    repaint();
                    return;
                }

                if(draggedNode != null) {
                    draggedNode.x = mouseX - dragOffsetX;
                    draggedNode.y = mouseY - dragOffsetY;
                    draggedNode.updateSizeAndPins();
                    repaint();
                }
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                mouseX = e.getX();
                mouseY = e.getY();

                PinView prevPin = hoveredPin;
                SimWire prevWire = hoveredWire;

                if(wiringFrom != null) {
                    hoveredPin = findCompatibleTargetAt(mouseX, mouseY, wiringFrom);
                    hoveredWire = null;
                } else {
                    hoveredPin = getPinAt(mouseX, mouseY);
                    hoveredWire =(hoveredPin == null) ? findWireAt(mouseX, mouseY) : null;
                }

                if(hoveredPin != prevPin || hoveredWire != prevWire) {
                    repaint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                mouseX = e.getX();
                mouseY = e.getY();

                if(wiringFrom != null) {
                    PinView target = findCompatibleTargetAt(mouseX, mouseY, wiringFrom);
                    if(target != null) {
                        SimPin out = wiringFrom.model.isOutput ? wiringFrom.model : target.model;
                        SimPin in = wiringFrom.model.isOutput ? target.model : wiringFrom.model;
                        connect(out, in);
                    }
                    wiringFrom = null;
                    hoveredPin = getPinAt(mouseX, mouseY);
                    repaint();
                }

                draggedNode = null;
            }
        };

        addMouseListener(ma);
        addMouseMotionListener(ma);
    }

    private PinView getPinAt(int x, int y) {
        for(int i = nodeViews.size() - 1; i >= 0; i--) {
            NodeView nv = nodeViews.get(i);
            for(PinView p : nv.inputViews) {
                if(isNearPin(p, x, y)) return p;
            }
            for(PinView p : nv.outputViews) {
                if(isNearPin(p, x, y)) return p;
            }
        }
        return null;
    }

    private PinView findCompatibleTargetAt(int x, int y, PinView source) {
        for(NodeView view : nodeViews) {
            List<PinView> candidates = source.model.isOutput ? view.inputViews : view.outputViews;
            for(PinView pin : candidates) {
                if(isNearPin(pin, x, y)) return pin;
            }
        }
        return null;
    }

    private boolean isNearPin(PinView p, int x, int y) {
        int dx = x - p.x;
        int dy = y - p.y;
        return(dx * dx + dy * dy) <=(PIN_HIT_RADIUS * PIN_HIT_RADIUS);
    }

    private void connect(SimPin output, SimPin input) {
        try {
            circuit.connect(output, input);
            simulator.markDirty(input.parent);
            simulator.settle();
        } catch(IllegalArgumentException e) {
            System.out.println("Could not connect pins: " + e.getMessage());
        }
        repaint();
    }

    private void handleRightClick(int x, int y) {
        PinView pin = getPinAt(x, y);
        if(pin != null) {
            if(pin.model.isOutput && pin.model.parent instanceof InputNode inputNode) {
                inputNode.toggle();
                simulator.markDirty(inputNode);
                simulator.settle();
                repaint();
                return;
            }

            simulator.markDirty(circuit.removeConnectionsAt(pin.model));
            simulator.settle();
            repaint();
            return;
        }

        SimWire wire = findWireAt(x, y);
        if(wire != null) {
            simulator.markDirty(circuit.removeWire(wire));
            simulator.settle();
            hoveredWire = null;
            repaint();
        }

        for(int i = nodeViews.size() - 1; i >= 0; i--) {
            NodeView view = nodeViews.get(i);
            if(view.contains(x, y)) {
                removeNodeView(view);
                return;
            }
        }
    }

    private SimWire findWireAt(int x, int y) {
        for(SimWire wire : circuit.getWires()) {
            PinView start = pinViews.get(wire.start);
            PinView end = pinViews.get(wire.end);
            if(start == null || end == null) continue;

            if(distanceToBezier(x, y, start.x, start.y, end.x, end.y) <= 8) {
                return wire;
            }
        }
        return null;
    }

    private void removeNodeView(NodeView view) {
        Set<SimNode> affected = circuit.removeNode(view.model);
        nodeViews.remove(view);
        for(PinView pv : view.inputViews) pinViews.remove(pv.model);
        for(PinView pv : view.outputViews) pinViews.remove(pv.model);
        if(draggedNode == view) draggedNode = null;

        simulator.markDirty(affected);
        simulator.settle();
        repaint();
    }

    private CubicCurve2D makeWireCurve(int x1, int y1, int x2, int y2) {
        double dx = Math.max(40, Math.abs(x2 - x1) * 0.5);
        return new CubicCurve2D.Double(x1, y1, x1 + dx, y1, x2 - dx, y2, x2, y2);
    }

    private double distanceToBezier(double px, double py, int x1, int y1, int x2, int y2) {
        double dx = Math.max(40, Math.abs(x2 - x1) * 0.5);
        double cx1 = x1 + dx, cy1 = y1;
        double cx2 = x2 - dx, cy2 = y2;
        double minDist = Double.MAX_VALUE;
        int steps = 20;
        for(int i = 0; i <= steps; i++) {
            double t = i /(double) steps;
            double u = 1 - t;
            double bx = u*u*u*x1 + 3*u*u*t*cx1 + 3*u*t*t*cx2 + t*t*t*x2;
            double by = u*u*u*y1 + 3*u*u*t*cy1 + 3*u*t*t*cy2 + t*t*t*y2;
            minDist = Math.min(minDist, Math.hypot(px - bx, py - by));
        }
        return minDist;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d =(Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 1. Draw nodes
        for(NodeView view : nodeViews) {
            view.draw(g2d);
        }

        // 2. Draw wires
        for(SimWire w : circuit.getWires()) {
            PinView start = pinViews.get(w.start);
            PinView end = pinViews.get(w.end);
            if(start == null || end == null) continue;

            boolean isHovered =(w == hoveredWire);
            g2d.setStroke(new BasicStroke(isHovered ? 5f : 3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            if(isHovered) {
                g2d.setColor(Color.WHITE);
            } else if(w.start.getState() == LogicState.HIGH) {
                g2d.setColor(new Color(96, 204, 108));
            } else {
                g2d.setColor(new Color(140, 140, 140));
            }

            g2d.draw(makeWireCurve(start.x, start.y, end.x, end.y));
        }

        // 3. Draw active wiring preview(snaps to valid hoveredPin)
        if(wiringFrom != null) {
            int targetX =(hoveredPin != null) ? hoveredPin.x : mouseX;
            int targetY =(hoveredPin != null) ? hoveredPin.y : mouseY;

            g2d.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2d.setColor(hoveredPin != null ? new Color(96, 204, 108) : Color.YELLOW);

            if(wiringFrom.model.isOutput) {
                g2d.draw(makeWireCurve(wiringFrom.x, wiringFrom.y, targetX, targetY));
            } else {
                g2d.draw(makeWireCurve(targetX, targetY, wiringFrom.x, wiringFrom.y));
            }
        }

        // 4. Draw pins
        for(NodeView view : nodeViews) {
            view.drawPins(g2d);
        }

        // 5. Draw hover ring + pin name label
        if(hoveredPin != null) {
            g2d.setColor(wiringFrom != null ? new Color(96, 204, 108) : Color.YELLOW);
            g2d.setStroke(new BasicStroke(2));
            g2d.drawOval(
                    hoveredPin.x - PinView.RADIUS - 4,
                    hoveredPin.y - PinView.RADIUS - 4,
                   (PinView.RADIUS + 4) * 2,
                   (PinView.RADIUS + 4) * 2
            );

            String label = hoveredPin.model.getName();
            FontMetrics fm = g2d.getFontMetrics();
            int lx = hoveredPin.x - fm.stringWidth(label) / 2;
            int ly = hoveredPin.y - PinView.RADIUS - 8;
            g2d.setColor(new Color(20, 20, 20, 210));
            g2d.fillRoundRect(lx - 4, ly - fm.getAscent(), fm.stringWidth(label) + 8, fm.getHeight(), 6, 6);
            g2d.setColor(Color.WHITE);
            g2d.drawString(label, lx, ly);
        }
    }
}