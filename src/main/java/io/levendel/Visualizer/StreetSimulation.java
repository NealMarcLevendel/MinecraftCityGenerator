package io.levendel.Visualizer;

import java.util.List;
import java.util.Map;
import java.util.Set;

import io.levendel.Core.Elevation;
import io.levendel.Core.Node;

/**
 * Everything the visualizer needs to draw a street-growing simulation.
 *
 * CityPanel only talks to this interface. Implementations: LatticeSimulation
 * (Core's Lattice built by LatticeProvider) and SampleStreetSimulation.
 */
public interface StreetSimulation {

    /** Advance the simulation by one tick (every agent moves once). */
    void step();

    /** Terrain the streets are grown on. Node coordinates are array-relative (0..width, 0..height). */
    Elevation getElevation();

    /** Every node and the nodes it connects to (undirected). */
    Map<Node, Set<Node>> getConnections();

    /** Current head (position) of each agent, in agent order. */
    List<Node> getAgentHeads();

    /** Edges added during the most recent step, highlighted by the panel. */
    List<Node[]> getLastStepEdges();

    int getStepCount();

    /** Last error thrown by the underlying code, or null. Shown in the status bar. */
    default Throwable getLastError() {
        return null;
    }
}
