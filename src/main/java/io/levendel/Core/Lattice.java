package io.levendel.Core;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class Lattice {
    Map<Node, Set<Node>> nodes = new HashMap<>();

    public Lattice() {
    }

    public Set<Node> getConnections(Node node) {
        return nodes.computeIfAbsent(node, k -> new HashSet<>());
    }

    public void setConnection(Node node1, Node node2) {
        if (node1.equals(node2))
            return;

        getConnections(node1).add(node2);
        getConnections(node2).add(node1);
    }

    public Set<Node> getNodes() {
        return nodes.keySet();
    }
}
