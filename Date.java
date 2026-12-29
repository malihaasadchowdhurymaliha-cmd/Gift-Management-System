import java.time.LocalDate;
import java.io.Serializable;

public record Date(int day, int month, int year) implements Serializable {
    public Date {
        LocalDate.of(year, month, day); // Reject impossible dates.
    }
    public LocalDate toLocalDate() { return LocalDate.of(year, month, day); }
    public String toString() { return toLocalDate().toString(); }
}
