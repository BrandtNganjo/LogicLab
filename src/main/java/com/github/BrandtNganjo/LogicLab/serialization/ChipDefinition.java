package com.github.BrandtNganjo.LogicLab.serialization;

import java.util.List;
import java.util.ArrayList;

public class ChipDefinition {
    public int version = 1;
    public String name;
    public List<String> inputNames = new ArrayList<>();
    public List<String> outputNames = new ArrayList<>();
    public CircuitData circuit = new CircuitData();
}
