# Experimental Results

Our group compared three routing algorithms using 5, 10, 20, and 40 delivery stops.

## Results for 40 Delivery Stops

| Algorithm | Median Runtime (ns) | Distance (km) |
|---|---:|---:|
| Fixed-Order Baseline | 350.5 | 977.30 |
| Nearest Neighbor | 9910 | 240.37 |
| 2-opt | 23110 | 229.20 |

## Results Analysis

- Baseline was the fastest algorithm but produced the longest delivery route.
- Nearest Neighbor significantly reduced the delivery distance.
- 2-opt produced the shortest delivery route.
- At 40 stops, 2-opt reduced the delivery distance by 76.55% compared to the baseline.

## Experiment Notes

The published results used Python/SciPy for distance preprocessing and Java for algorithm timing.

Distance matrix construction and memory usage were not included in the measurements. The separate Java-only benchmark should be reported separately.

## Results File

- [Experimental Results CSV](summary.csv)
- [Experimental Methodology](../docs/EXPERIMENT.md)

## Conclusion

Our results show that the fastest algorithm does not always provide the best delivery route. Nearest Neighbor provides a good balance between speed and distance, while 2-opt provides better route quality at a higher computational cost.
