package com.github.BrandtNganjo.LogicLab.serialization;

import com.github.BrandtNganjo.LogicLab.logic.*;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.awt.Point;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CircuitSerializer {

    public record LoadedCircuit(Circuit circuit, Map<UUID, Point> positions) {}

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static void save(Circuit circuit, Map<UUID, Point> positions, Path path) throws IOException {
        CircuitData data = new CircuitData();

        for(SimNode node : circuit.getNodes()) {
            NodeData nodeData = new NodeData();
            Point pos = positions.getOrDefault(node.getId(), new Point(0, 0));

            nodeData.id = node.getId();
            nodeData.type = getNodeType(node);
            nodeData.name = node.getName();
            nodeData.x = pos.x;
            nodeData.y = pos.y;
            data.nodes.add(nodeData);
        }

        for(SimWire wire : circuit.getWires()) {
            ConnectionData connection = new ConnectionData();
            connection.fromNode = wire.start.parent.getId();
            connection.fromPin = wire.start.getName();
            connection.toNode = wire.end.parent.getId();
            connection.toPin = wire.end.getName();
            data.connections.add(connection);
        }

        try (Writer writer = Files.newBufferedWriter(path)) {
            GSON.toJson(data, writer);
        }
    }

    public static LoadedCircuit load(Path path) throws IOException {
        CircuitData data;
        try (Reader reader = Files.newBufferedReader(path)) {
            data = GSON.fromJson(reader, CircuitData.class);
        }

        if(data == null) throw new IOException("Circuit file is empty or invalid");
        if(data.version != 1) throw new IOException("Unsupported circuit version: " + data.version);

        Circuit circuit = new Circuit();
        Map<UUID, SimNode> nodesById = new HashMap<>();
        Map<UUID, Point> positions = new HashMap<>();

        for(NodeData nodeData : data.nodes) {
            SimNode node = createNode(nodeData);
            circuit.addNode(node);
            nodesById.put(nodeData.id, node);
            positions.put(nodeData.id, new Point(nodeData.x, nodeData.y));
        }

        for(ConnectionData connection : data.connections) {
            SimNode fromNode = nodesById.get(connection.fromNode);
            SimNode toNode = nodesById.get(connection.toNode);

            if(fromNode == null) throw new IOException("Source node not found: " + connection.fromNode);
            if(toNode == null) throw new IOException("Destination node not found: " + connection.toNode);

            SimPin output = fromNode.getOutput(connection.fromPin);
            SimPin input = toNode.getInput(connection.toPin);

            if(output == null) throw new IOException("Output pin '" + connection.fromPin + "' not found");
            if(input == null) throw new IOException("Input pin '" + connection.toPin + "' not found");

            circuit.connect(output, input);
        }

        return new LoadedCircuit(circuit, positions);
    }

    private static SimNode createNode(NodeData data) {
        return switch (data.type) {
            case "NAND" -> new NANDNode(data.id);
            case "INPUT" -> new InputNode(data.id);
            case "OUTPUT" -> new OutputNode(data.id);
            default -> throw new IllegalArgumentException("Unknown node type: " + data.type);
        };
    }

    private static String getNodeType(SimNode node) {
        if(node instanceof NANDNode) return "NAND";
        if(node instanceof InputNode) return "INPUT";
        if(node instanceof OutputNode) return "OUTPUT";
        throw new IllegalArgumentException("Cannot serialize unknown node type: " + node.getClass().getName());
    }
}