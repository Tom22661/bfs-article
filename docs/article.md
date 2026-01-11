# BFS

## What improvements to the Breadth First Search (BFS) algorithm can be made to improve its performance on searching a graph of Dutch municipalities?

### Introduction

There are many algorithms that can be used to find the shortest distance between two things.  
Algorithms like Dijkstra, A*, Depth First Search (DFS), and Breadth First Search (BFS) for example [1].  
This article will focus on the Breadth First Search algorithm.  
The BFS algorithm is primarily used to find the shortest path between two nodes in an unweighted graph [2], [3].

This article will show the process used by the BFS algorithm and show a simple Java implementation of the algorithm 
that can be used to find the shortest path between two municipalities in the Netherlands. After that, some optimizations 
that can be made to improve the performance of the algorithm are discussed.

### Definitions

#### Graph

A graph is a data structure that comes from mathematical concepts. It consists of a set of nodes (vertices) and a set of 
edges that connect the nodes. If two nodes are adjacent, it means they are connected with an edge. There are many 
different types of graphs, too many to name them all here. Some notable examples are the following:

- Simple graphs
- Directed or undirected graphs
- Weighted graphs
- Cyclic or acyclic graphs
- Finite or infinite graphs

[8], [9]

For the purpose of this article, simple graphs will be used. A simple graph is an undirected graph where there is at 
most one edge between two nodes. The graph in Fig. 1 is an example of a simple graph. This graph type was chosen because 
paths between cities or other locations are often bidirectional. Weighted graphs were avoided for simplicity.

![graph1.png](assets/graph1.png "Figure 1: A simple graph")  
**Figure 1:** A simple graph.  
Source: [8]

#### Node

A node is a single element in a graph, also called a vertex. For this article, the term node will be used.  
A node can have a value and can be connected to other nodes, referred to as `neighbors` in this context.  
A node often has a unique identifier, which can be a number or a string, used to identify it in the graph [10].

### The Breadth First Search Algorithm

The Breadth First Search algorithm is a graph traversal algorithm that starts at a given node and explores all the 
neighbor nodes at the present depth before moving on to the nodes at the next depth level [1], [3], [4].

### A Java Example

Below is a simple Java implementation of the BFS algorithm.  
The implementation uses a `Graph` interface and a `GraphTraversable` interface.

```java
package org.example.bfs;

import org.example.graph.Graph;
import org.example.graph.GraphTraversable;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class BFS<E extends GraphTraversable<E, V>, V> {
    private Queue<E> queue;
    private List<E> visited;

    public BFS() {}

    public void traverse(Graph<E, V> graph, E startNode) {
        visited = new ArrayList<>();
        queue = new LinkedList<>();
        queue.add(startNode);
        visited.add(startNode);

        while (!queue.isEmpty()) {
            var node = queue.poll();
            visit(node);
        }
    }

    private void visit(E node) {
        System.out.println(node.getValue());
        node.getNeighbors().forEach(neighbor -> {
            if (!visited.contains(neighbor)) {
                queue.add(neighbor);
                visited.add(neighbor);
            }
        });
    }
}
```
But this implementation is not complete. The graph gets traversed using the BFS algorithm, but nothing is done with the nodes.
A path is often needed, so with the following modifications, the path is stored and returned when searching for a node.
This implementation will be used as the baseline for the tests [6]:

```java
package org.example.bfs;

import org.example.graph.Graph;
import org.example.graph.GraphTraversable;

import java.util.*;

public class BFS<E extends GraphTraversable<E, V>, V> {
    private Queue<E> queue;
    private List<E> visited;
    private Map<E, E> parent;

    public BFS() {}

    public void traverse(Graph<E, V> graph, E startNode) {
        visited = new ArrayList<>();
        queue = new LinkedList<>();
        queue.add(startNode);
        visited.add(startNode);

        while (!queue.isEmpty()) {
            var node = queue.poll();
            visit(node);
        }
    }

    public List<E> findPath(Graph<E, V> graph, E startNode, E endNode) {
        visited = new ArrayList<>();
        queue = new LinkedList<>();
        parent = new HashMap<>();

        parent.put(startNode, null);
        queue.add(startNode);
        visited.add(startNode);

        while (!queue.isEmpty()) {
            var node = queue.poll();
            if (node.equals(endNode)) {
                return returnPath(endNode);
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
```

### Optimizations

#### Visited Nodes

The first optimization that can be made is to use a static boolean array to keep track of the visited nodes.
This way, the visited list does not have to be checked every time a node is visited.
This will increase the performance of the algorithm because the previously used ArrayList has to be periodically resized 
when it runs out of space. This update creates a new internal array and copies the elements from the old array to the 
new one [12].

```java
public class VisitedOptimizedBFS<E extends GraphTraversable<E, V>, V> {
    private Queue<E> queue;
    private final boolean[] visited;
    private Map<E, E> parent;

    public VisitedOptimizedBFS(Graph<E, V> graph) {
        visited = new boolean[graph.size()];
    }
}
```

