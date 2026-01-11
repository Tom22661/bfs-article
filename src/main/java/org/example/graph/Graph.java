package org.example.graph;

import java.util.ArrayList;
import java.util.List;

public class Graph<E extends GraphTraversable<E, V>, V> {
    private final List<E> nodes = new ArrayList<>();

    public Graph() {
    }

    public Graph(List<E> nodes) {
        this.nodes.addAll(nodes);
    }

    public void addNode(E node) {
        nodes.add(node);
    }

    public E getRootNode() {
        return nodes.getFirst();
    }

    public E getNode(int id) {
        for (var node : nodes) {
            if (node.getId() == id) {
                return node;
            }
        }
        return null;
    }

    public List<E> getNodes() {
        return nodes;
    }

    public int size() {
        return nodes.size();
    }
}
