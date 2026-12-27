#!/bin/sh
# Run from the project root.
mkdir -p results; java -cp out:lib/algs4.jar tracker.bench.Benchmark | tee results/benchmark_console.txt
