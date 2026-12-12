package com.github.BrandtNganjo.LogicLab.logic;

import java.util.UUID;

public class NANDNode extends SimNode {
    public final SimPin inputA;
    public final SimPin inputB;
    public final SimPin output;

    public NANDNode() {
        this(UUID.randomUUID());
    }

    public NANDNode(UUID id) {
        super("NAND", id);
        this.inputA = new SimPin(false, this, "A");
        this.inputB = new SimPin(false, this, "B");
        this.output = new SimPin(true, this, "OUT");
        inputs.add(inputA);
        inputs.add(inputB);
        outputs.add(output);
    }

    @Override
    public void computeNextState() {
        boolean a = inputA.getState() == LogicState.HIGH;
        boolean b = inputB.getState() == LogicState.HIGH;

        if(a && b) {
            output.setNextState(LogicState.LOW);
        } else {
            output.setNextState(LogicState.HIGH);
        }
    }
}