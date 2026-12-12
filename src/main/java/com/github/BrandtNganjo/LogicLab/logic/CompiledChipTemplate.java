package com.github.BrandtNganjo.LogicLab.logic;

import java.util.List;

public class CompiledChipTemplate {
    public final String name;
    public final List<String> inputNames;
    public final List<String> outputNames;

    public final int netCount;
    public final int[] inputNets;
    public final int[] outputNets;

    public final int gateCount;
    public final int[] nandA;
    public final int[] nandB;
    public final int[] nandOut;

    public CompiledChipTemplate(
            String name,
            List<String> inputNames,
            List<String> outputNames,
            int netCount,
            int[] inputNets,
            int[] outputNets,
            int[] nandA,
            int[] nandB,
            int[] nandOut
    ) {
        this.name = name;
        this.inputNames = List.copyOf(inputNames);
        this.outputNames = List.copyOf(outputNames);
        this.netCount = netCount;
        this.inputNets = inputNets;
        this.outputNets = outputNets;
        this.gateCount = nandA.length;
        this.nandA = nandA;
        this.nandB = nandB;
        this.nandOut = nandOut;
    }
}
