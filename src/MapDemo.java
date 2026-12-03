import java.nio.file.*;
import java.util.*;

/** Exports a self-contained, offline geographic route viewer. */
public class MapDemo {
    static String point(DijkstraRoutes.Node n) {
        return "[" + n.longitude() + "," + n.latitude() + "]";
    }
    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            System.out.println("Usage: java -cp build MapDemo <csv_file> [stop_count=10]");
            return;
        }
        int count = args.length > 1 ? Integer.parseInt(args[1]) : 10;
        if (count < 2 || count > 40) throw new IllegalArgumentException("Choose 2 to 40 stops");
        System.out.println("Loading roads and calculating paths...");
        var graph = DijkstraRoutes.buildGraph(Path.of(args[0]), 5, null).graph();
        var nodes = DijkstraRoutes.largestComponent(graph);
        if (nodes.size() < count) throw new IllegalArgumentException("Not enough connected nodes");
        Collections.sort(nodes);
        Collections.shuffle(nodes, new Random(42));
        var stops = new ArrayList<>(nodes.subList(0, count));
        double[][] distances = new double[count][count];
        Map<String, List<DijkstraRoutes.Node>> paths = new HashMap<>();
        for (int i = 0; i < count; i++) for (int j = i + 1; j < count; j++) {
            var route = DijkstraRoutes.dijkstra(graph, stops.get(i), stops.get(j));
            if (!Double.isFinite(route.distance())) throw new IllegalStateException("Unreachable stop");
            distances[i][j] = distances[j][i] = route.distance();
            paths.put(i + ":" + j, route.path());
        }
        StringJoiner roadData = new StringJoiner(",", "[", "]");
        for (var entry : graph.entrySet()) for (var neighbor : entry.getValue().keySet())
            if (entry.getKey().compareTo(neighbor) < 0)
                roadData.add("[" + point(entry.getKey()) + "," + point(neighbor) + "]");
        StringJoiner stopData = new StringJoiner(",", "[", "]");
        stops.forEach(n -> stopData.add(point(n)));
        StringJoiner routes = new StringJoiner(",", "[", "]");
        int[][] orders = {RouteStrategies.baseline(count), RouteStrategies.nearest(distances), RouteStrategies.twoOpt(distances)};
        String[] names = {"Fixed-order baseline", "Greedy nearest neighbor", "Greedy + 2-opt"};
        for (int algorithm = 0; algorithm < orders.length; algorithm++) {
            int[] order = orders[algorithm];
            List<DijkstraRoutes.Node> fullPath = new ArrayList<>();
            for (int k = 0; k < count; k++) {
                int a = order[k], b = order[(k + 1) % count];
                var leg = new ArrayList<>(paths.get(Math.min(a, b) + ":" + Math.max(a, b)));
                if (a > b) Collections.reverse(leg);
                if (!fullPath.isEmpty()) leg.remove(0);
                fullPath.addAll(leg);
            }
            // Check that the displayed path has the same cost as the strategy's tour.
            double actual = 0;
            for (int k = 1; k < fullPath.size(); k++) actual += graph.get(fullPath.get(k - 1)).get(fullPath.get(k));
            double expected = RouteStrategies.cost(distances, order);
            if (Math.abs(actual - expected) > 0.01) throw new IllegalStateException("Path cost mismatch");
            StringJoiner pathData = new StringJoiner(",", "[", "]");
            fullPath.forEach(n -> pathData.add(point(n)));
            routes.add("{\"name\":\"" + names[algorithm] + "\",\"meters\":" + expected
                    + ",\"order\":" + Arrays.toString(order) + ",\"path\":" + pathData + "}");
            System.out.printf(Locale.ROOT, "%s: %.3f km%n", names[algorithm], expected / 1000);
        }
        String template = Files.readString(Path.of("map-viewer-template.html"));
        String html = template.replace("/*ROUTE_DATA*/", "const roads=" + roadData + ";const stops=" + stopData + ";const routes=" + routes + ";");
        Path output = Path.of("results", "route-map.html");
        Files.createDirectories(output.getParent());
        Files.writeString(output, html);
        System.out.println("Open in your browser: " + output.toAbsolutePath());
    }
}
