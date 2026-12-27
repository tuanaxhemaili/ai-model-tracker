package tracker.app;

import tracker.io.CsvModelLoader;
import tracker.io.DataGenerator;
import tracker.model.AIModel;
import tracker.model.ModelFactory;
import tracker.service.ModelRegistry;
import tracker.service.RankingService;

import java.io.IOException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Main = the console MENU of the AI Model Experiment Tracker.
 * It reads what the user types and gives the work to the registry and the ranking service.
 * (MENU-DRIVEN INTERFACE, INPUT VALIDATION and ERROR HANDLING live here.)
 */
public final class Main {

    private static final ModelRegistry registry = new ModelRegistry();
    private static final Scanner scanner = new Scanner(System.in);

    private Main() {
    }

    public static void main(String[] args) {
        boolean running = true;
        try {
            while (running) {
                showMenu();
                int choice = readInt("Choose an option: ");
                switch (choice) {
                    case 1: addModel(); break;
                    case 2: findModel(); break;
                    case 3: listAlphabetically(); break;
                    case 4: rangeSearch(); break;
                    case 5: topK(); break;
                    case 6: rankAll(); break;
                    case 7: deleteModel(); break;
                    case 8: loadCsv(); break;
                    case 9: generateModels(); break;
                    case 10: showStatistics(); break;
                    case 0:
                        running = false;
                        System.out.println("Goodbye!");
                        break;
                    default:
                        System.out.println("Invalid option. Choose a number from 0 to 10.");
                }
            }
        } catch (NoSuchElementException endOfInput) {
            System.out.println("\nInput ended. Goodbye!");   // for example Ctrl+D
        } finally {
            scanner.close();
        }
    }

    private static void showMenu() {
        System.out.println();
        System.out.println("=== AI Model Experiment Tracker ===");
        System.out.println("Models stored: " + registry.size());
        System.out.println(" 1. Add a model");
        System.out.println(" 2. Find a model by name            (hash table)");
        System.out.println(" 3. List models alphabetically      (red-black tree)");
        System.out.println(" 4. Models in a name range          (red-black tree)");
        System.out.println(" 5. Top-k best models               (own heap vs sorting)");
        System.out.println(" 6. Rank ALL models by score        (merge sort)");
        System.out.println(" 7. Delete a model");
        System.out.println(" 8. Load models from a CSV file");
        System.out.println(" 9. Generate sample models");
        System.out.println("10. Statistics");
        System.out.println(" 0. Exit");
    }

    // ----- input helpers (INPUT VALIDATION) -----

