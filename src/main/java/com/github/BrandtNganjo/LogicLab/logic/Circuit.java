package com.github.BrandtNganjo.LogicLab.logic;

import java.util.List;
import java.util.ArrayList;
import java.util.Set;
import java.util.HashSet;
import java.util.Collections;

public class Circuit {
    private final List<SimNode> nodes = new ArrayList<>();
    private final List<SimWire> wires = new ArrayList<>();

    public List<SimNode> getNodes() {
        return Collections.unmodifiableList(nodes);
    }

    public List<SimWire> getWires() {
        return Collections.unmodifiableList(wires);
    }

    public void addNode(SimNode node) {
        if(node == null) throw new IllegalArgumentException( "Node cannot be null");
        if(!nodes.contains(node)) {
            nodes.add(node);
        }
    }

    public Set<SimNode> removeNode(SimNode node) {
        Set<SimNode> affected = new HashSet<>();

        if(node == null || !nodes.remove(node)) return affected;

        List<SimWire> toRemove = new ArrayList<>();

        for(SimWire wire : wires) {
            if(wire.start.parent == node || wire.end.parent == node) {
                toRemove.add(wire);
            }
        }

        for(SimWire wire : toRemove) {
            wires.remove(wire);
            wire.disconnect();
            if(wire.end.parent != node) {
                wire.end.resetState();
                affected.add(wire.end.parent);
            }
        }
        return affected;
    }

    public SimWire connect(SimPin output, SimPin input) {
        if(output == null || input == null) {
            throw new IllegalArgumentException("Pins cannot be null");
        }

        if(!output.isOutput || input.isOutput) {
            throw new IllegalArgumentException("A connection must go output -> input");
        }

        SimWire existing = null;

        for(SimWire wire : wires) {
            if(wire.end == input) {
                existing = wire;
                break;
            }
        }

        if(existing != null) {
            wires.remove(existing);
            existing.disconnect();
        }

        SimWire wire = new SimWire(output, input);
        wires.add(wire);
        input.setState(output.getState());
        return wire;
    }

    public SimNode removeWire(SimWire wire) {
        if(wire == null || !wires.remove(wire)) return null;
        wire.disconnect();
        wire.end.resetState();
        return wire.end.parent;
    }

    public Set<SimNode> removeConnectionsAt(SimPin pin) {
        Set<SimNode> affected = new HashSet<>();
        if(pin == null) return affected;

        List<SimWire> toRemove = new ArrayList<>();
        for(SimWire wire : wires) {
            if((pin.isOutput && wire.start == pin)
            || (!pin.isOutput && wire.end == pin)) {
                toRemove.add(wire);
            }
        }

        for(SimWire wire : toRemove) {
            wires.remove(wire);
            wire.disconnect();
            wire.end.resetState();
            affected.add(wire.end.parent);
        }
        return affected;
    }
}
