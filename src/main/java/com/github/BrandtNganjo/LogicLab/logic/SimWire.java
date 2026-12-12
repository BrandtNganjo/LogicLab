package com.github.BrandtNganjo.LogicLab.logic;

public class SimWire {
    public final SimPin start;
    public final SimPin end;

    public SimWire(SimPin start, SimPin end) {
        this.start = start;
        this.end = end;
        start.addOutgoingWire(this);
    }

    public void disconnect() {
        start.removeOutgoingWire(this);
    }
}
