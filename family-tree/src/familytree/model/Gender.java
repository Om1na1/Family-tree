package familytree.model;

public enum Gender {
    MALE, FEMALE, OTHER;

    public static Gender fromString(String s) {
        return Gender.valueOf(s.trim().toUpperCase());
    }
}
