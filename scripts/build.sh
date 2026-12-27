#!/bin/sh
# Run from the project root.
mkdir -p out; find src test -name "*.java" > sources.txt; javac -cp lib/algs4.jar -d out @sources.txt && echo BUILD OK
