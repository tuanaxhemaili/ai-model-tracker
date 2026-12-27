package tracker.model;

/**
 * ModelFactory = one place that creates the right subclass from a type word.
 * Used by the menu, the CSV loader and the data generator, so the "if type is ..."
 * logic is written only once.
 */
public final class ModelFactory {

    private ModelFactory() {
    }

    // Returns an AIModel reference that points to a SUBCLASS object (POLYMORPHISM)
    public static AIModel create(String type, String name, String datasetName,
                                 int datasetSize, int epochs) {
        if (type == null) {
            throw new IllegalArgumentException("Model type must not be null.");
        }
        String t = type.strip().toLowerCase();
        if (t.equals("classification")) {
            return new ClassificationModel(name, datasetName, datasetSize, epochs);
        }
        if (t.equals("regression")) {
            return new RegressionModel(name, datasetName, datasetSize, epochs);
        }
        throw new IllegalArgumentException(
                "Unknown model type '" + type + "' (use classification or regression).");
    }
}
