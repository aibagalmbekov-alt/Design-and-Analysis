package org.example;

import com.google.gson.*;
import mst.*;
import model.*;
import util.CsvRunner;
import java.io.*;
import java.nio.file.*;
import java.util.*;

public class Main {
    public static void main(String[] args) {
        try {
            // 1. Читаем входной JSON
            String content = Files.readString(Path.of("src/main/resources/input_example.json"));
            JsonObject data = JsonParser.parseString(content).getAsJsonObject();
            JsonArray graphs = data.getAsJsonArray("graphs");

            JsonObject finalOutput = new JsonObject();
            JsonArray results = new JsonArray();

            CsvRunner csv = new CsvRunner("src/main/resources/results.csv");

            // 2. Обрабатываем каждый граф
            for (JsonElement element : graphs) {
                JsonObject g = element.getAsJsonObject();
                int graphId = g.get("id").getAsInt();

                // Узлы
                List<String> nodes = new ArrayList<>();
                for (JsonElement node : g.getAsJsonArray("nodes"))
                    nodes.add(node.getAsString());

                // Рёбра
                List<Map<String, Object>> edges = new ArrayList<>();
                for (JsonElement e : g.getAsJsonArray("edges")) {
                    JsonObject edge = e.getAsJsonObject();
                    Map<String, Object> edgeMap = new HashMap<>();
                    edgeMap.put("from", edge.get("from").getAsString());
                    edgeMap.put("to", edge.get("to").getAsString());
                    edgeMap.put("weight", edge.get("weight").getAsInt());
                    edges.add(edgeMap);
                }

                // 3. Вычисляем MST
                Map<String, Object> primRes = Prim.findMST(nodes, edges);
                Map<String, Object> kruskalRes = Kruskal.findMST(nodes, edges);

                // 4. Формируем JSON для вывода
                JsonObject result = new JsonObject();
                result.addProperty("graph_id", graphId);

                JsonObject inputStats = new JsonObject();
                inputStats.addProperty("vertices", nodes.size());
                inputStats.addProperty("edges", edges.size());
                result.add("input_stats", inputStats);

                result.add("prim", new Gson().toJsonTree(primRes));
                result.add("kruskal", new Gson().toJsonTree(kruskalRes));

                results.add(result);

                // 5. Добавляем строку в CSV
                csv.addRow(graphId, "Prim", nodes.size(),
                        primRes.get("total_cost"),
                        primRes.get("execution_time_ms"),
                        primRes.get("operations_count"));

                csv.addRow(graphId, "Kruskal", nodes.size(),
                        kruskalRes.get("total_cost"),
                        kruskalRes.get("execution_time_ms"),
                        kruskalRes.get("operations_count"));
            }

            // 6. Сохраняем результат
            finalOutput.add("results", results);
            FileWriter writer = new FileWriter("src/main/resources/output.json");
            new GsonBuilder().setPrettyPrinting().create().toJson(finalOutput, writer);
            writer.close();

            csv.writeToFile();

            System.out.println("✅ Results saved to src/main/resources/output.json and results.csv");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
