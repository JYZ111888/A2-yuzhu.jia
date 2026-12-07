/**
 * Visitor represents a guest who queues for and takes part in attractions.
 *
 * <p>Part 1: people modelling. A visitor has a numeric ID, a name, an age and
 * an extra role-specific field (ticket type). The class implements
 * {@link Comparable} so that visitors can be ordered by age directly, and it
 * overrides {@link #equals(Object)} and {@link #hashCode()} so that two objects
 * referring to the same person are recognised as the same visitor (used by the
 * history check in Part 4 and the distinct-visitor set in Part 6).</p>
 *
 * @author Yuzhu Jia (25258800)
 */
public class Visitor implements Comparable<Visitor> {

    /** Numeric-only identifier. Two visitors with the same ID are the same person. */
    private final String visitorId;
    private final String name;
    private final int age;
    /** Ticket type: General / FastPass / Child / Senior. */
    private final String ticketType;

    /**
     * Full constructor.
     *
     * @param visitorId  numeric-only ID
     * @param name       visitor name
     * @param age        visitor age
     * @param ticketType ticket type
     */
    public Visitor(String visitorId, String name, int age, String ticketType) {
        this.visitorId = validateNumericId(visitorId);
        this.name = name;
        this.age = validateAge(age);
        this.ticketType = ticketType;
    }

    /**
     * Convenience constructor defaulting the ticket type to "General".
     *
     * @param visitorId numeric-only ID
     * @param name      visitor name
     * @param age       visitor age
     */
    public Visitor(String visitorId, String name, int age) {
        this(visitorId, name, age, "General");
    }

    /**
     * Orders visitors by age (natural ordering used by Part 1 and Part 4).
     *
     * @param other the visitor to compare against
     * @return negative / zero / positive as in {@link Comparable}
     */
    @Override
    public int compareTo(Visitor other) {
        return Integer.compare(this.age, other.age);
    }

    /**
     * Two visitors are equal when they share the same ID, because the ID
     * uniquely identifies one person.
     *
     * @param o object to compare
     * @return true if the same person
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Visitor)) {
            return false;
        }
        Visitor other = (Visitor) o;
        return this.visitorId.equals(other.visitorId);
    }

    /**
     * Hash code must be consistent with {@link #equals(Object)}.
     *
     * @return hash code built from the visitor ID
     */
    @Override
    public int hashCode() {
        return visitorId.hashCode();
    }

    private String validateNumericId(String id) {
        if (id == null || id.trim().isEmpty() || !id.trim().matches("\\d+")) {
            throw new IllegalArgumentException("Visitor ID must contain digits only.");
        }
        return id.trim();
    }

    private int validateAge(int age) {
        if (age < 0 || age > 120) {
            throw new IllegalArgumentException("Visitor age must be between 0 and 120.");
        }
        return age;
    }

    public String getVisitorId() {
        return visitorId;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getTicketType() {
        return ticketType;
    }

    /**
     * @return a readable one-line description used by console output
     */
    @Override
    public String toString() {
        return "Visitor{id=" + visitorId + ", name='" + name + "', age=" + age
                + ", ticketType='" + ticketType + "'}";
    }
}
