package tracker.io;

import tracker.model.AIModel;
import tracker.model.ModelFactory;
import tracker.service.ModelRegistry;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * CsvModelLoader = reads models from a CSV file into a ModelRegistry.
 * Format of each line: name,type,datasetName,datasetSize,epochs (first line = header).
 * ERROR HANDLING: a bad line (wrong column count, text instead of a number, unknown
 * type, duplicate name) is SKIPPED and reported; it never crashes the program.
 */
public final class CsvModelLoader {

    // The result of a load: how many lines were loaded and which were skipped (and why)
    public static final class Report {
        private int loaded;
        private final List<String> problems = new ArrayList<>();

        public int getLoaded() {
            return loaded;
        }

        public List<String> getProblems() {
            return problems;
        }
    }

    private CsvModelLoader() {
    }

    // Throws IOException if the file cannot be opened (the menu shows a message)
    public static Report load(String path, ModelRegistry registry) throws IOException {
        Report report = new Report();
        try (BufferedReader in = new BufferedReader(new FileReader(path))) {
            String line = in.readLine();          // skip the header line
            int lineNumber = 1;
            while ((line = in.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;                      // ignore empty lines
                }
                try {
                    String[] parts = line.split(",");
                    if (parts.length != 5) {
                        throw new IllegalArgumentException("expected 5 columns, found " + parts.length);
                    }
                    AIModel model = ModelFactory.create(parts[1], parts[0], parts[2],
                            Integer.parseInt(parts[3].strip()), Integer.parseInt(parts[4].strip()));
                    registry.add(model);
                    report.loaded++;
                } catch (IllegalArgumentException e) {   // also catches NumberFormatException
                    report.problems.add("line " + lineNumber + ": " + e.getMessage());
                }
            }
        }
        return report;
    }
}
