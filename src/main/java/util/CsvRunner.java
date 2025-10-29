package util;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public class CsvRunner {

    private final List<String[]> rows = new ArrayList<>();
    private final Path outputPath;

    public CsvRunner(String filePath) {
        this.outputPath = Path.of(filePath);
        rows.add(new String[]{
                "id", "algorithm name", "vertices", "total cost", "execution time (ms)", "operation count"
        });
    }

    public void addRow(int graphId, String algorithm, int vertices,
                       Object totalCost, Object execTime, Object operations) {
        rows.add(new String[]{
                String.valueOf(graphId),
                algorithm,
                String.valueOf(vertices),
                String.valueOf(totalCost),
                String.valueOf(execTime),
                String.valueOf(operations)
        });
    }

    public void writeToFile() throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(outputPath)) {
            for (String[] row : rows) {
                writer.write(String.join(",", row));
                writer.newLine();
            }
        }
        System.out.println("CSV written to: " + outputPath);
    }
}