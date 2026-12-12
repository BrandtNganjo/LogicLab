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
import java.util.Map;
import java.util.HashMap;
import java.util.UUID;

public class ChipLibrary {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final Path directory;
    private final Map<String, ChipDefinition> definitions = new HashMap<>();
    private final Map<String, CompiledChipTemplate> compiledCache = new HashMap<>();

    public ChipLibrary(Path directory) throws  IOException {
        this.directory = directory;
        Files.createDirectories(directory);
    }

    public void saveChip(String chipName, Circuit circuit, Map<UUID, Point> positions) throws IOException {
        ChipDefinition def = new ChipDefinition();
        def.name = chipName;

        for(SimNode node : circuit.getNodes()) {
            NodeData nd = new NodeData();
            Point pos = positions.getOrDefault(node.getId(), new Point(0, 0));
            nd.id = node.getId();
            nd.name = node.getName();
            nd.x = pos.x;
            nd.y = pos.y;

            if(node instanceof NANDNode) {
                nd.type = "NAND";
            } else if (node instanceof InputNode) {
                nd.type = "INPUT";
                def.inputNames.add(node.getName());
            } else if (node instanceof OutputNode) {
                nd.type = "OUTPUT";
                def.outputNames.add(node.getName());
            } else if (node instanceof CustomChipNode custom) {
                nd.type = "CHIP";
                nd.chipName = custom.getChipName();
            } else {
                throw new IllegalArgumentException("Unknown node type: " + node.getClass().getName());
            }

            def.circuit.nodes.add(nd);
        }

        for(SimWire wire : circuit.getWires()) {
            ConnectionData cd = new ConnectionData();
            cd.fromNode = wire.start.parent.getId();
            cd.fromPin = wire.start.getName();
            cd.toNode = wire.end.parent.getId();
            cd.toPin = wire.end.getName();
            def.circuit.connections.add(cd);
        }

        Path file = directory.resolve(chipName + ".json");
        try(Writer writer = Files.newBufferedWriter(file)) {
            GSON.toJson(def, writer);
        }

        definitions.put(chipName, def);
        compiledCache.remove(chipName);
    }

    public ChipDefinition getDefinition(String chipName) throws IOException {
        if(definitions.containsKey(chipName)) {
            return definitions.get(chipName);
        }

        Path file = directory.resolve(chipName + ".json");
        if(!Files.exists(file)) {
            throw  new IOException("Chip not found: " + chipName);
        }

        try(Reader reader = Files.newBufferedReader(file)) {
            ChipDefinition def = GSON.fromJson(reader, ChipDefinition.class);
            definitions.put(chipName, def);
            return def;
        }
    }

    public CompiledChipTemplate getCompiled(String chipName) throws IOException {
        if(compiledCache.containsKey(chipName)) {
            return  compiledCache.get(chipName);
        }
        CompiledChipTemplate template = ChipCompiler.compile(chipName, this);
        compiledCache.put(chipName, template);
        return template;
    }

    public CustomChipNode instantiate(String chipName) throws IOException {
        return new CustomChipNode(getCompiled(chipName));
    }

    public java.util.List<String> listChips() throws IOException {
        if(!Files.exists(directory)) return java.util.List.of();
        try(var stream = Files.list(directory)) {
            return stream
                    .filter(p -> p.toString().endsWith(".json"))
                    .map(p -> p.getFileName().toString().replace(".json", ""))
                    .sorted()
                    .toList();
        }
    }
}
