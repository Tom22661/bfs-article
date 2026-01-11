package org.example;

import org.example.bfs.BFS;
import org.example.bfs.VisitedOptimizedBFS;
import org.example.graph.GenerateGraph;
import org.example.graph.Graph;
import org.example.graph.Node;

import java.text.DecimalFormat;

public class Main {
    private static final GenerateGraph.Diameter DIAMETER = GenerateGraph.Diameter.LARGE;
    private static final Graph<Node, String> graph = new GenerateGraph(DIAMETER).getGraph();
    private static final DecimalFormat df = new DecimalFormat("###,###,###,##0");
    private static final int RUN_COUNT = 500;

    public static void main(String[] args) {
        // Warmup
        for (int i = 0; i < (double) (RUN_COUNT / 10); i++) {
            traverseBfs();
            traverseVisitedOptimizedBfs();
            traverseBiDirectionOptimizedBfs();
            traverseBiDirectionOptimizedBfs();
        }

        // Run tests
        traverseBfsInit();
        traverseVisitedOptimizedBfsInit();
        traverseBiDirectionOptimizedBfsInit();
    }

    private static void traverseBfsInit() {
        var bfsTimes = new long[RUN_COUNT];
        for (int i = 0; i < RUN_COUNT; i++) {
            bfsTimes[i] = traverseBfs();
        }
        printTimes(bfsTimes, "BFS");
    }

    private static void traverseVisitedOptimizedBfsInit() {
        var bfsTimes = new long[RUN_COUNT];
        for (int i = 0; i < RUN_COUNT; i++) {
            bfsTimes[i] = traverseVisitedOptimizedBfs();
        }
        printTimes(bfsTimes, "Visited Optimized BFS");
    }

    private static void traverseBiDirectionOptimizedBfsInit() {
        var bfsTimes = new long[RUN_COUNT];
        for (int i = 0; i < RUN_COUNT; i++) {
            bfsTimes[i] = traverseBiDirectionOptimizedBfs();
        }
        printTimes(bfsTimes, "Bi-Direction Optimized BFS");
    }

    private static long traverseBfs() {
        long start = System.nanoTime();

        var bfs = new BFS<Node, String>();
        bfs.findPath(graph.getRootNode(), graph.getNodes().get(100));
        bfs.findPath(graph.getRootNode(), "Middelburg");
        bfs.findPath(graph.getRootNode(), "Doesn't exist");

        return System.nanoTime() - start;
    }

    private static long traverseVisitedOptimizedBfs() {
        long start = System.nanoTime();

        var bfs = new VisitedOptimizedBFS<>(graph);
        bfs.findPath(graph.getRootNode(), graph.getNodes().get(100));
        bfs.reset();
        bfs.findPath(graph.getRootNode(), "Middelburg");
        bfs.reset();
        bfs.findPath(graph.getRootNode(), "Doesn't exist");

        return System.nanoTime() - start;
    }

    private static long traverseBiDirectionOptimizedBfs() {
        long start = System.nanoTime();

        var bfs = new org.example.bfs.BiDirectionOptimizedBFS<Node, String>(graph);
        bfs.findPath(graph.getRootNode(), graph.getNodes().get(100));
        bfs.reset();
        bfs.findPath(graph.getRootNode(), "Middelburg");
        bfs.reset();
        bfs.findPath(graph.getRootNode(), "Doesn't exist");



        return System.nanoTime() - start;
    }

    private static long getAverage(long[] times) {
        long sum = 0;
        for (long time : times) {
            sum += time;
        }
        return sum / times.length;
    }

    private static void printTimes(long[] times, String name) {
        System.out.printf("----------------------- %s (%s diameter) --------------------------%n", name, DIAMETER.toString().toLowerCase());
        System.out.printf("%s average time (%s runs): %s ns \n\n", name, times.length, df.format(getAverage(times)));
    }
}