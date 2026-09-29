package com.github.BrandtNganjo.LogicLab.logic;

import java.util.Queue;
import java.util.HashSet;
import java.util.ArrayDeque;
import java.util.Set;

import com.github.BrandtNganjo.LogicLab.UI.Node;
import com.github.BrandtNganjo.LogicLab.UI.Wire;

public class LogicSim {

    public enum SimulationStatus{
        STABLE,
        UNSTABLE
    }

    private static final int MAX_PROCESSED_NODES = 1000;

    private final Queue<Node> updateQueue = new ArrayDeque<>();
    private final Set<Node> queuedNodes = new HashSet<>();
    private final Circuit circuit;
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

    public boolean isEvaluating() {
        return evaluating;
    }

    public boolean isStable() {
        return status == SimulationStatus.STABLE;
    }

    public boolean isUnstable() {
        return status == SimulationStatus.UNSTABLE;
    }

    public void queueNode(Node node) {
        if(node == null) return;
        if(queuedNodes.add(node)) {
            updateQueue.add(node);
        }
    }

    public void evaluateAll() {
        if (evaluating) return;

        updateQueue.clear();
        queuedNodes.clear();

        for(Node node : circuit.getNodes()) {
            queueNode(node);
        }

        processQueue();
    }

    public void processQueue() {
        if (evaluating) return;

        evaluating = true;
        status = SimulationStatus.STABLE;

        try {
            int processedNodes = 0;

            while(!updateQueue.isEmpty()) {
               if(processedNodes++ >= MAX_PROCESSED_NODES) {
                   status = SimulationStatus.UNSTABLE;
                   updateQueue.clear();
                   queuedNodes.clear();
                   break;
               }

               Node node = updateQueue.poll();
               queuedNodes.remove(node);

               node.evaluate();

               for(Wire wire : circuit.getWires()) {
                   if(wire.start.parent == node) {
                       wire.push();
                   }
                }
            }
        } finally {
            evaluating = false;
        }
    }
}