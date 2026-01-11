package org.example.graph;

import java.util.List;

public interface GraphTraversable<E, V> {
    int getId();
    V getValue();
    List<E> getNeighbors();

}
