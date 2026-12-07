import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;

/**
 * Attraction is the abstract base class shared by rides and shows.
 *
 * <p>Part 2: all attractions share the same core state and behaviour - an
 * identifier, a name, a waiting line, a served-visitor history, an operator,
 * a batch size per cycle and a cycle counter. This shared machinery lives here
 * so it is written once. The concrete rule for whether a cycle may run differs
 * per kind and is supplied by subclasses through {@link #canRunCycle()}.</p>
 *
 * <p>Part 3: the waiting line uses an {@link ArrayDeque} because visitors are
 * served strictly in arrival order (FIFO) and there is no fixed cap on the
 * queue size. Part 4: the served history uses an {@link ArrayList} because it
 * grows without a fixed size, we need to traverse and re-order it, and the same
 * visitor may legitimately be served on several cycles - so each visit is kept
 * as its own entry and membership is checked with {@code contains}.</p>
 *
 * @author Yuzhu Jia (25258800)
 */
public abstract class Attraction {

    private final String attractionId;
    private final String name;
    /** Maximum visitors admitted per cycle. */
    private final int capacityPerCycle;

    /** Part 3: FIFO waiting line, arrival order preserved. */
    private final Deque<Visitor> waitingLine = new ArrayDeque<>();

    /**
     * Part 4: ordered list of served visitors. The same visitor may appear more
     * than once here, because a guest can ride the same attraction on several
     * cycles - each ride is a separate "seat served" (see Part 6).
     */
    private final List<Visitor> servedHistory = new ArrayList<>();

    /** Operator currently assigned; null means no operator. */
    private Staff operator;

    /** Number of cycles this attraction has run today. */
    private int cycleCount;

    /** Inspection state shared by rides (shows are not inspectable). */
    private boolean closedForInspection;
    private String lastInspectionOutcome;

    /**
     * @param attractionId     unique identifier
     * @param name             attraction name
     * @param capacityPerCycle visitors admitted per cycle
     */
    public Attraction(String attractionId, String name, int capacityPerCycle) {
        this.attractionId = attractionId;
        this.name = name;
        this.capacityPerCycle = capacityPerCycle;
        this.cycleCount = 0;
        this.closedForInspection = false;
    }

    // ------------------------------------------------------------------
    // Part 2: operator assignment
    // ------------------------------------------------------------------

    /**
     * Assign an operator to this attraction.
     *
     * @param staff staff member to operate
     */
    public void assignOperator(Staff staff) {
        this.operator = staff;
        System.out.println("[Operator] " + staff.getName() + " is now operating "
                + name + " (" + attractionId + ").");
    }

    /** Remove the current operator. */
    public void removeOperator() {
        if (operator != null) {
            System.out.println("[Operator] " + operator.getName() + " has left " + name + ".");
            this.operator = null;
        } else {
            System.out.println("[Operator] " + name + " has no operator to remove.");
        }
    }

    // ------------------------------------------------------------------
    // Part 3: waiting line (FIFO)
    // ------------------------------------------------------------------

    /**
     * Add a visitor to the back of the waiting line.
     *
     * @param visitor visitor joining the line
     */
    public void joinLine(Visitor visitor) {
        if (visitor == null) {
            System.out.println("[Queue] Cannot add a null visitor.");
            return;
        }
        waitingLine.offer(visitor);
        System.out.println("[Queue] " + visitor.getName() + " joined the line for "
                + name + ". Queue size: " + waitingLine.size() + ".");
    }

    /**
     * Remove and return the next visitor at the front of the line.
     *
     * @return the next visitor, or null if the line is empty
     */
    public Visitor pollNextVisitor() {
        Visitor next = waitingLine.poll();
        if (next == null) {
            System.out.println("[Queue] " + name + " has no one waiting to serve.");
        } else {
            System.out.println("[Queue] " + next.getName() + " moves to the front for " + name + ".");
        }
        return next;
    }

    /** Print all waiting visitors in arrival order. */
    public void displayWaitingLine() {
        System.out.println("[Queue] Waiting line for " + name + " (" + attractionId
                + "), size=" + waitingLine.size() + ":");
        if (waitingLine.isEmpty()) {
            System.out.println("    (empty)");
            return;
        }
        int index = 1;
        for (Visitor v : waitingLine) {
            System.out.println("    " + index++ + ". " + v);
        }
    }

    // ------------------------------------------------------------------
    // Part 4: visit history
    // ------------------------------------------------------------------

    /**
     * Record a visitor in the served history. A visitor who is served more than
     * once is recorded once per visit: the history keeps every ride, and
     * {@link #seatsServed()} counts each of them.
     *
     * @param visitor served visitor
     */
    public void recordServed(Visitor visitor) {
        if (visitor == null) {
            return;
        }
        boolean repeat = servedHistory.contains(visitor);
        servedHistory.add(visitor);
        System.out.println("[History] Recorded " + visitor.getName() + " for " + name
                + (repeat ? " (repeat visit)" : "")
                + ". Total served: " + servedHistory.size() + ".");
    }

    /**
     * Check whether a visitor already appears in the history.
     *
     * @param visitor visitor to look for
     * @return true if already served
     */
    public boolean hasServed(Visitor visitor) {
        return visitor != null && servedHistory.contains(visitor);
    }

