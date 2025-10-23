package familytree.traversal;

import java.util.*;
import java.util.function.Function;

/**
 * Breadth-first traversal (level-order).
 */
public class BFSTraversal implements TraversalStrategy {
    @Override
    public List<String> traverse(String rootId, int generations, Function<String, Set<String>> neighborProvider) {
        List<String> out = new ArrayList<>();
        out.add(rootId);
        Queue<String> q = new ArrayDeque<>();
        q.add(rootId);
        Set<String> visited = new HashSet<>();
        visited.add(rootId);
        int gen = 0;
        while (!q.isEmpty() && gen < generations) {
            int size = q.size();
            for (int i = 0; i < size; i++) {
                String cur = q.poll();
                Set<String> neigh = neighborProvider.apply(cur);
                if (neigh == null) continue;
                for (String n : neigh) {
                    if (visited.add(n)) {
                        out.add(n);
                        q.add(n);
                    }
                }
            }
            gen++;
        }
        return out;
    }
}
