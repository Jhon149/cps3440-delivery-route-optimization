# NYC Truck Routes Dijkstra Java Project

This is Jhon's Dijkstra component for CPS 3440 Delivery Route Optimization.
It loads NYC Truck Routes geometry, builds a weighted graph, and finds a shortest
path between two reproducible demonstration endpoints. Integration with the other
team algorithms remains to be verified.

## Requirements and running

Use JDK 17 or newer with java and javac on PATH (verified with JDK 21).
No external libraries, Python, or Maven are required.

Open this folder in VS Code and choose Terminal > New Terminal. Run:

```powershell
javac -d build DijkstraRoutes.java DijkstraRoutesTest.java
java -cp build DijkstraRoutesTest
java -cp build DijkstraRoutes New_York_City_Truck_Routes_20261027.csv
```

For a smaller development run:

```powershell
java -cp build DijkstraRoutes New_York_City_Truck_Routes_20261027.csv --limit 1000 --precision 5
```

Quote paths containing spaces. --limit counts successfully parsed line geometry
records. Invalid/unsupported geometries are skipped and reported. Missing geometry
headers and malformed CSV quoting produce an error. Generated classes go in build;
that folder can be deleted and regenerated.

## Files

- DijkstraRoutes.java: CSV/WKT loading, graph construction, Dijkstra, connected components, CLI.
- DijkstraRoutesTest.java: algorithm and data-loading checks.
- The CSV is acquired separately using the instructions below.

## Get the dataset

The CSV is not committed to this repository. Open the NYC Open Data source linked
below and export the dataset as CSV. Save it in this dijkstra folder. You can pass
any filename to the application; the commands above use the locally tested name
New_York_City_Truck_Routes_20261027.csv. The file must contain the_geom in WKT format.
A newer export may produce different counts or routes. The team's cleaned 32,799-row
snapshot is different from Jhon's tested 32,939-row snapshot; agree on one version
before comparing algorithms. Check the source's applicable usage terms.

## Algorithm and complexity

Each node is a longitude/latitude pair. Consecutive geometry coordinates become
undirected edges weighted by Haversine distance in meters. Duplicate edges retain
the shortest weight. Coordinates are rounded to five decimal places by default.

Dijkstra is implemented directly using PriorityQueue as a min-heap, maps for
best distances/predecessors, and a set of settled nodes. It returns distance in
meters, the ordered path, and the number of explored nodes. It assumes finite,
nonnegative edge weights. Unreachable routes return infinity and an empty path.

Breadth-first search finds the largest connected component. Its lexicographically
smallest/largest coordinates serve as demonstration endpoints, not customer stops.
Graph-building time is separate from Dijkstra time.

For V vertices and E edges, graph storage is O(V + E). Lazy heap updates give
Dijkstra O((V + E) log(E + 1)) time and O(V + E) auxiliary memory in the worst
case, conventionally O((V + E) log V) time for simple graphs.

## Dataset and verification

Source: NYC Department of Transportation, NYC Open Data,
[New York City Truck Routes](https://data.cityofnewyork.us/Transportation/New-York-City-Truck-Routes/jjja-shxy).
The locally tested snapshot is dated October 27, 2026. The loader uses the_geom and
supports LINESTRING/MULTILINESTRING WKT with optional Z/M ordinates. It is not
a general GIS parser. Check source usage terms before redistributing the dataset.

Verified full-data results:

- 32,939 loaded rows, zero skipped geometry rows.
- 50,469 nodes, 53,483 undirected edges.
- 60.267 km demo route, 1,568 path nodes, 48,180 explored nodes.

Runtime varies. These are verification results, not controlled benchmarks.
Use JVM warm-up and repeated trials for formal experiments.

Tests cover shortest paths, identical/disconnected/missing endpoints, connected
components, Haversine distances, CSV quotes/BOM/embedded newlines, multiline
geometry, duplicate edges, row limits, and missing headers.

## Calling from teammates' Java code

Compile the classes together in the same default package:

```java
var loaded = DijkstraRoutes.buildGraph(java.nio.file.Path.of(csvPath), 5, null);
var graph = loaded.graph();
// start and goal must be Node coordinates present in graph.
var result = DijkstraRoutes.dijkstra(graph, start, goal);
double meters = result.distance();
var path = result.path();
int explored = result.explored();
```

The team must agree on a shared graph, stop representation, and calling interface.
Coordinates are longitude first, latitude second.

## Limitations and remaining group work

The network assumes two-way travel and does not enforce turns or truck access.
Coordinate rounding can incorrectly join overpasses or miss real intersections.
Weights estimate distance, not travel time or traffic. This is an educational
model, not a legal navigation system.

Dijkstra connects two nodes; it does not choose the best order for visiting multiple
delivery stops. The full group project still needs integration, meaningful algorithm
comparisons, repeated multi-size benchmarks, charts, contribution records, paper,
website, and presentation.
