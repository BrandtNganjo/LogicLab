package com.github.BrandtNganjo.LogicLab.logic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public abstract class SimNode {
    private final UUID id;
    private String name;

    protected final List<SimPin> inputs = new ArrayList<>();
    protected final List<SimPin> outputs = new ArrayList<>();

    public SimNode(String name) {
        this(name, UUID.randomUUID());
    }

    public SimNode(String name, UUID id) {
        this.name = name;
        this.id = id;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<SimPin> getInputs() {
        return Collections.unmodifiableList(inputs);
    }

    public List<SimPin> getOutputs() {
        return Collections.unmodifiableList(outputs);
    }

    public SimPin getInput(String pinName) {
        for (SimPin pin : inputs) {
            if (pin.getName().equals(pinName)) return pin;
        }
        return null;
    }

    public SimPin getOutput(String pinName) {
        for (SimPin pin : outputs) {
            if (pin.getName().equals(pinName)) return pin;
        }
        return null;
    }

    public abstract void computeNextState();
}
