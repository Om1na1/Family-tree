package familytree.render;

import familytree.model.Person;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class LineRenderer implements Renderer {

    @Override
    public String renderAncestors(String rootId, Map<String, Person> persons, Function<String, Set<String>> parentProvider, int generations) {
        List<String> ids = new ArrayList<>();
        ids.add(rootId);
        gatherAncestors(rootId, parentProvider, generations, ids, new HashSet<>());
        return ids.stream().map(id -> {
            Person p = persons.get(id);
            return p == null ? id : p.getFullName() + " (" + id + ")";
        }).collect(Collectors.joining(" -> "));
    }

    private void gatherAncestors(String id, Function<String, Set<String>> parentProvider, int generations, List<String> out, Set<String> visited) {
        if (generations == 0) return;
        Set<String> parents = parentProvider.apply(id);
        if (parents == null) return;
        for (String p : parents) {
            if (visited.add(p)) {
                out.add(p);
                gatherAncestors(p, parentProvider, generations - 1, out, visited);
            }
        }
    }

    @Override
    public String renderDescendants(String rootId, Map<String, Person> persons, Function<String, Set<String>> childProvider, int generations) {
        List<String> ids = new ArrayList<>();
        ids.add(rootId);
        gatherDesc(rootId, childProvider, generations, ids, new HashSet<>());
        return ids.stream().map(id -> {
            Person p = persons.get(id);
            return p == null ? id : p.getFullName() + " (" + id + ")";
        }).collect(Collectors.joining(" -> "));
    }

    private void gatherDesc(String id, Function<String, Set<String>> childProvider, int generations, List<String> out, Set<String> visited) {
        if (generations == 0) return;
        Set<String> children = childProvider.apply(id);
        if (children == null) return;
        for (String c : children) {
            if (visited.add(c)) {
                out.add(c);
                gatherDesc(c, childProvider, generations - 1, out, visited);
            }
        }
    }

    @Override
    public String renderOneLine(Person p) {
        return p.summaryLine();
    }
}
