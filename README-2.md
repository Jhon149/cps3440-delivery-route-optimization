# Experimental results

The published summary.csv records median ordering runtime and tour distance for fixed order, nearest neighbor and 2-opt at 5, 10, 20 and 40 stops. These are the recorded Python/SciPy preprocessing and Java timing results, not results from the separate Java-only benchmark.

At 40 stops:

| Strategy | Median runtime (ns) | Distance (km) |
|---|---:|---:|
| Fixed order | 350.5 | 977.30 |
| Nearest neighbor | 9910 | 240.37 |
| 2-opt | 23110 | 229.20 |

Fixed order was fastest at every tested size. 2-opt produced the shortest tour at every tested size and reduced distance by 76.55% relative to fixed order at 40 stops. Runtime did not increase consistently with input size. Matrix construction and memory were not measured.

See docs/EXPERIMENT.md for methodology. Keep raw measurements and preprocessing artifacts alongside the summary if available. Save separate Java benchmark output as java-run.csv; do not overwrite summary.csv.
