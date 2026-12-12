package com.github.BrandtNganjo.LogicLab.serialization;

import java.util.List;
import java.util.ArrayList;

public class CircuitData {
    public int version = 1;

    public List<NodeData> nodes = new ArrayList<>();
    public List<ConnectionData> connections = new ArrayList<>();
}
