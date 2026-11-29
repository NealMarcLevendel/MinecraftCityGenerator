package io.levendel.Visualizer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import io.levendel.Core.Elevation;
import io.levendel.Core.Lattice;
import io.levendel.Core.LatticeProvider;
import io.levendel.Core.Node;

/**
 * Adapter that creates a Core Lattice and LatticeProvider over the given
 * terrain, runs LatticeProvider.build() once, and exposes a copy of the
 * resulting nodes and connections to the visualizer.
 *
 * Core's lattice is built in one go, so step() does nothing and there are no
 * agents. Exceptions from build() are kept in getLastError() so the window
 * shows them instead of crashing.
 */
public class LatticeSimulation implements StreetSimulation {

    private final Elevation elevation;
    private final Lattice lattice = new Lattice();
    private final Map<Node, Set<Node>> snapshot = new LinkedHashMap<>();
    private Throwable lastError;

    public LatticeSimulation(Elevation elevation, double minBlockSize) {
        this.elevation = elevation;
        try {
            LatticeProvider provider = new LatticeProvider(lattice, () -> elevation, minBlockSize);
            provider.build();
        } catch (Throwable t) {
            lastError = t;
            t.printStackTrace();
        }
        // Copy out of the lattice: getConnections() creates entries for unknown
        // nodes, and drawing must not touch live state.
        for (Node n : new ArrayList<>(lattice.getNodes())) {
            snapshot.put(n, new LinkedHashSet<>(lattice.getConnections(n)));
        }
    }

    /** The lattice is built once; there is nothing to step. */
    @Override
    public void step() {
    }

    @Override
    public Elevation getElevation() {
        return elevation;
    }

    @Override
    public Map<Node, Set<Node>> getConnections() {
        return Collections.unmodifiableMap(snapshot);
    }

    @Override
    public List<Node> getAgentHeads() {
        return List.of();
    }

    @Override
    public List<Node[]> getLastStepEdges() {
        return List.of();
    }

    @Override
    public int getStepCount() {
        return 0;
    }

    @Override
    public Throwable getLastError() {
        return lastError;
    }
}
