import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

/** Educational undirected network: does not enforce one-way streets or turns. */
public class DijkstraRoutes {
    private static final double EARTH_RADIUS_M = 6_371_000.0;

    public record Node(double longitude, double latitude) implements Comparable<Node> {
        public int compareTo(Node other) {
            int order = Double.compare(longitude, other.longitude);
            return order != 0 ? order : Double.compare(latitude, other.latitude);
        }
        public String toString() { return "(" + longitude + ", " + latitude + ")"; }
    }
    public record BuildResult(Map<Node, Map<Node, Double>> graph, int rows, int skipped) {}
    public record RouteResult(double distance, List<Node> path, int explored) {}
    private record QueueEntry(double distance, Node node) {}

    public static double haversineM(Node a, Node b) {
        double lat1 = Math.toRadians(a.latitude()), lat2 = Math.toRadians(b.latitude());
        double dlat = lat2 - lat1;
        double dlon = Math.toRadians(b.longitude()) - Math.toRadians(a.longitude());
        double h = Math.pow(Math.sin(dlat / 2), 2)
                + Math.cos(lat1) * Math.cos(lat2) * Math.pow(Math.sin(dlon / 2), 2);
        return 2 * EARTH_RADIUS_M * Math.asin(Math.sqrt(Math.max(0, Math.min(1, h))));
    }

    /** Read CSV records, including quoted commas, escaped quotes and embedded newlines. */
    static List<String> readCsvRecord(PushbackReader reader) throws IOException {
        List<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean quoted = false, started = false;
        int value;
        while ((value = reader.read()) != -1) {
            started = true;
            char c = (char) value;
            if (c == '"') {
                if (quoted) {
                    int next = reader.read();
                    if (next == '"') field.append('"');
                    else {
                        quoted = false;
                        if (next != -1) reader.unread(next);
                    }
                } else if (field.length() == 0) quoted = true;
                else throw new IOException("Unexpected quote in CSV field");
            } else if (c == ',' && !quoted) {
                fields.add(field.toString());
                field.setLength(0);
            } else if ((c == '\n' || c == '\r') && !quoted) {
                if (c == '\r') {
                    int next = reader.read();
                    if (next != '\n' && next != -1) reader.unread(next);
                }
                fields.add(field.toString());
                return fields;
            } else field.append(c);
        }
        if (quoted) throw new IOException("Unclosed quoted CSV field");
        if (!started) return null;
        fields.add(field.toString());
        return fields;
    }

    /** Supports the dataset's LINESTRING/MULTILINESTRING WKT, including Z/M ordinates. */
    static List<List<Node>> parseLines(String wkt, int precision) {
        Matcher header = Pattern.compile("(?is)^\\s*(LINESTRING|MULTILINESTRING)(?:\\s+(?:ZM|Z|M))?\\s*(.*)$").matcher(wkt);
        if (!header.matches()) throw new IllegalArgumentException("Unsupported geometry");
        String body = header.group(2).trim();
        if (body.equalsIgnoreCase("EMPTY")) return List.of();
        boolean multi = header.group(1).equalsIgnoreCase("MULTILINESTRING");
        if (!body.startsWith("(") || !body.endsWith(")"))
            throw new IllegalArgumentException("Invalid WKT parentheses");
        body = body.substring(1, body.length() - 1).trim();
        String[] parts;
        if (multi) {
            if (!body.startsWith("(") || !body.endsWith(")"))
                throw new IllegalArgumentException("Invalid multiline WKT");
            parts = body.substring(1, body.length() - 1).split("\\)\\s*,\\s*\\(");
        } else parts = new String[] {body};
        List<List<Node>> lines = new ArrayList<>();
        double scale = Math.pow(10, precision);
        for (String part : parts) {
            List<Node> line = new ArrayList<>();
            for (String coordinate : part.split(",", -1)) {
                String[] ordinates = coordinate.trim().split("\\s+");
                if (ordinates.length < 2 || ordinates.length > 4)
                    throw new IllegalArgumentException("Invalid coordinate");
                double lon = Double.parseDouble(ordinates[0]);
                double lat = Double.parseDouble(ordinates[1]);
                for (String ordinate : ordinates)
                    if (!Double.isFinite(Double.parseDouble(ordinate)))
                        throw new IllegalArgumentException("Non-finite coordinate");
                if (Math.abs(lon) > 180 || Math.abs(lat) > 90)
                    throw new IllegalArgumentException("Coordinate outside longitude/latitude range");
                // rint uses ties-to-even rounding, as Python round normally does.
                lon = Math.rint(lon * scale) / scale;
                lat = Math.rint(lat * scale) / scale;
                line.add(new Node(lon == 0 ? 0 : lon, lat == 0 ? 0 : lat));
            }
            if (line.size() < 2) throw new IllegalArgumentException("Line needs two coordinates");
            lines.add(line);
        }
        return lines;
    }

