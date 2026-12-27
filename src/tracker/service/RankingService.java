package tracker.service;

import edu.princeton.cs.algs4.Merge;
import tracker.ds.MyMinPQ;
import tracker.model.AIModel;

/**
 * RankingService = finds the TOP-K best models (highest score first).
 *
 * THE REQUIRED COMPARISON: two approaches to the same task.
 *   Approach A (sorting):  sort ALL N models with algs4 Merge sort, take the best k.
 *                          Time O(N log N), extra memory O(N).
 *   Approach B (heap):     keep only the k best in OUR OWN min-heap (MyMinPQ).
 *                          Time O(N log k), extra memory O(k).
 * Both use the same compareTo() rule, so they must return the SAME list.
 */
public final class RankingService {

    private RankingService() {
    }

    // APPROACH A: full sort with the algs4 library Merge sort (LIBRARY code)
    public static AIModel[] topKBySorting(AIModel[] all, int k) {
        checkK(k);
        AIModel[] copy = all.clone();     // do not change the caller's array
        Merge.sort(copy);                 // LIBRARY: ascending by compareTo (worst ... best)
        int count = Math.min(k, copy.length);
        AIModel[] best = new AIModel[count];
        for (int i = 0; i < count; i++) {
            best[i] = copy[copy.length - 1 - i];   // read from the end: best first
        }
        return best;
    }

    // APPROACH B: bounded min-heap with OUR OWN MyMinPQ (OWN IMPLEMENTATION)
    public static AIModel[] topKByHeap(AIModel[] all, int k) {
        checkK(k);
        MyMinPQ<AIModel> heap = new MyMinPQ<>();
        for (AIModel model : all) {
            heap.insert(model);
            if (heap.size() > k) {
                heap.delMin();    // throw away the worst of the k+1, so only the k best stay
            }
        }
        AIModel[] best = new AIModel[heap.size()];
        for (int i = best.length - 1; i >= 0; i--) {
            best[i] = heap.delMin();   // smallest comes out first, so fill from the back
        }
        return best;
    }

    // INPUT VALIDATION: k must be at least 1
    private static void checkK(int k) {
        if (k <= 0) {
            throw new IllegalArgumentException("k must be at least 1.");
        }
    }
}
