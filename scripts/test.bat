@echo off
rem Runs all tests and saves the output to results\test_output.txt.
if not exist results mkdir results
java -cp out;lib\algs4.jar tracker.test.TestRunner > results\test_output.txt
type results\test_output.txt