    public static BuildResult buildGraph(Path csvPath, int precision, Integer limit) throws IOException {
        if (precision < 0 || precision > 10 || (limit != null && limit < 0))
            throw new IllegalArgumentException("Precision must be 0-10; limit must be nonnegative");
        Map<Node, Map<Node, Double>> graph = new LinkedHashMap<>();
        int rows = 0, skipped = 0;
        try (PushbackReader reader = new PushbackReader(Files.newBufferedReader(csvPath, StandardCharsets.UTF_8), 1)) {
            // Strip an optional UTF-8 BOM before parsing the CSV header.
            int first = reader.read();
            if (first != -1 && first != '\uFEFF') reader.unread(first);
            List<String> header = readCsvRecord(reader);
            if (header == null || !header.contains("the_geom"))
                throw new IOException("CSV must contain a the_geom column");
            int geometryColumn = header.indexOf("the_geom");
            List<String> record;
            while ((limit == null || rows < limit) && (record = readCsvRecord(reader)) != null) {
                List<List<Node>> lines;
                try {
                    if (geometryColumn >= record.size()) throw new IllegalArgumentException("Missing geometry");
                    lines = parseLines(record.get(geometryColumn), precision);
                } catch (IllegalArgumentException exception) {
                    skipped++;
                    continue;
                }
                for (List<Node> line : lines) {
                    for (int i = 1; i < line.size(); i++) {
                        Node a = line.get(i - 1), b = line.get(i);
                        if (a.equals(b)) continue;
                        double distance = haversineM(a, b);
                        graph.computeIfAbsent(a, key -> new LinkedHashMap<>()).merge(b, distance, Math::min);
                        graph.computeIfAbsent(b, key -> new LinkedHashMap<>()).merge(a, distance, Math::min);
                    }
                }
                rows++;
            }
        }
        return new BuildResult(graph, rows, skipped);
    }

    /** Dijkstra with lazy heap updates; assumes finite, nonnegative edge weights. */
    public static RouteResult dijkstra(Map<Node, Map<Node, Double>> graph, Node start, Node goal) {
        if (!graph.containsKey(start) || !graph.containsKey(goal))
            return new RouteResult(Double.POSITIVE_INFINITY, List.of(), 0);
        Map<Node, Double> distances = new HashMap<>();
        Map<Node, Node> previous = new HashMap<>();
        Set<Node> settled = new HashSet<>();
        PriorityQueue<QueueEntry> heap = new PriorityQueue<>(
                Comparator.comparingDouble(QueueEntry::distance).thenComparing(QueueEntry::node));
        distances.put(start, 0.0);
        heap.add(new QueueEntry(0, start));
        while (!heap.isEmpty()) {
            QueueEntry current = heap.remove();
            Node node = current.node();
            if (!settled.add(node)) continue;
            if (node.equals(goal)) {
                List<Node> path = new ArrayList<>();
                for (Node step = goal; step != null; step = previous.get(step)) path.add(step);
                Collections.reverse(path);
                return new RouteResult(current.distance(), path, settled.size());
            }
            for (var edge : graph.get(node).entrySet()) {
                double candidate = current.distance() + edge.getValue();
                if (candidate < distances.getOrDefault(edge.getKey(), Double.POSITIVE_INFINITY)) {
                    distances.put(edge.getKey(), candidate);
                    previous.put(edge.getKey(), node);
                    heap.add(new QueueEntry(candidate, edge.getKey()));
                }
            }
        }
        return new RouteResult(Double.POSITIVE_INFINITY, List.of(), settled.size());
    }

