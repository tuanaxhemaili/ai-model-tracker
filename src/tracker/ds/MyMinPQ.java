package tracker.ds;

import java.util.NoSuchElementException;

/**
 * MyMinPQ = OWN IMPLEMENTATION (written from scratch, NOT from algs4) of a
 * MIN PRIORITY QUEUE using a BINARY HEAP stored in an array.
 *
 * CORE ALGORITHM of this project (the "independent implementation" requirement).
 *
 * HEAP rules (index 1 is the root, the array is used as a tree):
 *   - parent of k is k/2, children of k are 2k and 2k+1
 *   - HEAP ORDER: every parent is smaller than or equal to its children,
 *     so the SMALLEST item is always at index 1.
 *
 * COMPLEXITY: insert O(log N), delMin O(log N), min O(1), memory O(N).
 */
public class MyMinPQ<Key extends Comparable<Key>> {

    private Key[] heap;   // heap[1..size] holds the items, heap[0] is not used
    private int size;     // number of items in the heap

    // CONSTRUCTOR: starts with room for 8 items; the array grows when needed
    @SuppressWarnings({"unchecked", "rawtypes"})
    public MyMinPQ() {
        heap = (Key[]) new Comparable[9];
        size = 0;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    // Returns the smallest item without removing it
    public Key min() {
        if (isEmpty()) {
            throw new NoSuchElementException("Priority queue is empty.");
        }
        return heap[1];
    }

    // INSERT: put the new item at the end, then SWIM it up to its place
    public void insert(Key item) {
        if (item == null) {
            throw new IllegalArgumentException("Cannot insert null.");
        }
        if (size == heap.length - 1) {
            resize(2 * heap.length);   // array is full: double its length
        }
        size++;
        heap[size] = item;
        swim(size);
    }

    // DELETE MIN: take the root, move the last item to the root, then SINK it down
    public Key delMin() {
        if (isEmpty()) {
            throw new NoSuchElementException("Priority queue is empty.");
        }
        Key smallest = heap[1];
        exchange(1, size);
        size--;
        heap[size + 1] = null;   // let Java free the removed item
        sink(1);
        return smallest;
    }

    // SWIM (bottom-up repair): while the item is smaller than its parent, swap upwards
    private void swim(int k) {
        while (k > 1 && greater(k / 2, k)) {
            exchange(k, k / 2);
            k = k / 2;
        }
    }

    // SINK (top-down repair): while the item is bigger than a child, swap with the smaller child
    private void sink(int k) {
        while (2 * k <= size) {
            int child = 2 * k;                              // left child
            if (child < size && greater(child, child + 1)) {
                child++;                                    // right child is smaller
            }
            if (!greater(k, child)) {
                break;                                      // heap order is restored
            }
            exchange(k, child);
            k = child;
        }
    }

    // true if heap[i] is bigger than heap[j]
    private boolean greater(int i, int j) {
        return heap[i].compareTo(heap[j]) > 0;
    }

    private void exchange(int i, int j) {
        Key temp = heap[i];
        heap[i] = heap[j];
        heap[j] = temp;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void resize(int capacity) {
        Key[] bigger = (Key[]) new Comparable[capacity];
        for (int i = 1; i <= size; i++) {
            bigger[i] = heap[i];
        }
        heap = bigger;
    }

    // Used by the tests: checks that EVERY parent is <= its children
    public boolean isMinHeap() {
        for (int k = 2; k <= size; k++) {
            if (heap[k / 2].compareTo(heap[k]) > 0) {
                return false;
            }
        }
        return true;
    }
}
