package familytree.composite;

import familytree.model.Person;

import java.util.ArrayList;
import java.util.List;

/**
 * Composite node representing a person and children nodes.
 * This is the Composite pattern entry point.
 */
public class PersonNode {
    private final Person person;
    private final List<PersonNode> children = new ArrayList<>();

    public PersonNode(Person person) {
        this.person = person;
    }

    public Person getPerson() { return person; }

    public List<PersonNode> getChildren() { return children; }

    public void addChild(PersonNode child) { children.add(child); }
    public void removeChild(PersonNode child) { children.remove(child); }
}
