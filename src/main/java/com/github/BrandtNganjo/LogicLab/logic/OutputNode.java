package com.github.BrandtNganjo.LogicLab.logic;

import java.util.UUID;

public class OutputNode extends SimNode{
    public final SimPin input;

    public OutputNode() {
        this(UUID.randomUUID());
    }

    public OutputNode(UUID id) {
        super("Output", id);
        this.input = new SimPin(false, this, "IN");
        inputs.add(input);
    }

    public LogicState getState() {
        return input.getState();
    }

    @Override
    public void computeNextState() {
    }
}
