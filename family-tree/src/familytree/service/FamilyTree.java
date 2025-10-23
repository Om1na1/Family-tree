package familytree.service;

import familytree.composite.PersonNode;
import familytree.model.*;
import familytree.traversal.TraversalStrategy;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * FamilyTree manages persons and relationships in-memory.
 */
public final class FamilyTree {
    private final Map<String, Person> persons = new LinkedHashMap<>();
    private TraversalStrategy traversalStrategy; // pluggable
    // Renderer chosen by caller (not stored here)

    public FamilyTree(TraversalStrategy defaultTraversal) {
        this.traversalStrategy = Objects.requireNonNull(defaultTraversal);
    }

    public void setTraversalStrategy(TraversalStrategy strategy) {
        this.traversalStrategy = Objects.requireNonNull(strategy);
    }

    @SuppressWarnings("UnusedReturnValue")
    public Person addPerson(Person p) {
        if (persons.containsKey(p.getId())) throw new IllegalArgumentException("Duplicate id");
        persons.put(p.getId(), p);
        return p;
    }

    public Optional<Person> getPerson(String id) { return Optional.ofNullable(persons.get(id)); }

    public Map<String, Person> getPersons() { return Collections.unmodifiableMap(persons); }

    // link parent-child with validation
    public void addParentChild(String parentId, String childId) {
        Person parent = persons.get(parentId);
        Person child = persons.get(childId);
        if (parent == null || child == null) throw new IllegalArgumentException("Unknown id(s)");
        if (child.getParentIds().contains(parentId)) throw new IllegalArgumentException("Already linked");
        if (child.getParentIds().size() >= 2) throw new IllegalArgumentException("Child already has two parents");
        // Prevent cycles: parent cannot be descendant of child
        if (isDescendant(parentId, childId)) {
            throw new IllegalArgumentException("Cycle detected: would make ancestor a descendant");
        }
        // Add links both ways
        child.addParentId(parentId);
        parent.addChildId(childId);
    }

    public void marry(String aId, String bId, int year) {
        Person a = persons.get(aId);
        Person b = persons.get(bId);
        if (a == null || b == null) throw new IllegalArgumentException("Unknown id(s)");
        if (a.getActiveMarriage().isPresent()) throw new IllegalArgumentException(aId + " is already married");
        if (b.getActiveMarriage().isPresent()) throw new IllegalArgumentException(bId + " is already married");
        Marriage m = new Marriage(aId, bId, year);
        a.setActiveMarriage(m);
        b.setActiveMarriage(m);
    }

    public void divorce(String aId, int divorceYear) {
        Person a = persons.get(aId);
        if (a == null) throw new IllegalArgumentException("Unknown id");
        if (a.getActiveMarriage().isEmpty()) throw new IllegalArgumentException("Not married");
        Marriage m = a.getActiveMarriage().get();
        String other = m.getSpouseIdFor(aId);
        // end for both
        a.endActiveMarriage(divorceYear);
        Person otherP = persons.get(other);
        if (otherP != null) otherP.endActiveMarriage(divorceYear);
    }

    // Queries
    @SuppressWarnings("unused")
    public List<String> ancestorsOf(String id, int generations) {
        if (!persons.containsKey(id)) throw new IllegalArgumentException("Unknown id");
        return traversalStrategy.traverse(id, generations, (String pid) -> persons.get(pid).getParentIds());
    }

    @SuppressWarnings("unused")
    public List<String> descendantsOf(String id, int generations) {
        if (!persons.containsKey(id)) throw new IllegalArgumentException("Unknown id");
        return traversalStrategy.traverse(id, generations, (String pid) -> persons.get(pid).getChildIds());
    }

    public List<Person> siblingsOf(String id) {
        Person p = persons.get(id);
        if (p == null) throw new IllegalArgumentException("Unknown id");
        Set<String> parents = p.getParentIds();
        if (parents.isEmpty()) return Collections.emptyList();
        Set<String> sibIds = new LinkedHashSet<>();
        for (String par : parents) {
            Person parent = persons.get(par);
            if (parent == null) continue;
            for (String childId : parent.getChildIds()) {
                if (!childId.equals(id)) sibIds.add(childId);
            }
        }
        return sibIds.stream().map(persons::get).filter(Objects::nonNull).collect(Collectors.toList());
    }

    @SuppressWarnings("unused")
    public List<Person> childrenOf(String id) {
        Person p = persons.get(id);
        if (p == null) throw new IllegalArgumentException("Unknown id");
        return p.getChildIds().stream().map(persons::get).filter(Objects::nonNull).collect(Collectors.toList());
    }

    @SuppressWarnings("unused")
    public Optional<Person> spouseOf(String id) {
        Person p = persons.get(id);
        if (p == null) throw new IllegalArgumentException("Unknown id");
        return p.getActiveMarriage().map(m -> persons.get(m.getSpouseIdFor(id)));
    }

    // helpers
    private boolean isDescendant(String candidateAncestorId, String candidateDescendantId) {
        // Is candidateAncestor a descendant of candidateDescendant? i.e., reachable downwards from child -> children chain.
        Queue<String> q = new ArrayDeque<>();
        q.add(candidateDescendantId);
        Set<String> visited = new HashSet<>();
        visited.add(candidateDescendantId);
        while (!q.isEmpty()) {
            String cur = q.poll();
            Person p = persons.get(cur);
            if (p == null) continue;
            for (String childId : p.getChildIds()) {
                if (childId.equals(candidateAncestorId)) return true;
                if (visited.add(childId)) q.add(childId);
            }
        }
        return false;
    }

    // Composite building: build PersonNode subtree (descendants)
    @SuppressWarnings("unused")
    public PersonNode buildPersonNode(String rootId, int depth) {
        Person root = persons.get(rootId);
        if (root == null) throw new IllegalArgumentException("Unknown id");
        PersonNode node = new PersonNode(root);
        if (depth <= 0) return node;
        for (String childId : root.getChildIds()) {
            node.addChild(buildPersonNode(childId, depth - 1));
        }
        return node;
    }
}