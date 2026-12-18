package org.team11785.starforge.superstructure;

import java.util.Arrays;

/**
 * Breadth-first search from every state, done once: for each pair, the first edge to take and the
 * number of edges on the shortest path. Ties go to the state added first.
 */
final class ShortestPaths {
  static final int UNREACHABLE = -1;
  private static final int NO_EDGES = 0;

  private final int[][] nextHop;
  private final int[][] distance;

  ShortestPaths(Edge[][] edgeBetween) {
    int count = edgeBetween.length;
    nextHop = new int[count][];
    distance = new int[count][];
    for (int source = 0; source < count; source++) {
      nextHop[source] = filled(count);
      distance[source] = filled(count);
      searchFrom(source, edgeBetween);
    }
  }

  int nextHop(int from, int to) {
    return nextHop[from][to];
  }

  int distance(int from, int to) {
    return distance[from][to];
  }

  private void searchFrom(int source, Edge[][] edgeBetween) {
    int[] queue = new int[edgeBetween.length];
    int head = 0;
    int tail = 0;
    queue[tail++] = source;
    distance[source][source] = NO_EDGES;
    nextHop[source][source] = source;
    while (head < tail) {
      int node = queue[head++];
      for (int neighbor = 0; neighbor < edgeBetween.length; neighbor++) {
        if (edgeBetween[node][neighbor] != null && distance[source][neighbor] == UNREACHABLE) {
          distance[source][neighbor] = distance[source][node] + 1;
          nextHop[source][neighbor] = node == source ? neighbor : nextHop[source][node];
          queue[tail++] = neighbor;
        }
      }
    }
  }

  private static int[] filled(int count) {
    int[] values = new int[count];
    Arrays.fill(values, UNREACHABLE);
    return values;
  }
}
