package org.example.graph;

import java.util.ArrayList;
import java.util.List;

public class Node implements GraphTraversable<Node, String> {
    private static int idCounter = 0;
    private final int id;
    private final String name;
    private final List<Node> neighbors = new ArrayList<>();

    public Node(String name) {
        this.id = idCounter;
        idCounter++;
        this.name = name;
    }

    public Node(int id, String name) {
        idCounter = Math.max(idCounter, id + 1);
        this.id = id;
        this.name = name;
    }

    /**
     * Add a neighbor to this node and add this node as a neighbor to the given node as well because the graph is undirected
     * @param neighbor The neighbor to add
     */
    public void addNeighbor(Node neighbor) {
        neighbors.add(neighbor);
        neighbor.getNeighbors().add(this);
    }

    public void addNeighbors(List<Node> neighbors) {
        for (Node neighbor : neighbors) {
            addNeighbor(neighbor);
        }
    }

    public Node removeNeighbor(Node neighbor) {
        neighbors.remove(neighbor);
        neighbor.getNeighbors().remove(this);
        return neighbor;
    }

    @Override
    public String getValue() {
        return name;
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public List<Node> getNeighbors() {
        return neighbors;
    }
}
