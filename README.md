# Delivery Route Optimization — CPS 3440
Kean University. Java 17+ required.

Compile: `javac -d build dijkstra/*.java src/*.java tests/*.java benchmarks/*.java`

Run tests: `java -cp build DijkstraRoutesTest` and `java -cp build RouteStrategiesTest`.

Run benchmark: `java -cp build Benchmark cleaned.csv`.

Dijkstra supplies road distances; fixed order, nearest neighbor and 2-opt compare closed tours. See [results](results/summary.csv), [protocol](docs/EXPERIMENT.md), [dataset](data/README.md), [contributions](CONTRIBUTIONS.md). Recorded results used SciPy distance preprocessing and Java strategy timing; memory was not measured. Graph is undirected and does not enforce truck restrictions.

[Website preview](https://htmlpreview.github.io/?https://github.com/Jhon149/cps3440-delivery-route-optimization/blob/For-td/index.html)
