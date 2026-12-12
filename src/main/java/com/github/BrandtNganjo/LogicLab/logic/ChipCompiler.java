package com.github.BrandtNganjo.LogicLab.logic;

import com.github.BrandtNganjo.LogicLab.serialization.*;

import java.io.IOException;
import java.util.*;

public class ChipCompiler {

    private static class UnionFind {
        private final List<Integer> parent = new ArrayList<>();

        int newNet() {
            int id = parent.size();
            parent.add(id);
            return id;
        }

        int find(int x) {
            while (parent.get(x) != x) {
                parent.set(x, parent.get(parent.get(x)));
                x = parent.get(x);
            }
            return x;
        }

        void union(int a, int b) {
            int ra = find(a);
            int rb = find(b);
            if(ra != rb) {
                parent.set(rb, ra);
            }
        }
    }

    private record RawNand(int a, int b, int out) {}

    public static CompiledChipTemplate compile(String chipName, ChipLibrary library) throws IOException {
        ChipDefinition rootDef = library.getDefinition(chipName);
        UnionFind uf = new UnionFind();
        List<RawNand> rawNands = new ArrayList<>();

        int[] rootInRaw = new int[rootDef.inputNames.size()];
        int[] rootOutRaw = new int[rootDef.outputNames.size()];
        for(int i = 0; i < rootInRaw.length; i++) rootInRaw[i] = uf.newNet();
        for(int i = 0; i < rootOutRaw.length; i++) rootOutRaw[i] = uf.newNet();

        expand(rootDef, rootInRaw, rootOutRaw, uf, rawNands, library, new HashSet<>());

        Map<Integer, Integer> compactMap = new HashMap<>();
        int[] nextId = {0};
        java.util.function.IntUnaryOperator remap = raw ->
                compactMap.computeIfAbsent(uf.find(raw), k -> nextId[0]++);

        int[] inputNets = new int[rootInRaw.length];
        for(int i = 0; i < rootInRaw.length; i++) inputNets[i] = remap.applyAsInt(rootInRaw[i]);

        int[] outputNets = new int[rootOutRaw.length];
        for(int i = 0; i < rootOutRaw.length; i++) outputNets[i] = remap.applyAsInt(rootOutRaw[i]);

        int[] nandA = new int[rawNands.size()];
        int[] nandB = new int[rawNands.size()];
        int[] nandOut = new int[rawNands.size()];
        for(int i = 0; i < rawNands.size(); i++) {
            RawNand g = rawNands.get(i);
            nandA[i] = remap.applyAsInt(g.a);
            nandB[i] = remap.applyAsInt(g.b);
            nandOut[i] = remap.applyAsInt(g.out);
        }

        return new CompiledChipTemplate(
                rootDef.name,
                rootDef.inputNames,
                rootDef.outputNames,
                nextId[0],
                inputNets,
                outputNets,
                nandA,
                nandB,
                nandOut
        );
    }

    private static void expand(
            ChipDefinition def,
            int[] extInputs,
            int[] extOutputs,
            UnionFind uf,
            List<RawNand> rawNands,
            ChipLibrary library,
            Set<String> recursionStack
    ) throws IOException {
        if(!recursionStack.add(def.name)) {
            throw new IllegalStateException("Recursive chip dependency detected: " + def.name);
        }

        Map<String, Integer> pinNets = new HashMap<>();
        int inIdx = 0;
        int outIdx = 0;

        for(NodeData nd : def.circuit.nodes) {
            switch (nd.type) {
                case "INPUT" -> pinNets.put(nd.id + ":OUT", extInputs[inIdx++]);
                case "OUTPUT" -> pinNets.put(nd.id + ":IN", extOutputs[outIdx++]);
                case "NAND" -> {
                    int a = uf.newNet();
                    int b = uf.newNet();
                    int out = uf.newNet();
                    pinNets.put(nd.id + ":A", a);
                    pinNets.put(nd.id + ":B", b);
                    pinNets.put(nd.id + ":OUT", out);
                    rawNands.add(new RawNand(a, b, out));
                }
                case "CHIP" -> {
                    ChipDefinition subDef = library.getDefinition(nd.chipName);
                    int[] subIn = new int[subDef.inputNames.size()];
                    int[] subOut = new int[subDef.outputNames.size()];
                    for(int i = 0; i < subIn.length; i++) {
                        subIn[i] = uf.newNet();
                        pinNets.put(nd.id + ":" + subDef.inputNames.get(i), subIn[i]);
                    }
                    for(int i = 0; i < subOut.length; i++) {
                        subOut[i] = uf.newNet();
                        pinNets.put(nd.id + ":" + subDef.outputNames.get(i), subOut[i]);
                    }
                    expand(subDef, subIn, subOut, uf, rawNands, library, recursionStack);
                }
                default -> throw new IllegalArgumentException("Unknown node type: " + nd.type);
            }
        }

        for(ConnectionData cd : def.circuit.connections) {
            Integer fromNet = pinNets.get(cd.fromNode + ":" + cd.fromPin);
            Integer toNet = pinNets.get(cd.toNode + ":" + cd.toPin);
            if(fromNet != null && toNet != null) {
                uf.union(fromNet, toNet);
            }
        }

        recursionStack.remove(def.name);
    }
}