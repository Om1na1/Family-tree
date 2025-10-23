package familytree.traversal;

import familytree.model.Person;

import java.util.List;
import java.util.Set;

/**
 * Strategy interface for traversals (ancestors/descendants).
 */
public interface TraversalStrategy {
    /**
     * Return a list of person IDs in traversal order up to given generations.
     * For ancestors, the implementor should navigate using parents, for descendants use children.
     *
     * Implementations must accept a supplier function (in our FamilyTree we'll provide lambdas).
     */
    List<String> traverse(String rootId, int generations,
                          java.util.function.Function<String, Set<String>> neighborProvider);
}