#### Bidirectional BFS

Another optimization that can be made is to use a bidirectional BFS algorithm. This builds on the previous improvement 
for even faster results.
This algorithm starts at the start node and the end node at the same time. The algorithm then searches for the shortest 
path between the two nodes. This algorithm is faster than the regular BFS algorithm because it searches from both sides 
at the same time. The algorithm stops when the two searches meet or when one of the queues is empty [11].

```java
public List<E> findPathBidirectional(Graph<E, V> graph, E startNode, E endNode) {
    visited = new boolean[graph.getNodes().size()];
    parent = new HashMap<>();
    Queue<E> startQueue = new LinkedList<>();
    Queue<E> endQueue = new LinkedList<>();
    startQueue.add(startNode);
    endQueue.add(endNode);
    visited[startNode.getId()] = true;
    visited[endNode.getId()] = true;

    while (!startQueue.isEmpty() && !endQueue.isEmpty()) {
        var path = visitBidirectional(graph, startQueue, visited);
        if (path != null) {
            return path;
        }
        path = visitBidirectional(graph, endQueue, visited);
        if (path != null) {
            return path;
        }
    }
    return null;
}
```

### Measurement

To measure the performance of the improved BFS algorithm, a simple test class that creates a graph of the municipalities
in the Netherlands has been created.
The graph is generated using the GenerateGraph class. Then it's traversed using the shown BFS algorithm to find the 
shortest path between two municipalities. The time it takes to find the path is measured using the System.nanoTime()
method.

The performance will be compared to the performance of the original BFS algorithm. The graph for both algorithms is the 
same. To eliminate the influence of external factors as much as possible, the tests are run multiple times, and the 
average time is calculated. They are warmed up by running them a couple of times before the actual tests. In addition, 
Java's garbage collector is sidelined by using the -Xmx 256M and -Xms 256M flags. This way, the garbage collector will 
not run during the tests. The tests are run on a machine with an Intel Core i7-10750H processor and 16GB of RAM.

### Results

The results of the tests are shown below. The tests are run with a graph of around 350 municipalities in the Netherlands.
Two types of tests are run, one with a large diameter and one with a small diameter.

![large-diameter-test.png](assets/large-diameter-test.png)  
**Figure 2.1:** Large Diameter Test.

![small-diameter-test.png](assets/small-diameter-test.png)
**Figure 2.2:** Small Diameter Test.

### Conclusion
The BFS algorithm is a very useful algorithm for finding the shortest path between two nodes. Though it is simple, 
it can be optimized to improve its performance. The optimizations that were made in this article are the use of a static 
boolean array to keep track of the visited nodes and the use of a bidirectional BFS algorithm. The results of the tests 
show that the optimized algorithms are faster than the original. Both the array and bidirectional improvements show a 
significant increase in performance.

### Future Work
The optimizations that were made in this article are just the beginning. There are many more optimizations that can be 
made to the BFS algorithm.

Sources
A. Bhargava, Grokking Algorithms, Second Edition, 2nd ed. Manning Publications, 2024. Available: O’Reilly Media
GeeksforGeeks, “Applications, Advantages and Disadvantages of Breadth First Search (BFS),” GeeksforGeeks, Dec. 20, 2023. Available: GeeksforGeeks
“Breadth First Search: Algorithm & use cases | StudySmarter,” StudySmarter UK. Available: StudySmarter
“Breadth First Search Tutorials & Notes | Algorithms | HackerEarth,” HackerEarth. Available: HackerEarth
S. Beamer, K. Asanović, and D. Patterson, “Direction-Optimizing Breadth-First search,” DOAJ (DOAJ: Directory of Open Access Journals), Jan. 2013.
M. Krimgen and M. Krimgen, “A guide to Java HashMap | Baeldung,” Baeldung, May 11, 2024. Available: Baeldung
M. Kurant, A. Markopoulou, and P. Thiran, “On the bias of BFS (Breadth First Search),” IEEE, Sep. 2010, doi: 10.1109/itc.2010.5608727. Available: CiteSeerX
T. Sheard, “Graphs in Computer Science,” Portland State University. Available: PSU
A. S. Ravikiran, “What is Graph in Data Structure & Types of Graph?,” Simplilearn, Jul. 22, 2024. Available: Simplilearn
P. Hathaway, “Node identifiers: From structured data to linked data,” Sitebulb, Oct. 27, 2020. Available: Sitebulb
S. Mateti, “Analysis of Algorithms Using Bidirectional Breadth-First Search,” in Proceedings of the International Conference on Foundations of Computer Science (FCS), Las Vegas, NV, USA, 2012, pp. 1–6. Available: WorldComp
B. Boothe, “Using real execution timings to enliven a data structures course,” in Proceedings of WORLDCOMP’12, Las Vegas, NV, USA, 2012, pp. 1–7. Available: WorldComp