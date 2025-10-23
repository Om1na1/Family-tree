package familytree.traversal;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Depth-first traversal that collects nodes by generation depth.
 */
public class DFSTraversal implements TraversalStrategy {

    @Override
    public List<String> traverse(String rootId, int generations, Function<String, Set<String>> neighborProvider) {
        List<String> out = new ArrayList<>();
        // We include root (generation 0)
        out.add(rootId);
        dfs(rootId, 0, generations, neighborProvider, out, new HashSet<>());
        return out;
    }

    private void dfs(String current, int gen, int maxGen, Function<String, Set<String>> neighborProvider,
                     List<String> out, Set<String> visited) {
        if (gen >= maxGen) return;
        Set<String> neighbors = neighborProvider.apply(current);
        if (neighbors == null || neighbors.isEmpty()) return;
        for (String n : neighbors) {
            if (visited.add(n)) {
                out.add(n);
                dfs(n, gen + 1, maxGen, neighborProvider, out, visited);
            }
        }
    }
}