    /**
     * @return number of visitors in the history
     */
    public int historySize() {
        return servedHistory.size();
    }

    /** Print the history in the order visitors were served. */
    public void displayHistory() {
        System.out.println("[History] Served history for " + name + " (" + attractionId
                + "), size=" + servedHistory.size() + ":");
        if (servedHistory.isEmpty()) {
            System.out.println("    (empty)");
            return;
        }
        int index = 1;
        for (Visitor v : servedHistory) {
            System.out.println("    " + index++ + ". " + v);
        }
    }

    /** Print the history sorted by visitor age (natural Comparable order). */
    public void displayHistoryByAge() {
        List<Visitor> sorted = new ArrayList<>(servedHistory);
        sorted.sort(Comparator.naturalOrder()); // uses Visitor.compareTo (age)
        System.out.println("[History] " + name + " history ordered by AGE:");
        printList(sorted);
    }

    /**
     * Print the history ordered by name first, then by age for visitors with
     * the same name. This second comparator is independent of the age-only
     * natural ordering.
     */
    public void displayHistoryByNameThenAge() {
        List<Visitor> sorted = new ArrayList<>(servedHistory);
        sorted.sort(Comparator.comparing(Visitor::getName)
                .thenComparingInt(Visitor::getAge));
        System.out.println("[History] " + name + " history ordered by NAME then AGE:");
        printList(sorted);
    }

    private void printList(List<Visitor> list) {
        if (list.isEmpty()) {
            System.out.println("    (empty)");
            return;
        }
        int index = 1;
        for (Visitor v : list) {
            System.out.println("    " + index++ + ". " + v);
        }
    }

    // ------------------------------------------------------------------
    // Part 5: operating a cycle (template method)
    // ------------------------------------------------------------------

    /**
     * Run one cycle if the concrete attraction allows it. Shared machinery:
     * take up to capacity visitors from the front of the line, move them into
     * the history, increment the cycle counter.
     */
    public final void runCycle() {
        if (operator == null) {
            System.out.println("[Cycle] " + name + " cannot run: no operator assigned.");
            return;
        }
        if (closedForInspection) {
            System.out.println("[Cycle] " + name + " cannot run: closed for inspection.");
            return;
        }
        if (!canRunCycle()) {
            System.out.println("[Cycle] " + name + " cannot run: " + refusalReason());
            return;
        }

        System.out.println("[Cycle] ----- " + name + " starts a new cycle -----");
        int servedThisCycle = 0;
        for (int i = 0; i < capacityPerCycle; i++) {
            Visitor v = waitingLine.poll();
            if (v == null) {
                break;
            }
            recordServed(v);
            servedThisCycle++;
        }
        cycleCount++;
        System.out.println("[Cycle] " + name + " completed cycle #" + cycleCount
                + ", served " + servedThisCycle + " visitor(s).");
    }

    /**
     * Concrete rule supplied by each kind of attraction.
     *
     * @return true if a cycle is allowed to run
     */
    protected abstract boolean canRunCycle();

    /**
     * Human-readable reason used when the cycle is refused.
     *
     * @return reason string
     */
    protected abstract String refusalReason();

    // ------------------------------------------------------------------
    // Inspection helpers (rides only; shows inherit but are not inspected)
    // ------------------------------------------------------------------

    /** Mark the attraction closed during an inspection. */
    public void closeForInspection() {
        this.closedForInspection = true;
        System.out.println("[Inspect] " + name + " is CLOSED during inspection.");
    }

    /** Reopen after inspection. */
    public void reopenAfterInspection() {
        this.closedForInspection = false;
        System.out.println("[Inspect] " + name + " is OPEN again.");
    }

    /**
     * Record inspection outcome (rides).
     *
     * @param inspector staff member
     * @param outcome   outcome string
     */
    public void recordInspection(Staff inspector, String outcome) {
        this.lastInspectionOutcome = outcome;
        System.out.println("[Inspect] Recorded outcome for ride " + name + ": "
                + outcome + " by " + inspector.getName() + ".");
    }

    public boolean isClosedForInspection() {
        return closedForInspection;
    }

    // ------------------------------------------------------------------
    // Getters
    // ------------------------------------------------------------------

    public String getAttractionId() {
        return attractionId;
    }

    public String getName() {
        return name;
    }

    public int getCapacityPerCycle() {
        return capacityPerCycle;
    }

    public Staff getOperator() {
        return operator;
    }

    public int getCycleCount() {
        return cycleCount;
    }

    public Deque<Visitor> getWaitingLine() {
        return waitingLine;
    }

    public List<Visitor> getServedHistory() {
        return servedHistory;
    }

    public String getLastInspectionOutcome() {
        return lastInspectionOutcome;
    }

    /**
     * @return number of seats served so far (history size; repeats count again)
     */
    public int seatsServed() {
        return servedHistory.size();
    }

    /**
     * @return a readable summary line
     */
    @Override
    public String toString() {
        return getClass().getSimpleName() + "{id=" + attractionId + ", name='" + name
                + "', capacity=" + capacityPerCycle + ", queue=" + waitingLine.size()
                + ", served=" + servedHistory.size() + ", cycles=" + cycleCount + "}";
    }
}
