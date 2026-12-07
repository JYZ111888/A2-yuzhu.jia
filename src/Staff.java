/**
 * Staff represents a park employee who operates an attraction or performs an
 * inspection on something that can be inspected (ride / toilet / facility).
 *
 * <p>Part 1: people modelling. A staff member has a numeric ID, a name, an age
 * and an extra role-specific field (job title). Fields are private so an object
 * can never be placed into an invalid state from outside; access goes through
 * controlled getters.</p>
 *
 * @author Yuzhu Jia (25258800)
 */
public class Staff {

    /** Numeric-only identifier, e.g. "1001". */
    private final String staffId;
    private final String name;
    private final int age;
    /** Role-specific extra information: ride operator / show host / technician... */
    private String jobTitle;

    /**
     * Full constructor.
     *
     * @param staffId  numeric-only ID
     * @param name     staff name
     * @param age      staff age
     * @param jobTitle job title / role in the park
     */
    public Staff(String staffId, String name, int age, String jobTitle) {
        this.staffId = validateNumericId(staffId);
        this.name = name;
        this.age = validateAge(age);
        this.jobTitle = jobTitle;
    }

    /**
     * Convenience constructor that defaults the job title to "Attendant".
     *
     * @param staffId numeric-only ID
     * @param name    staff name
     * @param age     staff age
     */
    public Staff(String staffId, String name, int age) {
        this(staffId, name, age, "Attendant");
    }

    /**
     * Asks this staff member to carry out an inspection on any inspectable
     * object. The inspection contract is shared between unrelated types
     * (ride and toilet), which is why it is expressed through the
     * {@link Inspectable} interface rather than a common superclass.
     *
     * @param target the object to inspect
     */
    public void performInspection(Inspectable target) {
        if (target == null) {
            System.out.println("[Inspect] No inspectable object was provided.");
            return;
        }
        System.out.println("[Inspect] " + this.name + " starts inspecting "
                + target.getInspectableName() + "...");
        target.closeForInspection();
        // The inspection itself is represented as a simple, deterministic
        // check: record the outcome against the target.
        String outcome = "Passed";
        target.recordInspection(this, outcome);
        target.reopenAfterInspection();
        System.out.println("[Inspect] " + this.name + " finished inspection of "
                + target.getInspectableName() + " -> outcome: " + outcome + ".");
    }

    /**
     * Validates that an ID contains digits only.
     *
     * @param id candidate ID
     * @return the trimmed ID
     * @throws IllegalArgumentException if the ID is empty or non-numeric
     */
    private String validateNumericId(String id) {
        if (id == null || id.trim().isEmpty() || !id.trim().matches("\\d+")) {
            throw new IllegalArgumentException("Staff ID must contain digits only.");
        }
        return id.trim();
    }

    /**
     * Validates a plausible age.
     *
     * @param age candidate age
     * @return the age
     */
    private int validateAge(int age) {
        if (age < 15 || age > 90) {
            throw new IllegalArgumentException("Staff age must be between 15 and 90.");
        }
        return age;
    }

    public String getStaffId() {
        return staffId;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }

    /**
     * @return a readable one-line description used by console output
     */
    @Override
    public String toString() {
        return "Staff{id=" + staffId + ", name='" + name + "', age=" + age
                + ", jobTitle='" + jobTitle + "'}";
    }
}
