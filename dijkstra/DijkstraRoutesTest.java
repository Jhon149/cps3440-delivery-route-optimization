import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/** Run with java DijkstraRoutesTest; checks do not require -ea or external libraries. */
public class DijkstraRoutesTest {
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
    public static void main(String[] args) throws Exception {
        var a = new DijkstraRoutes.Node(0, 0);
        var b = new DijkstraRoutes.Node(1, 0);
        var c = new DijkstraRoutes.Node(2, 0);
        Map<DijkstraRoutes.Node, Map<DijkstraRoutes.Node, Double>> graph = Map.of(
                a, Map.of(b, 2.0, c, 10.0), b, Map.of(a, 2.0, c, 3.0), c, Map.of(a, 10.0, b, 3.0));
        var result = DijkstraRoutes.dijkstra(graph, a, c);
        check(result.distance() == 5 && result.path().equals(List.of(a, b, c)), "Shortest path");
        check(DijkstraRoutes.dijkstra(graph, a, a).path().equals(List.of(a)), "Same endpoint");
        check(DijkstraRoutes.dijkstra(Map.of(a, Map.of(), c, Map.of()), a, c).path().isEmpty(), "Disconnected");
        check(Double.isInfinite(DijkstraRoutes.dijkstra(graph, a, new DijkstraRoutes.Node(9, 9)).distance()), "Missing endpoint");
        check(DijkstraRoutes.largestComponent(graph).size() == 3, "Connected component");
        check(Math.abs(DijkstraRoutes.haversineM(a, b) - 111194.9266) < 0.01, "Haversine meters");
        String csv = "\uFEFFthe_geom,note\r\n"
                + "\"MULTILINESTRING ((0 0, 1 0), (1 0, 2 0))\",\"comma, quote \"\"ok\"\"\nnext line\"\r\n"
                + "\"LINESTRING (0 0, 1 0)\",duplicate\r\n"
                + "bad,invalid\r\n";
        Path temporary = Files.createTempFile("dijkstra-test-", ".csv");
        try {
            Files.writeString(temporary, csv, StandardCharsets.UTF_8);
            var built = DijkstraRoutes.buildGraph(temporary, 5, null);
            check(built.rows() == 2 && built.skipped() == 1, "CSV row accounting");
            check(built.graph().size() == 3 && built.graph().get(a).size() == 1, "Multiline and duplicate edges");
            check(built.graph().get(b).containsKey(a), "Undirected edge");
            check(DijkstraRoutes.buildGraph(temporary, 5, 1).rows() == 1, "Row limit");
            check(DijkstraRoutes.buildGraph(temporary, 5, 0).graph().isEmpty(), "Zero limit");
            Files.writeString(temporary, "wrong_header\nvalue\n");
            boolean rejected = false;
            try { DijkstraRoutes.buildGraph(temporary, 5, null); }
            catch (IOException expected) { rejected = true; }
            check(rejected, "Missing geometry header");
        } finally { Files.deleteIfExists(temporary); }
        check(DijkstraRoutes.parseLines("LINESTRING Z (0 0 5, 1 0 8)", 5).get(0).size() == 2, "Z geometry");
        check(DijkstraRoutes.parseLines("LINESTRING EMPTY", 5).isEmpty(), "Empty geometry");
        System.out.println("All Java checks passed.");
    }
}
