# Experimental Methodology

## Objective

The goal of our experiment is to compare the runtime and delivery distance of three different routing algorithms using real NYC transportation data.

## Algorithms Tested

- Fixed-Order Baseline
- Nearest Neighbor
- Nearest Neighbor with 2-opt optimization

## Testing Method

- Delivery stops tested: 5, 10, 20, and 40.
- Random seed: 42.
- All algorithms use the same shortest-path distance matrix.
- All routes start and end at the same starting location.
- The benchmark protocol uses 10 warm-up runs and 30 timed repetitions.
- The 2-opt algorithm is limited to 100 passes.

## Performance Measurements

- Median runtime in nanoseconds.
- Total delivery distance in kilometers.
- Percentage improvement compared to the baseline.

## Experimental Results

Results for 40 delivery stops:

| Algorithm | Runtime (ns) | Distance (km) |
|---|---:|---:|
| Baseline | 350.5 | 977.30 |
| Nearest Neighbor | 9910 | 240.37 |
| 2-opt | 23110 | 229.20 |

The baseline was the fastest algorithm, while 2-opt produced the shortest delivery route.

At 40 stops, 2-opt reduced the delivery distance by 76.55% compared to the baseline.

## Time Complexity

- Baseline: O(k)
- Nearest Neighbor: O(k²)
- 2-opt: O(k³) per pass

Here, k represents the number of delivery stops.

The exact Traveling Salesman Problem is NP-hard. Our algorithms use practical heuristics instead of searching every possible route.

## Experimental Environment

- Programming language: Java
- Distance preprocessing for published results: Python/SciPy
- Hardware, operating system, and original JDK version: To be confirmed.

## Limitations

The published runtime measurements exclude distance matrix construction. Memory usage was not measured.

The published results and the separate Java-only benchmark should not be treated as the same experiment.

Repeated testing on one set of locations does not guarantee the same results for every possible delivery route.

## Conclusion

Our experiments show that the fastest algorithm does not always produce the shortest route. Nearest Neighbor provides a balance between speed and distance, while 2-opt produces better routes at a higher computational cost.
