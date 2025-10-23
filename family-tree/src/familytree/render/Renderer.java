package familytree.render;

import familytree.model.Person;

import java.util.Map;

/**
 * Renderer interface.
 */
public interface Renderer {
    String renderAncestors(String rootId, Map<String, Person> persons, java.util.function.Function<String, java.util.Set<String>> parentProvider, int generations);
    String renderDescendants(String rootId, Map<String, Person> persons, java.util.function.Function<String, java.util.Set<String>> childProvider, int generations);
    String renderOneLine(Person p);
}