    private static String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            throw new NoSuchElementException("Input stream has ended.");
        }
        return scanner.nextLine();
    }

    // Asks again until the user types a whole number
    private static int readInt(String prompt) {
        while (true) {
            String input = readLine(prompt).strip();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    // Asks again until the user types some text
    private static String readText(String prompt) {
        while (true) {
            String input = readLine(prompt).strip();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("Please type at least one character.");
        }
    }

    // ----- menu actions -----

    // 1: creates a model of the chosen type and stores it
    private static void addModel() {
        System.out.println("Type: 1 = classification, 2 = regression");
        int type = readInt("Model type: ");
        if (type != 1 && type != 2) {
            System.out.println("Invalid type. Nothing added.");
            return;
        }
        String name = readText("Model name (unique): ");
        String dataset = readText("Dataset name: ");
        int size = readInt("Dataset size (samples): ");
        int epochs = readInt("Epochs: ");
        try {
            AIModel model = ModelFactory.create(type == 1 ? "classification" : "regression",
                    name, dataset, size, epochs);
            registry.add(model);   // refuses duplicate names
            System.out.println("Added: " + model);
        } catch (IllegalArgumentException e) {
            System.out.println("Not added: " + e.getMessage());
        }
    }

    // 2: lookup by name in the HASH TABLE
    private static void findModel() {
        String name = readText("Model name to find: ");
        AIModel model = registry.find(name);
        System.out.println(model == null ? "No model named '" + name + "'." : model.toString());
    }

    // 3: alphabetical list from the RED-BLACK TREE
    private static void listAlphabetically() {
        if (registry.isEmpty()) {
            System.out.println("No models stored. Add or load some first.");
            return;
        }
        print(registry.inNameOrder(), 50);
        System.out.println("First name: " + registry.firstName() + " | last name: " + registry.lastName());
    }

    // 4: RANGE SEARCH in the red-black tree
    private static void rangeSearch() {
        String lo = readText("From name (for example Lasso): ");
        String hi = readText("To name   (for example SVM): ");
        List<AIModel> found = registry.inNameRange(lo, hi);
        if (found.isEmpty()) {
            System.out.println("No models between '" + lo + "' and '" + hi + "'.");
            return;
        }
        print(found, 50);
    }

    // 5: top-k with BOTH approaches, so the user sees the same result and the timings
    private static void topK() {
        if (registry.isEmpty()) {
            System.out.println("No models stored. Add or load some first.");
            return;
        }
        int k = readInt("How many top models (k)? ");
        if (k <= 0) {
            System.out.println("k must be at least 1.");
            return;
        }
        AIModel[] all = registry.toArray();
        // WARM-UP: run both once without timing, because the first run of Java code is
        // slower (class loading, JIT compilation). Then the timings below are fair.
        RankingService.topKByHeap(all, k);
        RankingService.topKBySorting(all, k);
        long t1 = System.nanoTime();
        AIModel[] byHeap = RankingService.topKByHeap(all, k);
        long heapNs = System.nanoTime() - t1;
        long t2 = System.nanoTime();
        AIModel[] bySort = RankingService.topKBySorting(all, k);
        long sortNs = System.nanoTime() - t2;
        System.out.println("Top " + byHeap.length + " models (own heap):");
        for (int i = 0; i < byHeap.length; i++) {
            System.out.println((i + 1) + ". " + byHeap[i]);
        }
        boolean same = java.util.Arrays.equals(byHeap, bySort);
        System.out.printf("Own heap: %.3f ms | Merge sort: %.3f ms | same result: %s%n",
                heapNs / 1e6, sortNs / 1e6, same ? "yes" : "NO");
    }

    // 6: full ranking with algs4 Merge sort (best first)
    private static void rankAll() {
        if (registry.isEmpty()) {
            System.out.println("No models stored. Add or load some first.");
            return;
        }
        AIModel[] ranking = RankingService.topKBySorting(registry.toArray(), registry.size());
        System.out.println("Ranking by score (best first):");
        for (int i = 0; i < Math.min(ranking.length, 50); i++) {
            System.out.println((i + 1) + ". " + ranking[i]);
        }
        if (ranking.length > 50) {
            System.out.println("... " + (ranking.length - 50) + " more not shown.");
        }
    }

    // 7: removes a model from both symbol tables
    private static void deleteModel() {
        String name = readText("Model name to delete: ");
        System.out.println(registry.remove(name) ? "Deleted '" + name + "'." : "No model named '" + name + "'.");
    }

    // 8: loads a CSV file; bad lines are reported, not fatal
    private static void loadCsv() {
        String path = readText("CSV file path (for example data/models_1000.csv): ");
        try {
            CsvModelLoader.Report report = CsvModelLoader.load(path, registry);
            System.out.println("Loaded " + report.getLoaded() + " models.");
            int shown = Math.min(5, report.getProblems().size());
            for (int i = 0; i < shown; i++) {
                System.out.println("  skipped " + report.getProblems().get(i));
            }
            if (report.getProblems().size() > shown) {
                System.out.println("  ... " + (report.getProblems().size() - shown) + " more skipped lines.");
            }
        } catch (IOException e) {
            System.out.println("Cannot read file: " + e.getMessage());
        }
    }

    // 9: creates n random models (names Prefix_000001 ...)
    private static void generateModels() {
        int n = readInt("How many models to generate? ");
        if (n <= 0 || n > 200_000) {
            System.out.println("Choose a number from 1 to 200000.");
            return;
        }
        int added = 0;
        for (AIModel model : DataGenerator.generate(n, 42)) {
            try {
                registry.add(model);
                added++;
            } catch (IllegalArgumentException e) {
                // a model with this name already exists: skip it
            }
        }
        System.out.println("Added " + added + " new models (" + (n - added) + " names already existed).");
    }

    // 10: simple statistics
    private static void showStatistics() {
        if (registry.isEmpty()) {
            System.out.println("No models stored. Add or load some first.");
            return;
        }
        AIModel[] all = registry.toArray();
        double sum = 0;
        int classification = 0;
        for (AIModel m : all) {
            sum += m.getScore();
            if (m.getTypeName().equals("classification")) {
                classification++;
            }
        }
        AIModel best = RankingService.topKByHeap(all, 1)[0];
        System.out.printf("Models: %d (classification %d, regression %d)%n",
                all.length, classification, all.length - classification);
        System.out.printf("Average score: %.2f%n", sum / all.length);
        System.out.println("Best model: " + best);
    }

    // prints at most 'limit' models
    private static void print(List<AIModel> models, int limit) {
        for (int i = 0; i < Math.min(limit, models.size()); i++) {
            System.out.println(models.get(i));
        }
        if (models.size() > limit) {
            System.out.println("... " + (models.size() - limit) + " more not shown.");
        }
    }
}
