@echo off
rem Runs the performance comparison (takes about 1 minute). Saves results\benchmark_results.csv
if not exist results mkdir results
java -cp out;lib\algs4.jar tracker.bench.Benchmark > results\benchmark_console.txt
type results\benchmark_console.txt
