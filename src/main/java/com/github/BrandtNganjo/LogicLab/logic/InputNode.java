package com.github.BrandtNganjo.LogicLab.logic;

import java.util.UUID;

public class InputNode extends SimNode{
    public final SimPin output;
    private LogicState value = LogicState.LOW;

    public InputNode() {
        this(UUID.randomUUID());
    }

    public  InputNode(UUID id) {
        super("Input", id);
        this.output = new SimPin(true, this, "OUT");
        outputs.add(output);
    }

    public LogicState getValue() {
        return value;
    }

    public void setValue(LogicState value) {
        this.value = value;
    }

    public void toggle() {
        this.value = (this.value == LogicState.HIGH) ? LogicState.LOW : LogicState.HIGH;
    }

    @Override
    public void computeNextState() {
        output.setNextState(value);
    }
}
