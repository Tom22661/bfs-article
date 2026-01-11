package org.example.bfs;

import org.example.graph.GraphTraversable;

import java.util.*;

public class BFS<E extends GraphTraversable<E, V>, V> {
    private List<E> queue;
    private List<E> visited;
    private Map<E, E> parent;

    public BFS() {}

    public void traverse(E startNode) {
        visited = new ArrayList<>();
        queue = new ArrayList<>();
        queue.add(startNode);
        visited.add(startNode);

        while (!queue.isEmpty()) {
            var node = queue.removeFirst();
            visit(node);
        }
    }

    public List<E> findPath(E startNode, E endNode) {
        visited = new ArrayList<>();
        queue = new LinkedList<>();
        parent = new HashMap<>();

        parent.put(startNode, null);
        queue.add(startNode);
        visited.add(startNode);

        while (!queue.isEmpty()) {
            var node = queue.removeFirst();
            if (node.equals(endNode)) {
                return returnPath(endNode);
            }
            visit(node);
        }
        return null;
    }

    public List<E> findPath(E startNode, V endValue) {
        visited = new ArrayList<>();
        queue = new LinkedList<>();
        parent = new HashMap<>();

        parent.put(startNode, null);
        queue.add(startNode);
        visited.add(startNode);

        while (!queue.isEmpty()) {
            var node = queue.removeFirst();
            if (node.getValue().equals(endValue)) {
                return returnPath(node);
            }
            visit(node);
        }
        return null;
    }

    private List<E> returnPath(E endNode) {
        var path = new ArrayList<E>();
        var node = endNode;
        while (node != null) {
            path.add(node);
            node = parent.get(node);
        }
        Collections.reverse(path);
        parent = null;
        return path;
    }

    public void printPath(List<E> path) {
        if (path == null) {
            return;
        }
        path.forEach(node -> System.out.println(node.getValue()));
    }

    private void visit(E node) {
        node.getNeighbors().forEach(neighbor -> {
            if (!visited.contains(neighbor)) {
                if (parent != null) parent.put(neighbor, node);
                queue.add(neighbor);
                visited.add(neighbor);
            }
        });
    }
}
