/**
 * Inspectable is a reusable contract shared by otherwise unrelated types.
 *
 * <p>Part 2: a ride and a toilet have no common ancestor, yet both must be
 * inspected. Java expresses this through an interface: every inspectable thing
 * can report its name, record an inspection outcome, be closed while the
 * inspection is underway, and be reopened afterwards. Attraction-specific
 * behaviour (queue, cycles, operator) does NOT belong in this contract, because
 * a toilet has none of those.</p>
 *
 * @author Yuzhu Jia (25258800)
 */
public interface Inspectable {

    /**
     * @return a human-readable name of the inspectable item
     */
    String getInspectableName();

    /**
     * Record the result of an inspection carried out by a staff member.
     *
     * @param inspector staff member who performed the inspection
     * @param outcome   inspection outcome (e.g. "Passed" / "Failed")
     */
    void recordInspection(Staff inspector, String outcome);

    /**
     * Close the item while an inspection is underway so it cannot be used.
     */
    void closeForInspection();

    /**
     * Reopen the item once the inspection has finished.
     */
    void reopenAfterInspection();

    /**
     * @return true if the item is currently closed for inspection
     */
    boolean isClosedForInspection();
}
