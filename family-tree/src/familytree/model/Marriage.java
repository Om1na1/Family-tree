package familytree.model;

import java.util.Objects;

/**
 * Simple record for a marriage between two person IDs.
 */
public class Marriage {
    private final String spouseA;
    private final String spouseB;
    private final int yearMarried;
    private Integer divorceYear; // nullable

    public Marriage(String a, String b, int yearMarried) {
        this.spouseA = Objects.requireNonNull(a);
        this.spouseB = Objects.requireNonNull(b);
        this.yearMarried = yearMarried;
    }

    public String getSpouseA() { return spouseA; }
    public String getSpouseB() { return spouseB; }
    public int getYearMarried() { return yearMarried; }
    public Integer getDivorceYear() { return divorceYear; }
    public void setDivorceYear(int year) { this.divorceYear = year; }

    public String getSpouseIdFor(String id) {
        if (id.equals(spouseA)) return spouseB;
        if (id.equals(spouseB)) return spouseA;
        throw new IllegalArgumentException("Not part of this marriage");
    }

    public boolean involves(String id) { return spouseA.equals(id) || spouseB.equals(id); }
}
