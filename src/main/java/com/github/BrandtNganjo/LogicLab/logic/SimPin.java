package com.github.BrandtNganjo.LogicLab.logic;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

public class SimPin {
    public final boolean isOutput;
    public final SimNode parent;
    private final String name;

    private final List<SimWire> outgoingWires = new ArrayList<>();
    private LogicState currentState = LogicState.LOW;
    private LogicState nextState = LogicState.LOW;

    public SimPin(boolean isOutput, SimNode parent, String name) {
        this.isOutput = isOutput;
        this.parent = parent;
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public LogicState getState() {
        return currentState;
    }

    public void setNextState(LogicState state) {
        this.nextState = state;
    }

    public boolean commitState() {
        if (currentState == nextState) {
            return false;
        }
        currentState = nextState;
        return true;
    }

    public boolean setState(LogicState state) {
        if (currentState == state) {
            return false;
        }
        currentState = state;
        nextState = state;
        return true;
    }

    public boolean resetState() {
        return setState(LogicState.LOW);
    }

    public List<SimWire> getOutgoingWires() {
        return Collections.unmodifiableList(outgoingWires);
    }

    void addOutgoingWire(SimWire wire) {
        if(wire != null && !outgoingWires.contains(wire)) {
            outgoingWires.add(wire);
        }
    }

    void removeOutgoingWire(SimWire wire) {
        outgoingWires.remove(wire);
    }
}
