# Delivery Route Optimization — CPS 3440

Kean University | Analysis of Algorithms

## Project Overview

Our project compares different algorithms to find efficient delivery routes using real NYC transportation data. Our goal is to reduce travel distance and understand how algorithm performance changes as the number of delivery stops increases.

## Team Members

- Jhon
- Christian
- Mohand Attia
- Jose

## Dataset

We used the NYC Truck Routes dataset from NYC Open Data.

- Original records: 32,939
- Cleaned records: 32,799
- Graph vertices: 50,469
- Graph edges: 53,483

Dataset source:
https://data.cityofnewyork.us/Transportation/New-York-City-Truck-Routes/jjja-shxy

## Algorithms

- Fixed-Order Baseline: Visits delivery stops in their original order.
- Nearest Neighbor: Selects the closest unvisited delivery stop.
- 2-opt: Improves the route by reversing segments to reduce distance.
- Dijkstra: Calculates shortest-path distances between locations.

## Algorithm Complexity

| Algorithm | Time Complexity |
|---|---|
| Baseline | O(k) |
| Nearest Neighbor | O(k²) |
| 2-opt | O(k³) per pass |
| Dijkstra | O((V+E) log V) |

The shared distance matrix requires O(k²) space.

## Experimental Results

We tested 5, 10, 20, and 40 delivery stops.

Results for 40 stops:

| Algorithm | Runtime (ns) | Distance (km) |
|---|---:|---:|
| Baseline | 350.5 | 977.30 |
| Nearest Neighbor | 9910 | 240.37 |
| 2-opt | 23110 | 229.20 |

Baseline was the fastest, while 2-opt produced the shortest route and reduced distance by 76.55% compared to Baseline.

The published results used Python/SciPy distance preprocessing and Java strategy timing. Matrix construction was excluded from timing, and memory was not measured.

## How to Run the Program

Requires Java 17 or newer.

```bash
mkdir -p build
javac -d build dijkstra/*.java src/*.java tests/*.java benchmarks/*.java
java -cp build DijkstraRoutesTest
java -cp build RouteStrategiesTest
```

To run the program with the cleaned dataset:

```bash
java -cp build DijkstraRoutes "cleaned.csv"
java -cp build Benchmark "cleaned.csv"
```

Replace cleaned.csv with the actual dataset path. The Java-only benchmark is separate from the published experiment.

## Project Files

- [Source Code](src/)
- [Dijkstra Implementation](dijkstra/)
- [Tests](tests/)
- [Dataset Information](data/)
- [Benchmarks](benchmarks/)
- [Experimental Results](results/)
- [Experimental Methodology](docs/EXPERIMENT.md)
- [Team Contributions](CONTRIBUTIONS.md)

## Limitations and Future Improvements

Our project uses an educational road-network model, not a legal truck navigation system. Future improvements include real-time traffic, larger experiments, delivery time restrictions, and improved route planning.

## Project Website

Official GitHub Pages link will be added after publication.

## Conclusion

Our project demonstrates how different algorithms affect delivery distance and execution time. The results show that faster algorithms do not always produce better delivery routes.

## Interactive route map

Open [the offline route viewer](results/route-map.html) in a browser. It compares
fixed order, nearest neighbor, and 2-opt on the same 10 sampled stops. Scroll to
zoom, drag to pan, or select another strategy. The road geometry is drawn offline
without street-name tiles. Each displayed route follows actual Dijkstra graph edges.

To regenerate from the repository root:

```sh
javac -d build dijkstra/DijkstraRoutes.java src/RouteStrategies.java src/MapDemo.java
java -cp build MapDemo "path/to/truck-routes.csv"
```

Optionally append a stop count from 2 to 40. The generator checks that rendered
path costs equal calculated tour costs. It writes results/route-map.html using
map-viewer-template.html. The committed example uses Jhon's original 32,939-row
snapshot with Java Random(42): baseline 248.023 km, nearest neighbor 146.611 km,
and 2-opt 122.894 km. It is separate from the published cleaned-data benchmarks.
No runtime comparison is displayed by this map; it demonstrates distances and routes.
