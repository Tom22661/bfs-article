package org.example.bfs;

import org.example.graph.Graph;
import org.example.graph.GraphTraversable;

import java.util.*;

public class BiDirectionOptimizedBFS<E extends GraphTraversable<E, V>, V> {
    private Queue<E> queueStart;
    private Queue<E> queueEnd;
    private final boolean[] visitedStart;
    private final boolean[] visitedEnd;
    private Map<E, E> parentStart;
    private Map<E, E> parentEnd;

    public BiDirectionOptimizedBFS(Graph<E, V> graph) {
        visitedStart = new boolean[graph.size()];
        visitedEnd = new boolean[graph.size()];
    }

    public List<E> findPath(E startNode, E endNode) {
        queueStart = new LinkedList<>();
        queueEnd = new LinkedList<>();
        parentStart = new HashMap<>();
        parentEnd = new HashMap<>();

        parentStart.put(startNode, null);
        parentEnd.put(endNode, null);
        queueStart.add(startNode);
        queueEnd.add(endNode);
        visitedStart[startNode.getId()] = true;
        visitedEnd[endNode.getId()] = true;

        // When one of the queues is empty, it means that there is no path between the two nodes
        while (!queueStart.isEmpty() && !queueEnd.isEmpty()) {
            E meetingNode = visit(queueStart, visitedStart, visitedEnd, parentStart, parentEnd);
            if (meetingNode != null) {
                return returnPath(meetingNode);
            }

            meetingNode = visit(queueEnd, visitedEnd, visitedStart, parentEnd, parentStart);
            if (meetingNode != null) {
                return returnPath(meetingNode);
            }
        }
        return null;
    }

    public List<E> findPath(E startNode, V endValue) {
        queueStart = new LinkedList<>();
        queueEnd = new LinkedList<>();
        parentStart = new HashMap<>();
        parentEnd = new HashMap<>();

        parentStart.put(startNode, null);
        queueStart.add(startNode);
        visitedStart[startNode.getId()] = true;

        while (!queueStart.isEmpty() && !queueEnd.isEmpty()) {
            E meetingNode = visit(queueStart, visitedStart, visitedEnd, parentStart, parentEnd, endValue);
            if (meetingNode != null) {
                return returnPath(meetingNode);
            }

            meetingNode = visit(queueEnd, visitedEnd, visitedStart, parentEnd, parentStart, endValue);
            if (meetingNode != null) {
                return returnPath(meetingNode);
            }
        }
        return null;
    }

    private E visit(Queue<E> queue, boolean[] visitedFromThisSide, boolean[] visitedFromOtherSide, Map<E, E> parentFromThisSide, Map<E, E> parentFromOtherSide) {
        if (queue.isEmpty()) {
            return null;
        }

        E node = queue.poll();
        for (E neighbor : node.getNeighbors()) {
            if (!visitedFromThisSide[neighbor.getId()]) {
                parentFromThisSide.put(neighbor, node);
                visitedFromThisSide[neighbor.getId()] = true;
                queue.add(neighbor);

                if (visitedFromOtherSide[neighbor.getId()]) {
                    return neighbor;
                }
            }
        }
        return null;
    }

    private E visit(Queue<E> queue, boolean[] visitedFromThisSide, boolean[] visitedFromOtherSide, Map<E, E> parentFromThisSide, Map<E, E> parentFromOtherSide, V endValue) {
        if (queue.isEmpty()) {
            return null;
        }

        E node = queue.poll();
        for (E neighbor : node.getNeighbors()) {
            if (!visitedFromThisSide[neighbor.getId()]) {
                parentFromThisSide.put(neighbor, node);
                visitedFromThisSide[neighbor.getId()] = true;
                queue.add(neighbor);

                if (visitedFromOtherSide[neighbor.getId()] || neighbor.getValue().equals(endValue)) {
                    return neighbor;
                }
            }
        }
        return null;
    }

    private List<E> returnPath(E meetingNode) {
        List<E> path = new ArrayList<>();
        E node = meetingNode;

        while (node != null) {
            path.add(node);
            node = parentStart.get(node);
        }
        Collections.reverse(path);

        node = parentEnd.get(meetingNode);
        while (node != null) {
            path.add(node);
            node = parentEnd.get(node);
        }

        return path;
    }

    public void reset() {
        Arrays.fill(visitedStart, false);
        Arrays.fill(visitedEnd, false);
        queueStart = null;
        queueEnd = null;
        parentStart = null;
        parentEnd = null;
    }
}