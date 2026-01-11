package org.example.bfs;

import org.example.graph.Graph;
import org.example.graph.GraphTraversable;

import java.util.*;

public class VisitedOptimizedBFS<E extends GraphTraversable<E, V>, V> {
    private Queue<E> queue;
    private final boolean[] visited;
    private Map<E, E> parent;

    public VisitedOptimizedBFS(Graph<E, V> graph) {
        visited = new boolean[graph.size()];
    }

    public void traverse(E startNode) {
        queue = new LinkedList<>();
        queue.add(startNode);
        visited[startNode.getId()] = true;

        while (!queue.isEmpty()) {
            var node = queue.poll();
            visit(node);
        }
    }

    public List<E> findPath(E startNode, E endNode) {
        queue = new LinkedList<>();
        parent = new HashMap<>();

        parent.put(startNode, null);
        queue.add(startNode);
        visited[startNode.getId()] = true;

        while (!queue.isEmpty()) {
            var node = queue.poll();
            if (node.equals(endNode)) {
                return returnPath(endNode);
            }
            visit(node);
        }
        return null;
    }

    public List<E> findPath(E startNode, V endValue) {
        queue = new LinkedList<>();
        parent = new HashMap<>();

        parent.put(startNode, null);
        queue.add(startNode);
        visited[startNode.getId()] = true;

        while (!queue.isEmpty()) {
            var node = queue.poll();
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
            if (!visited[neighbor.getId()]) {
                if (parent != null) parent.put(neighbor, node);
                queue.add(neighbor);
                visited[neighbor.getId()] = true;
            }
        });
    }

    public void reset() {
        Arrays.fill(visited, false);
        queue = null;
        parent = null;
    }
}
