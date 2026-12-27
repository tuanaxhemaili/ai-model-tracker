package tracker.test;

import tracker.ds.MyMinPQ;
import tracker.io.CsvModelLoader;
import tracker.io.DataGenerator;
import tracker.model.AIModel;
import tracker.model.ClassificationModel;
import tracker.model.ModelFactory;
import tracker.model.RegressionModel;
import tracker.service.ModelRegistry;
import tracker.service.RankingService;

import java.io.File;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Random;

/**
 * TestRunner = our own small test program (no JUnit needed). Each test prints PASS or FAIL.
 * Run it with scripts/test.bat. Output is saved to results/test_output.txt.
 * Covers: normal operations, edge cases, invalid input, duplicates, different sizes.
 */
public final class TestRunner {

    private static int passed = 0;
    private static int failed = 0;

    private interface Test {
        void run() throws Exception;
    }

    private static void test(String name, Test body) {
        try {
            body.run();
            passed++;
            System.out.println("PASS  " + name);
        } catch (Throwable t) {
            failed++;
            System.out.println("FAIL  " + name + "  -> " + t);
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static AIModel model(String name) {
        return new ClassificationModel(name, "Cats", 1000, 10);
    }

    // expects the code to throw an IllegalArgumentException
    private static void expectIllegal(Test body, String message) throws Exception {
        try {
            body.run();
        } catch (IllegalArgumentException expected) {
            return;
        }
        throw new AssertionError(message);
    }

    public static void main(String[] args) throws Exception {
        System.out.println("=== AI Model Experiment Tracker: tests ===");

        test("T01 add and find a model (normal case)", () -> {
            ModelRegistry r = new ModelRegistry();
            r.add(model("Net"));
            check(r.size() == 1, "size should be 1");
            check(r.find("Net") != null && r.find("Net").getName().equals("Net"), "Net not found");
        });

        test("T02 duplicate name is rejected (duplicate key)", () -> {
            ModelRegistry r = new ModelRegistry();
            r.add(model("Net"));
            expectIllegal(() -> r.add(model("Net")), "duplicate was accepted");
            check(r.size() == 1, "size must stay 1");
        });

        test("T03 unknown name returns null, delete of unknown name returns false", () -> {
            ModelRegistry r = new ModelRegistry();
            check(r.find("Ghost") == null, "find should return null");
            check(!r.remove("Ghost"), "remove should return false");
            check(r.find(null) == null, "find(null) should return null");
        });

        test("T04 delete keeps both symbol tables consistent", () -> {
            ModelRegistry r = new ModelRegistry();
            r.add(model("A"));
            r.add(model("B"));
            r.add(model("C"));
            check(r.remove("B"), "remove should succeed");
            check(r.size() == 2, "size should be 2");
            check(r.find("B") == null, "hash table still has B");
            check(r.inNameOrder().size() == 2, "tree still has B");
            check(r.inNameRange("A", "Z").size() == 2, "range still has B");
        });

        test("T05 empty registry: top-k, order, first/last name (empty input)", () -> {
            ModelRegistry r = new ModelRegistry();
            check(RankingService.topKByHeap(r.toArray(), 5).length == 0, "heap on empty");
            check(RankingService.topKBySorting(r.toArray(), 5).length == 0, "sort on empty");
            check(r.inNameOrder().isEmpty(), "order should be empty");
            check(r.firstName() == null && r.lastName() == null, "first/last should be null");
        });

        test("T06 invalid model data is refused (validation)", () -> {
            expectIllegal(() -> new ClassificationModel(" ", "Cats", 10, 1), "blank name accepted");
            expectIllegal(() -> new ClassificationModel("N", "", 10, 1), "blank dataset accepted");
            expectIllegal(() -> new RegressionModel("N", "Cats", 0, 1), "size 0 accepted");
            expectIllegal(() -> new RegressionModel("N", "Cats", -5, 1), "negative size accepted");
            expectIllegal(() -> new RegressionModel("N", "Cats", 10, 0), "epochs 0 accepted");
            expectIllegal(() -> ModelFactory.create("magic", "N", "Cats", 10, 1), "unknown type accepted");
        });

        test("T07 own heap: heap order holds and delMin returns sorted order", () -> {
            MyMinPQ<Integer> pq = new MyMinPQ<>();
            Random random = new Random(1);
            int[] values = new int[500];
            for (int i = 0; i < values.length; i++) {
                values[i] = random.nextInt(1000);
                pq.insert(values[i]);
                check(pq.isMinHeap(), "heap order broken after insert " + i);
            }
            Arrays.sort(values);
            for (int value : values) {
                check(pq.min() == value, "min() wrong");
                check(pq.delMin() == value, "delMin() out of order");
                check(pq.isMinHeap(), "heap order broken after delMin");
            }
            check(pq.isEmpty(), "heap should be empty");
        });

        test("T08 own heap: empty heap throws, null insert refused", () -> {
            MyMinPQ<Integer> pq = new MyMinPQ<>();
            try {
                pq.delMin();
                throw new AssertionError("delMin on empty did not throw");
            } catch (NoSuchElementException expected) {
                // correct
            }
            expectIllegal(() -> pq.insert(null), "null insert accepted");
        });

        test("T09 top-k: heap result equals sorting result (sizes 10, 100, 1000, 10000)", () -> {
            for (int n : new int[]{10, 100, 1000, 10000}) {
                AIModel[] all = DataGenerator.generate(n, 99);
                for (int k : new int[]{1, 5, 10, n, n + 5}) {
                    AIModel[] a = RankingService.topKBySorting(all, k);
                    AIModel[] b = RankingService.topKByHeap(all, k);
                    check(Arrays.equals(a, b), "different result for n=" + n + " k=" + k);
                    check(a.length == Math.min(k, n), "wrong length for n=" + n + " k=" + k);
                    for (int i = 1; i < a.length; i++) {
                        check(a[i - 1].compareTo(a[i]) > 0, "not best-first for n=" + n);
                    }
                }
            }
        });

        test("T10 top-k with k <= 0 is refused (invalid input)", () -> {
            AIModel[] all = DataGenerator.generate(10, 1);
            expectIllegal(() -> RankingService.topKByHeap(all, 0), "heap accepted k=0");
            expectIllegal(() -> RankingService.topKBySorting(all, -3), "sort accepted k=-3");
        });

        test("T11 alphabetical order and name range (red-black tree)", () -> {
            ModelRegistry r = new ModelRegistry();
            for (AIModel m : DataGenerator.generate(300, 5)) {
                r.add(m);
            }
            List<AIModel> list = r.inNameOrder();
            check(list.size() == 300, "should list 300");
            for (int i = 1; i < list.size(); i++) {
                check(list.get(i - 1).getName().compareTo(list.get(i).getName()) < 0, "not sorted");
            }
            for (AIModel m : r.inNameRange("KNN", "Lasso_999999")) {
                check(m.getName().compareTo("KNN") >= 0 && m.getName().compareTo("Lasso_999999") <= 0,
                        "outside range: " + m.getName());
            }
            check(r.inNameRange("Z", "A").isEmpty(), "reversed range should be empty");
            check(r.firstName().equals(list.get(0).getName()), "first name wrong");
            check(r.lastName().equals(list.get(299).getName()), "last name wrong");
        });

        test("T12 polymorphism: each subclass scores differently, more training = higher score", () -> {
            AIModel c = new ClassificationModel("C", "Cats", 1000, 10);
            AIModel g = new RegressionModel("R", "Cats", 1000, 10);
            check(c.getScore() != g.getScore(), "same score for both types");
            check(Math.abs(c.getScore() - 50.485) < 0.01, "classification score wrong: " + c.getScore());
            check(Math.abs(g.getScore() - 40.584) < 0.01, "regression score wrong: " + g.getScore());
            AIModel more = new ClassificationModel("C2", "Cats", 1000, 50);
            check(more.getScore() > c.getScore(), "more epochs should score higher");
            check(more.getScore() < 100, "score must stay below 100");
        });

        test("T13 CSV loader: valid lines loaded, bad and duplicate lines skipped", () -> {
            File file = File.createTempFile("models", ".csv");
            file.deleteOnExit();
            try (PrintWriter out = new PrintWriter(file)) {
                out.println("name,type,datasetName,datasetSize,epochs");
                out.println("Good1,classification,Cats,1000,10");
                out.println("Good2,regression,Houses,2000,20");
                out.println("Bad1,classification,Cats,abc,10");
                out.println("Bad2,magic,Cats,100,10");
                out.println("Bad3,classification,Cats,100");
                out.println("Good1,classification,Cats,1000,10");
                out.println("");
            }
            ModelRegistry r = new ModelRegistry();
            CsvModelLoader.Report report = CsvModelLoader.load(file.getPath(), r);
            check(report.getLoaded() == 2, "should load 2, loaded " + report.getLoaded());
            check(report.getProblems().size() == 4, "should skip 4, skipped " + report.getProblems().size());
            check(r.size() == 2, "registry size should be 2");
        });

        test("T14 missing CSV file gives an IOException (not a crash)", () -> {
            try {
                CsvModelLoader.load("data/does_not_exist.csv", new ModelRegistry());
                throw new AssertionError("no exception for missing file");
            } catch (java.io.IOException expected) {
                // correct
            }
        });

        test("T15 different dataset sizes: build, top-10 and lookup work (with timings)", () -> {
            for (int n : new int[]{100, 1000, 10000, 100000}) {
                AIModel[] all = DataGenerator.generate(n, 42);
                long t0 = System.nanoTime();
                ModelRegistry r = new ModelRegistry();
                for (AIModel m : all) {
                    r.add(m);
                }
                long t1 = System.nanoTime();
                AIModel[] top = RankingService.topKByHeap(r.toArray(), 10);
                long t2 = System.nanoTime();
                check(r.size() == n, "wrong size for n=" + n);
                check(r.find(all[n / 2].getName()) != null, "lookup failed for n=" + n);
                check(top.length == 10, "top-10 length wrong");
                System.out.printf("      n=%-7d build registry %9.2f ms | top-10 %9.2f ms%n",
                        n, (t1 - t0) / 1e6, (t2 - t1) / 1e6);
            }
        });

        System.out.println();
        System.out.println("Result: " + passed + " passed, " + failed + " failed");
        if (failed > 0) {
            System.exit(1);
        }
    }
}
