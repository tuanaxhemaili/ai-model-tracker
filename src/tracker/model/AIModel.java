package tracker.model;

/**
 * AIModel = the SUPERCLASS of ClassificationModel and RegressionModel.
 *
 * OOP: ABSTRACT CLASS (cannot be created directly), INHERITANCE (two subclasses),
 * POLYMORPHISM (evaluate() is written differently in each subclass),
 * ENCAPSULATION (private final fields + getters), INTERFACE (Comparable).
 *
 * In the Data Structures project a model is one record that we store, search,
 * sort and rank. Its score is a simulated percentage (0-100); HIGHER IS BETTER.
 */
public abstract class AIModel implements Comparable<AIModel> {

    // ENCAPSULATION: private and final = set once in the constructor, never changed
    private final String name;          // unique key of the model, e.g. "ResNet_000042"
    private final String datasetName;   // name of the dataset it was trained on
    private final int datasetSize;      // number of samples in that dataset
    private final int epochs;           // number of training passes
    private final double score;         // simulated quality in percent, higher is better

    // CONSTRUCTOR: validates the input (INPUT VALIDATION), then computes the score
    @SuppressWarnings("this-escape")
    protected AIModel(String name, String datasetName, int datasetSize, int epochs) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Model name must not be blank.");
        }
        if (datasetName == null || datasetName.isBlank()) {
            throw new IllegalArgumentException("Dataset name must not be blank.");
        }
        if (datasetSize <= 0) {
            throw new IllegalArgumentException("Dataset size must be positive.");
        }
        if (epochs <= 0) {
            throw new IllegalArgumentException("Epochs must be positive.");
        }
        this.name = name.strip();
        this.datasetName = datasetName.strip();
        this.datasetSize = datasetSize;
        this.epochs = epochs;
        // POLYMORPHISM: the SUBCLASS version of evaluate() runs here. This is safe,
        // because evaluate() only uses its two parameters, no subclass fields.
        this.score = evaluate(datasetSize, epochs);
    }

    // ABSTRACT METHOD: every subclass must write its own formula (OVERRIDING)
    protected abstract double evaluate(int datasetSize, int epochs);

    // ABSTRACT METHOD: "classification" or "regression" (used in menus and CSV files)
    public abstract String getTypeName();

    // GETTERS (encapsulation)
    public String getName() {
        return name;
    }

    public String getDatasetName() {
        return datasetName;
    }

    public int getDatasetSize() {
        return datasetSize;
    }

    public int getEpochs() {
        return epochs;
    }

    public double getScore() {
        return score;
    }

    // INTERFACE Comparable: natural order = by score (low to high), ties broken by name.
    // The names are unique, so two different models are never "equal". Sorting and the
    // heap both use this ONE rule, so they always give the same ranking.
    @Override
    public int compareTo(AIModel other) {
        int byScore = Double.compare(score, other.score);
        return byScore != 0 ? byScore : name.compareTo(other.name);
    }

    // OVERRIDING toString() from Object
    @Override
    public String toString() {
        return String.format("%-16s %-14s dataset=%-12s size=%-7d epochs=%-4d score=%.2f",
                name, getTypeName(), datasetName, datasetSize, epochs, score);
    }
}
