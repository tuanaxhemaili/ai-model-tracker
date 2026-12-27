package tracker.model;

/**
 * ClassificationModel = a SUBCLASS of AIModel (a model that picks a category).
 * Its simulated score is an ACCURACY in percent.
 * INHERITANCE: "extends AIModel". OVERRIDING + POLYMORPHISM: own evaluate().
 */
public final class ClassificationModel extends AIModel {

    public ClassificationModel(String name, String datasetName, int datasetSize, int epochs) {
        super(name, datasetName, datasetSize, epochs);   // calls the SUPERCLASS constructor
    }

    // OVERRIDING: starts at 50% and grows towards 99% with more training (x = epochs * samples / 1,000,000)
    @Override
    protected double evaluate(int datasetSize, int epochs) {
        double x = (double) epochs * datasetSize / 1_000_000;   // amount of training
        return 50 + 49 * x / (1 + x);
    }

    @Override
    public String getTypeName() {
        return "classification";
    }
}
