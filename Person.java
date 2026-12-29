import java.io.Serializable;

// A Java record supplies private final fields and accessors.
public record Person(int personId, String fullName, String phone,
                     String email, String relationship) implements Serializable {
    public int getId() { return personId; }
    public String getFullName() { return fullName; }
    public String toString() { return fullName + " (#" + personId + ")"; }
}
