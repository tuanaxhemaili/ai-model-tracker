package tracker.model;

/**
 * RegressionModel = a SUBCLASS of AIModel (a model that predicts a number).
 * Its simulated score is an R-squared value in percent (how well it fits).
 * INHERITANCE: "extends AIModel". OVERRIDING + POLYMORPHISM: own evaluate().
 */
public final class RegressionModel extends AIModel {

    public RegressionModel(String name, String datasetName, int datasetSize, int epochs) {
        super(name, datasetName, datasetSize, epochs);   // calls the SUPERCLASS constructor
    }

    // OVERRIDING: starts at 40% and grows towards 99% with more training (x = epochs * samples / 1,000,000)
    @Override
    protected double evaluate(int datasetSize, int epochs) {
        double x = (double) epochs * datasetSize / 1_000_000;   // amount of training
        return 40 + 59 * x / (1 + x);
    }

    @Override
    public String getTypeName() {
        return "regression";
    }
}
