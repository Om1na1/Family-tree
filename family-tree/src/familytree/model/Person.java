package familytree.model;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Abstract base Person.
 */
public abstract class Person {
    private final String id;
    private String fullName;
    private final Gender gender;
    private final int birthYear;
    private Integer deathYear;

    // relationships (kept here for convenience; FamilyTree manages consistency)
    private final Set<String> parentIds = new LinkedHashSet<>(); // store IDs
    private final Set<String> childIds = new LinkedHashSet<>();
    private Marriage activeMarriage; // may be null
    private final List<Marriage> marriages = new ArrayList<>();

    protected Person(String id, String fullName, Gender gender, int birthYear, Integer deathYear) {
        validateName(fullName);
        validateYears(birthYear, deathYear);
        this.id = Objects.requireNonNull(id, "id cannot be null");
        this.fullName = fullName.trim();
        this.gender = Objects.requireNonNull(gender);
        this.birthYear = birthYear;
        this.deathYear = deathYear;
    }

    private void validateName(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name cannot be blank");
    }

    private void validateYears(int birthYear, Integer deathYear) {
        if (birthYear < 0) throw new IllegalArgumentException("Invalid birth year");
        if (deathYear != null && deathYear < birthYear) throw new IllegalArgumentException("Death year cannot be before birth year");
    }

    // Getters
    public String getId() { return id; }
    public String getFullName() { return fullName; }
    public Gender getGender() { return gender; }
    public int getBirthYear() { return birthYear; }
    public Optional<Integer> getDeathYear() { return Optional.ofNullable(deathYear); }

    // Controlled setters
    public void setFullName(String fullName) {
        validateName(fullName);
        this.fullName = fullName.trim();
    }
    public void setDeathYear(Integer deathYear) {
        if (deathYear != null && deathYear < birthYear) throw new IllegalArgumentException("Death year cannot be before birth year");
        this.deathYear = deathYear;
    }

    // Computed
    public boolean isAlive() { return deathYear == null; }
    public int ageIn(int year) {
        if (year < birthYear) throw new IllegalArgumentException("Year before birth");
        int end = (deathYear == null || year < deathYear) ? year : deathYear;
        return end - birthYear;
    }

    // Relationship accessors (package-private or public read-only)
    public Set<String> getParentIds() { return Collections.unmodifiableSet(parentIds); }
    public Set<String> getChildIds() { return Collections.unmodifiableSet(childIds); }
    public Optional<Marriage> getActiveMarriage() { return Optional.ofNullable(activeMarriage); }
    public List<Marriage> getMarriages() { return Collections.unmodifiableList(marriages); }

    // Relationship modifiers - CHANGED TO PUBLIC
    public void addParentId(String parentId) { parentIds.add(parentId); }
    public void removeParentId(String parentId) { parentIds.remove(parentId); }
    public void addChildId(String childId) { childIds.add(childId); }
    public void removeChildId(String childId) { childIds.remove(childId); }

    public void setActiveMarriage(Marriage marriage) {
        this.activeMarriage = marriage;
        if (marriage != null && !marriages.contains(marriage)) marriages.add(marriage);
    }
    public void endActiveMarriage(int divorceYear) {
        if (activeMarriage != null) {
            activeMarriage.setDivorceYear(divorceYear);
            activeMarriage = null;
        }
    }

    @Override
    public String toString() {
        return id + " | " + fullName + " | " + gender + " | b." + birthYear +
                (deathYear != null ? " d." + deathYear : "");
    }

    public String summaryLine() {
        String spouse = activeMarriage != null ? activeMarriage.getSpouseIdFor(id) : "none";
        return String.format("%s | %s | %s | b.%d | spouse=%s | children=%d",
                id, fullName, gender, birthYear, spouse, childIds.size());
    }
}