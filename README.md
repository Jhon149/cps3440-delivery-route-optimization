# Delivery Route Optimization — CPS 3440
Kean University | Analysis of Algorithms

## Overview
Real NYC truck-route geometry is modeled as an undirected weighted graph. Dijkstra computes shortest paths; fixed order, nearest neighbor and bounded 2-opt compare closed delivery tours. This is an educational distance model, not legal truck navigation.

## Quick start
Requires Java 17+ (CI uses Java 21). From the repository root:
```sh
mkdir -p build
javac -d build dijkstra/*.java src/*.java tests/*.java benchmarks/*.java
java -cp build DijkstraRoutesTest
java -cp build RouteStrategiesTest
```
For a real-data demo, obtain the team's cleaned CSV as described in [data/README.md](data/README.md), then run:
```sh
java -cp build DijkstraRoutes "cleaned.csv"
java -cp build Benchmark "cleaned.csv" > results/java-run.csv
```
Replace cleaned.csv with your actual filename. The Java benchmark builds its own distance matrix and may take time.

## Repository guide
- [Dijkstra implementation](dijkstra/DijkstraRoutes.java)
- [Tour strategies](src/RouteStrategies.java)
- [Benchmark](benchmarks/Benchmark.java)
- [Tests](tests/RouteStrategiesTest.java) and [CI](.github/workflows/test.yml)
- [Experimental protocol](docs/EXPERIMENT.md)
- [Recorded summary](results/summary.csv)
- [Contributions](CONTRIBUTIONS.md)

## Recorded results
The published summary used SciPy Dijkstra preprocessing on the cleaned CSV, Python seed 42 sampling, and Java strategy timing (10 warmups and 30 measurements per strategy and size). The Java-only benchmark instead sorts nodes and uses Java Random(42); it is a separate runnable experiment, not an exact reproduction of those published numbers. The original cleaned CSV and exact alternate preprocessing artifacts must be supplied separately. At 40 stops, fixed order measured 977.30 km, nearest neighbor 240.37 km and 2-opt 229.20 km. Matrix construction was excluded from timing; memory was not measured. One sampled instance per size and JVM effects limit generalization.

## Showcase
[Website preview from main](https://htmlpreview.github.io/?https://github.com/Jhon149/cps3440-delivery-route-optimization/blob/main/index.html)
