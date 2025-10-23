package familytree.render;

import familytree.model.Person;
import java.util.*;
import java.util.function.Function;

/**
 * Indented tree renderer.
 */
public class IndentedRenderer implements Renderer {

    @Override
    public String renderAncestors(String rootId, Map<String, Person> persons, Function<String, Set<String>> parentProvider, int generations) {
        StringBuilder sb = new StringBuilder();
        renderAncestorsRec(rootId, persons, parentProvider, 0, generations, sb, new HashSet<>());
        return sb.toString();
    }

    private void renderAncestorsRec(String id, Map<String, Person> persons, Function<String, Set<String>> parentProvider,
                                    int depth, int maxGen, StringBuilder sb, Set<String> visited) {
        if (id == null) return;
        Person p = persons.get(id);
        indent(sb, depth);
        sb.append("- ").append(p == null ? id : p.getFullName() + " (" + id + ", b." + p.getBirthYear() + ")").append("\n");
        if (depth >= maxGen) return;
        Set<String> parents = parentProvider.apply(id);
        if (parents == null) return;
        for (String par : parents) {
            if (visited.add(par)) {
                renderAncestorsRec(par, persons, parentProvider, depth + 1, maxGen, sb, visited);
            }
        }
    }

    @Override
    public String renderDescendants(String rootId, Map<String, Person> persons, Function<String, Set<String>> childProvider, int generations) {
        StringBuilder sb = new StringBuilder();
        renderDescendantsRec(rootId, persons, childProvider, 0, generations, sb, new HashSet<>());
        return sb.toString();
    }

    private void renderDescendantsRec(String id, Map<String, Person> persons, Function<String, Set<String>> childProvider,
                                      int depth, int maxGen, StringBuilder sb, Set<String> visited) {
        if (id == null) return;
        Person p = persons.get(id);
        indent(sb, depth);
        sb.append("- ").append(p == null ? id : p.getFullName() + " (" + id + ", b." + p.getBirthYear() + ")").append("\n");
        if (depth >= maxGen) return;
        Set<String> children = childProvider.apply(id);
        if (children == null) return;
        for (String c : children) {
            if (visited.add(c)) {
                renderDescendantsRec(c, persons, childProvider, depth + 1, maxGen, sb, visited);
            }
        }
    }

    @Override
    public String renderOneLine(Person p) {
        return p.summaryLine();
    }

    private void indent(StringBuilder sb, int depth) {
        for (int i = 0; i < depth; i++) sb.append("  ");
    }
}
