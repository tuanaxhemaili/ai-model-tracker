package tracker.service;

import edu.princeton.cs.algs4.LinearProbingHashST;
import edu.princeton.cs.algs4.RedBlackBST;
import tracker.model.AIModel;

import java.util.ArrayList;
import java.util.List;

/**
 * ModelRegistry = the storage of all models. It keeps the SAME models in TWO
 * algs4 symbol tables, because each one is best at a different job:
 *
 *   LinearProbingHashST (LIBRARY, a hash table): find a model by name in O(1) on average.
 *   RedBlackBST (LIBRARY, a balanced search tree): keeps names SORTED, so we can list
 *   them alphabetically, ask for a name RANGE, min and max in O(log N).
 *
 * The registry makes sure both tables always contain exactly the same models.
 * OOP: ENCAPSULATION (the tables are private) and one clear responsibility.
 */
public class ModelRegistry {

    // LIBRARY (algs4) data structures: key = model name, value = the model
    private final LinearProbingHashST<String, AIModel> byName = new LinearProbingHashST<>();
    private final RedBlackBST<String, AIModel> sortedByName = new RedBlackBST<>();

    // Adds a model. Duplicate names are refused (the name is the KEY).
    public void add(AIModel model) {
        if (model == null) {
            throw new IllegalArgumentException("Model must not be null.");
        }
        if (byName.contains(model.getName())) {
            throw new IllegalArgumentException("A model named '" + model.getName() + "' already exists.");
        }
        byName.put(model.getName(), model);          // hash table: O(1) average
        sortedByName.put(model.getName(), model);    // red-black tree: O(log N)
    }

    // Finds a model by exact name using the HASH TABLE. Returns null if unknown.
    public AIModel find(String name) {
        if (name == null) {
            return null;
        }
        return byName.get(name.strip());
    }

    // Removes a model from BOTH tables. Returns false if the name is unknown.
    public boolean remove(String name) {
        if (name == null || !byName.contains(name.strip())) {
            return false;
        }
        byName.delete(name.strip());
        sortedByName.delete(name.strip());
        return true;
    }

    public int size() {
        return byName.size();
    }

    public boolean isEmpty() {
        return size() == 0;
    }

    // All models in ALPHABETICAL order (in-order walk of the red-black tree)
    public List<AIModel> inNameOrder() {
        List<AIModel> list = new ArrayList<>();
        for (String key : sortedByName.keys()) {
            list.add(sortedByName.get(key));
        }
        return list;
    }

    // Models whose names are between lo and hi (inclusive), alphabetical: RANGE SEARCH
    public List<AIModel> inNameRange(String lo, String hi) {
        if (lo == null || hi == null) {
            throw new IllegalArgumentException("Range limits must not be null.");
        }
        List<AIModel> list = new ArrayList<>();
        if (lo.compareTo(hi) > 0) {
            return list;   // empty range
        }
        for (String key : sortedByName.keys(lo, hi)) {
            list.add(sortedByName.get(key));
        }
        return list;
    }

    // First name in alphabetical order, or null when empty
    public String firstName() {
        return isEmpty() ? null : sortedByName.min();
    }

    // Last name in alphabetical order, or null when empty
    public String lastName() {
        return isEmpty() ? null : sortedByName.max();
    }

    // All models as an array (the input of the sorting and heap algorithms)
    public AIModel[] toArray() {
        List<AIModel> list = inNameOrder();
        return list.toArray(new AIModel[0]);
    }
}
