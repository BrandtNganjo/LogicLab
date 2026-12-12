package com.github.BrandtNganjo.LogicLab.logic;

import java.util.Collection;
import java.util.Set;
import java.util.LinkedHashSet;

public class LogicSim {

    public enum SimulationStatus{
        STABLE,
        UNSTABLE
    }

    private static final int MAX_DELTA_CYCLES = 10000;

    private final Circuit circuit;
    private final Set<SimNode> dirtyNodes = new LinkedHashSet<>();
    private SimulationStatus status = SimulationStatus.STABLE;
    private boolean evaluating;

    public LogicSim(Circuit circuit) {
        if(circuit == null) {
            throw new IllegalArgumentException("Circuit cannot be null");
        }
        this.circuit = circuit;
    }

    public SimulationStatus getStatus() {
        return status;
    }

    public boolean isStable() {
        return status == SimulationStatus.STABLE;
    }

    public void markDirty(SimNode node) {
        if(node != null) {
            dirtyNodes.add(node);
        }
    }

    public void markDirty(Collection<SimNode> nodes) {
        if (nodes != null) {
            dirtyNodes.addAll(nodes);
        }
    }

    public void evaluateAll() {
        if (evaluating) return;
        dirtyNodes.clear();
        dirtyNodes.addAll(circuit.getNodes());
        settle();
    }

    public void settle() {
        if(evaluating) return;
        evaluating = true;
        status = SimulationStatus.STABLE;

        try {
            int cycles = 0;

            while(!dirtyNodes.isEmpty()) {
                if(++cycles > MAX_DELTA_CYCLES) {
                    status = SimulationStatus.UNSTABLE;
                    dirtyNodes.clear();
                    break;
                }

                Set<SimNode> currentWave = new LinkedHashSet<>(dirtyNodes);
                dirtyNodes.clear();

                for(SimNode node : currentWave) {
                    node.computeNextState();
                }

                for(SimNode node : currentWave) {
                    for(SimPin output : node.getOutputs()) {
                        if(output.commitState()) {
                            for(SimWire wire : output.getOutgoingWires()) {
                                if(wire.end.setState(output.getState())) {
                                    dirtyNodes.add(wire.end.parent);
                                }
                            }
                        }
                    }
                }
            }
        } finally {
            evaluating = false;
        }
    }
}