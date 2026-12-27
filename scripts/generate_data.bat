@echo off
rem Re-creates the three dataset files in the data folder (always the same content: seed 42).
java -cp out;lib\algs4.jar tracker.io.DataGenerator
