package tracker.io;

import tracker.model.AIModel;
import tracker.model.ModelFactory;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Random;

/**
 * DataGenerator = creates test data: N models with unique names and random
 * dataset sizes and epochs. The SEED makes the data repeatable (same seed, same models).
 * It can also write the models to a CSV file (the datasets in the data/ folder).
 */
public final class DataGenerator {

    private static final String[] PREFIXES = {"ResNet", "BERT", "Tree", "SVM", "KNN", "LinReg", "Lasso", "Forest"};
    private static final String[] DATASETS = {"Cats", "Houses", "Reviews", "Sensors", "Faces", "Prices"};

    private DataGenerator() {
    }

    // Creates n models. The type depends on the prefix; names are Prefix_000001 ...
    public static AIModel[] generate(int n, long seed) {
        if (n <= 0) {
            throw new IllegalArgumentException("n must be positive.");
        }
        Random random = new Random(seed);
        AIModel[] models = new AIModel[n];
        for (int i = 0; i < n; i++) {
            int p = random.nextInt(PREFIXES.length);
            String type = p < 4 ? "classification" : "regression";
            String name = String.format("%s_%06d", PREFIXES[p], i + 1);
            String dataset = DATASETS[random.nextInt(DATASETS.length)];
            int size = 100 + random.nextInt(100_000);    // 100 .. 100,099 samples
            int epochs = 1 + random.nextInt(100);        // 1 .. 100 epochs
            models[i] = ModelFactory.create(type, name, dataset, size, epochs);
        }
        return models;
    }

    // Writes n generated models to a CSV file: name,type,datasetName,datasetSize,epochs
    public static void writeCsv(String path, int n, long seed) throws IOException {
        try (PrintWriter out = new PrintWriter(path)) {
            out.println("name,type,datasetName,datasetSize,epochs");
            for (AIModel m : generate(n, seed)) {
                out.println(m.getName() + "," + m.getTypeName() + "," + m.getDatasetName()
                        + "," + m.getDatasetSize() + "," + m.getEpochs());
            }
        }
    }

    // Run once to create the three data files used in the project and the report
    public static void main(String[] args) throws IOException {
        writeCsv("data/models_100.csv", 100, 42);
        writeCsv("data/models_1000.csv", 1000, 42);
        writeCsv("data/models_10000.csv", 10000, 42);
        System.out.println("Created data/models_100.csv, models_1000.csv and models_10000.csv");
    }
}
