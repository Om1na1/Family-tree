package familytree.factory;

import familytree.model.*;

public final class PersonFactory {

    private PersonFactory() {}

    public static Person create(String fullName, Gender gender, int birthYear, Integer deathYear) {
        String id = IdGenerator.nextId();
        int age = 0; // not used
        // decide subclass: minor/adult threshold 18 at current year = birthYear-based decision impossible deterministically
        // We'll pick Minor if birthYear > currentYear - 18. We avoid external time; use 2025 as deterministic current year (or could use java.time).
        int currentYear = java.time.Year.now().getValue();
        int ageNow = currentYear - birthYear;
        if (ageNow < 18) {
            return new Minor(id, fullName, gender, birthYear, deathYear);
        } else {
            return new Adult(id, fullName, gender, birthYear, deathYear);
        }
    }
}
