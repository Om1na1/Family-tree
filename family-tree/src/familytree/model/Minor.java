package familytree.model;

public class Minor extends Person {
    private String guardianId; // optional simple example

    public Minor(String id, String fullName, Gender gender, int birthYear, Integer deathYear) {
        super(id, fullName, gender, birthYear, deathYear);
    }

    public void setGuardianId(String guardianId) {
        this.guardianId = guardianId;
    }

    public String getGuardianId() { return guardianId; }
}
