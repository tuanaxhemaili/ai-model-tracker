#!/bin/sh
# Run from the project root.
mkdir -p results; java -cp out:lib/algs4.jar tracker.test.TestRunner | tee results/test_output.txt
