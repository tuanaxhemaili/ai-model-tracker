package tracker.bench;

import edu.princeton.cs.algs4.LinearProbingHashST;
import edu.princeton.cs.algs4.RedBlackBST;
import tracker.io.DataGenerator;
import tracker.model.AIModel;
import tracker.service.RankingService;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.Random;

/**
 * Benchmark = measures execution time for different input sizes.
 *
 * TEST 1 (the required comparison): top-k by full SORTING vs by our own HEAP.
 * TEST 2 (k sweep): how the result changes when k grows (N fixed).
 * TEST 3 (extra): finding a name with a linear scan vs red-black tree vs hash table.
 *
 * METHOD: 5 warm-up runs (the JVM optimises the code while running), then 11 timed runs
 * with System.nanoTime(). The reported time is the MEDIAN of the 11 runs, because the
 * median is not spoiled by one slow run (for example when the garbage collector runs).
 * Results are printed and saved to results/benchmark_results.csv.
 */
public final class Benchmark {

    private static final int WARMUP = 5;
    private static final int RUNS = 11;
    private static double sink;   // we use every result, so the JVM cannot skip the work

    private Benchmark() {
    }

    // One piece of work to time; it returns a number so its result is really used
    private interface Work {
        double run();
    }

    private static double medianMs(Work work) {
        for (int i = 0; i < WARMUP; i++) {
            sink += work.run();
        }
        double[] times = new double[RUNS];
        for (int i = 0; i < RUNS; i++) {
            long start = System.nanoTime();
            sink += work.run();
            times[i] = (System.nanoTime() - start) / 1e6;   // nanoseconds -> milliseconds
        }
        Arrays.sort(times);
        return times[RUNS / 2];   // the middle value
    }

    private static double bySorting(AIModel[] all, int k) {
        return medianMs(() -> RankingService.topKBySorting(all, k)[0].getScore());
    }

    private static double byHeap(AIModel[] all, int k) {
        return medianMs(() -> RankingService.topKByHeap(all, k)[0].getScore());
    }

    public static void main(String[] args) throws IOException {
        int[] sizes = {1_000, 10_000, 100_000};
        StringBuilder csv = new StringBuilder("test,N,k,approachA_ms,approachB_ms,approachC_ms\n");

        System.out.println("TEST 1: top-10 models. Merge sort (A) vs own heap (B)");
        System.out.printf("%10s %14s %14s %10s%n", "N", "sort (ms)", "heap (ms)", "sort/heap");
        for (int n : sizes) {
            AIModel[] all = DataGenerator.generate(n, 42);
            double sortMs = bySorting(all, 10);
            double heapMs = byHeap(all, 10);
            System.out.printf("%10d %14.3f %14.3f %9.1fx%n", n, sortMs, heapMs, sortMs / heapMs);
            csv.append(String.format("topk_sort_vs_heap,%d,10,%.4f,%.4f,%n", n, sortMs, heapMs));
        }

        System.out.println();
        System.out.println("TEST 2: N = 100000, k grows. Merge sort (A) vs own heap (B)");
        System.out.printf("%10s %14s %14s %10s%n", "k", "sort (ms)", "heap (ms)", "sort/heap");
        AIModel[] big = DataGenerator.generate(100_000, 42);
        for (int k : new int[]{10, 1_000, 10_000, 50_000, 100_000}) {
            double sortMs = bySorting(big, k);
            double heapMs = byHeap(big, k);
            System.out.printf("%10d %14.3f %14.3f %9.1fx%n", k, sortMs, heapMs, sortMs / heapMs);
            csv.append(String.format("k_sweep,100000,%d,%.4f,%.4f,%n", k, sortMs, heapMs));
        }

        System.out.println();
        System.out.println("TEST 3 (extra): 1000 lookups by name. Linear scan (A), red-black tree (B), hash table (C)");
        System.out.printf("%10s %14s %14s %14s%n", "N", "scan (ms)", "RB tree (ms)", "hash (ms)");
        for (int n : sizes) {
            AIModel[] all = DataGenerator.generate(n, 42);
            RedBlackBST<String, AIModel> tree = new RedBlackBST<>();                 // LIBRARY
            LinearProbingHashST<String, AIModel> hash = new LinearProbingHashST<>(); // LIBRARY
            for (AIModel m : all) {
                tree.put(m.getName(), m);
                hash.put(m.getName(), m);
            }
            Random random = new Random(7);
            String[] wanted = new String[1000];
            for (int i = 0; i < wanted.length; i++) {
                wanted[i] = all[random.nextInt(n)].getName();
            }
            double scanMs = medianMs(() -> {
                double total = 0;
                for (String name : wanted) {
                    for (AIModel m : all) {                 // linear scan: look at every model
                        if (m.getName().equals(name)) {
                            total += m.getScore();
                            break;
                        }
                    }
                }
                return total;
            });
            double treeMs = medianMs(() -> {
                double total = 0;
                for (String name : wanted) {
                    total += tree.get(name).getScore();
                }
                return total;
            });
            double hashMs = medianMs(() -> {
                double total = 0;
                for (String name : wanted) {
                    total += hash.get(name).getScore();
                }
                return total;
            });
            System.out.printf("%10d %14.3f %14.3f %14.3f%n", n, scanMs, treeMs, hashMs);
            csv.append(String.format("lookup_1000,%d,,%.4f,%.4f,%.4f%n", n, scanMs, treeMs, hashMs));
        }

        try (PrintWriter out = new PrintWriter("results/benchmark_results.csv")) {
            out.print(csv);
        }
        System.out.println();
        System.out.println("Saved results/benchmark_results.csv (check value " + (sink > 0) + ")");
    }
}
