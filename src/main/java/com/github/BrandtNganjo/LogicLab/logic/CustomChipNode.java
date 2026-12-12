package com.github.BrandtNganjo.LogicLab.logic;

import java.util.Arrays;
import java.util.UUID;

public class CustomChipNode extends SimNode {
    private static final byte LOW = 0;
    private static final byte HIGH = 1;
    private static final byte UNKNOWN = 2;
    private static final int MAX_INTERNAL_CYCLES = 1000;

    private final CompiledChipTemplate template;
    private final byte[] wireStates;
    private final byte[] nextStates;

    public CustomChipNode(CompiledChipTemplate template) {
        this(template, UUID.randomUUID());
    }

    public CustomChipNode(CompiledChipTemplate template, UUID id) {
        super(template.name, id);
        this.template = template;
        this.wireStates = new byte[template.netCount];
        this.nextStates = new byte[template.netCount];
        Arrays.fill(this.wireStates, LOW);
        Arrays.fill(this.nextStates, LOW);

        for (String inName : template.inputNames) {
            inputs.add(new SimPin(false, this, inName));
        }
        for (String outName : template.outputNames) {
            outputs.add(new SimPin(true, this, outName));
        }
    }

    public String getChipName() {
        return template.name;
    }

    @Override
    public void computeNextState() {
        for (int i = 0; i < template.inputNets.length; i++) {
            byte val = toByte(inputs.get(i).getState());
            wireStates[template.inputNets[i]] = val;
            nextStates[template.inputNets[i]] = val;
        }

        int gates = template.gateCount;
        int[] aArr = template.nandA;
        int[] bArr = template.nandB;
        int[] outArr = template.nandOut;

        for (int cycle = 0; cycle < MAX_INTERNAL_CYCLES; cycle++) {
            for (int i = 0; i < gates; i++) {
                byte a = wireStates[aArr[i]];
                byte b = wireStates[bArr[i]];
                if(a == HIGH && b == HIGH) {
                    nextStates[outArr[i]] = LOW;
                } else {
                    nextStates[outArr[i]] = HIGH;
                }
            }

            boolean changed = false;
            for (int i = 0; i < gates; i++) {
                int outNet = outArr[i];
                if (wireStates[outNet] != nextStates[outNet]) {
                    wireStates[outNet] = nextStates[outNet];
                    changed = true;
                }
            }
            if (!changed) break;
        }

        for (int i = 0; i < template.outputNets.length; i++) {
            outputs.get(i).setNextState(fromByte(wireStates[template.outputNets[i]]));
        }
    }

    private static byte toByte(LogicState s) {
        return switch (s) {
            case LOW -> LOW;
            case HIGH -> HIGH;
            case UNKNOWN -> UNKNOWN;
        };
    }

    private static LogicState fromByte(byte b) {
        return switch (b) {
            case LOW -> LogicState.LOW;
            case HIGH -> LogicState.HIGH;
            default -> LogicState.UNKNOWN;
        };
    }
}