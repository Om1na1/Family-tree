package familytree.model;

public class Adult extends Person {
    public Adult(String id, String fullName, Gender gender, int birthYear, Integer deathYear) {
        super(id, fullName, gender, birthYear, deathYear);
    }
    // Additional adult-specific rules could go here
}