    public static List<Node> largestComponent(Map<Node, Map<Node, Double>> graph) {
        Set<Node> seen = new HashSet<>();
        List<Node> best = new ArrayList<>();
        for (Node node : graph.keySet()) {
            if (!seen.add(node)) continue;
            List<Node> component = new ArrayList<>();
            ArrayDeque<Node> queue = new ArrayDeque<>();
            queue.add(node);
            while (!queue.isEmpty()) {
                Node current = queue.remove();
                component.add(current);
                for (Node neighbor : graph.get(current).keySet())
                    if (seen.add(neighbor)) queue.add(neighbor);
            }
            if (component.size() > best.size()) best = component;
        }
        return best;
    }

    public static void main(String[] args) {
        if (args.length == 0 || args[0].equals("--help")) {
            System.out.println("Usage: java DijkstraRoutes <csv_file> [--limit N] [--precision N]");
            return;
        }
        try {
            Integer limit = null;
            int precision = 5;
            for (int i = 1; i < args.length; i++) {
                String option = args[i];
                if (!option.equals("--limit") && !option.equals("--precision"))
                    throw new IllegalArgumentException("Unknown option: " + option);
                if (++i >= args.length) throw new IllegalArgumentException("Missing value for " + option);
                int value = Integer.parseInt(args[i]);
                if (option.equals("--limit")) limit = value;
                else precision = value;
            }
            long started = System.nanoTime();
            BuildResult built = buildGraph(Path.of(args[0]), precision, limit);
            double buildSeconds = (System.nanoTime() - started) / 1e9;
            var graph = built.graph();
            long edges = graph.values().stream().mapToLong(Map::size).sum() / 2;
            System.out.printf(Locale.US, "Loaded %,d rows; %,d nodes; %,d undirected edges%n", built.rows(), graph.size(), edges);
            System.out.println("Skipped invalid/unsupported geometry rows: " + built.skipped());
            System.out.printf(Locale.US, "Graph build time: %.3f s%n", buildSeconds);
            List<Node> component = largestComponent(graph);
            System.out.printf(Locale.US, "Largest connected component: %,d nodes%n", component.size());
            if (component.size() < 2) {
                System.out.println("Not enough connected nodes to demonstrate a route.");
                return;
            }
            // Reproducible demo endpoints, not actual customer delivery stops.
            Node start = Collections.min(component), goal = Collections.max(component);
            started = System.nanoTime();
            RouteResult route = dijkstra(graph, start, goal);
            double runtime = (System.nanoTime() - started) / 1e9;
            System.out.println("Start (longitude, latitude): " + start);
            System.out.println("Goal  (longitude, latitude): " + goal);
            System.out.printf(Locale.US, "Shortest distance: %.3f km%n", route.distance() / 1000);
            System.out.printf(Locale.US, "Nodes in path: %,d; explored: %,d%n", route.path().size(), route.explored());
            System.out.printf(Locale.US, "Dijkstra runtime: %.6f s%n", runtime);
            System.out.println("First path coordinates: " + route.path().subList(0, Math.min(8, route.path().size())));
        } catch (IOException | IllegalArgumentException exception) {
            System.err.println("Error: " + exception.getMessage());
            System.exit(1);
        }
    }
}
