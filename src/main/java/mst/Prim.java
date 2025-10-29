package mst;

import java.util.*;

public class Prim {
    public static Map<String, Object> findMST(List<String> nodes, List<Map<String, Object>> edges) {
        long start = System.nanoTime();

        Map<String, List<Map<String, Object>>> graph = new HashMap<>();
        for (String node : nodes) graph.put(node, new ArrayList<>());
        for (Map<String, Object> edge : edges) {
            graph.get(edge.get("from")).add(edge);
            Map<String, Object> reverse = new HashMap<>(edge);
            reverse.put("from", edge.get("to"));
            reverse.put("to", edge.get("from"));
            graph.get(edge.get("to")).add(reverse);
        }

        Set<String> visited = new HashSet<>();
        List<Map<String, Object>> mstEdges = new ArrayList<>();
        PriorityQueue<Map<String, Object>> pq = new PriorityQueue<>(Comparator.comparingInt(e -> (int)e.get("weight")));
        visited.add(nodes.get(0));
        pq.addAll(graph.get(nodes.get(0)));

        int totalCost = 0, ops = 0;
        while (!pq.isEmpty() && visited.size() < nodes.size()) {
            Map<String, Object> edge = pq.poll();
            ops++;
            String to = (String) edge.get("to");
            if (!visited.contains(to)) {
                visited.add(to);
                mstEdges.add(edge);
                totalCost += (int) edge.get("weight");
                pq.addAll(graph.get(to));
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
