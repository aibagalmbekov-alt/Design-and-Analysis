package mst;

import java.util.*;

public class Kruskal {
    static class UnionFind {
        int[] parent;
        UnionFind(int n) {
            parent = new int[n];
            for (int i = 0; i < n; i++) parent[i] = i;
        }
        int find(int x) {
            if (parent[x] != x) parent[x] = find(parent[x]);
            return parent[x];
        }
        boolean union(int a, int b) {
            int rootA = find(a), rootB = find(b);
            if (rootA != rootB) {
                parent[rootB] = rootA;
                return true;
            }
            return false;
        }
    }

    public static Map<String, Object> findMST(List<String> nodes, List<Map<String, Object>> edges) {
        long start = System.nanoTime();
        edges.sort(Comparator.comparingInt(e -> (int)e.get("weight")));

        UnionFind uf = new UnionFind(nodes.size());
        List<Map<String, Object>> mstEdges = new ArrayList<>();
        int totalCost = 0, ops = 0;

        for (Map<String, Object> edge : edges) {
            int i = nodes.indexOf(edge.get("from"));
            int j = nodes.indexOf(edge.get("to"));
            ops++;
            if (uf.union(i, j)) {
                mstEdges.add(edge);
                totalCost += (int) edge.get("weight");
            }
        }

        long end = System.nanoTime();
        double timeMs = (end - start) / 1e6;

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("mst_edges", mstEdges);
        result.put("total_cost", totalCost);
        result.put("operations_count", ops);
        result.put("execution_time_ms", timeMs);
        return result;
    }
}
