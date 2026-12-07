import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

/**
 * AssignmentTwo is the entry point of the theme park attraction and visitor
 * management system.
 *
 * <p>The program is fully menu-driven and interactive. Each main option opens a
 * sub-menu in which the user themselves creates staff / visitors / attractions,
 * adds visitors to queues, runs cycles, inspects attractions, saves/restores
 * data and runs attractions concurrently. Nothing about the people or queues is
 * hard-coded for the demos: every printed result comes from calling the real
 * methods on objects created through the user's own input.</p>
 *
 * <p>Student: Yuzhu Jia, ID 25258800. Unit: PROG2004 Object Oriented
 * Programming, Assessment 2.</p>
 *
 * @author Yuzhu Jia (25258800)
 */
public class AssignmentTwo {

    private static final Scanner SCANNER = new Scanner(System.in);
    private static final String BACKUP_FILE = "data/park_backup.csv";

    /** Interactive working state, shared across the Part 6 / 7 / 8 sub-menus. */
    private static final ThemePark PARK = new ThemePark("Sunnyvale Park");
    private static final List<Staff> STAFF_LIST = new ArrayList<>();
    private static final List<Visitor> VISITOR_LIST = new ArrayList<>();

    public static void main(String[] args) {
        System.out.println("====================================================");
        System.out.println("  PROG2004 Assessment 2 - Theme Park Management");
        System.out.println("  Student: Yuzhu Jia (25258800)");
        System.out.println("====================================================");

        boolean running = true;
        while (running) {
            printMainMenu();
            String choice = readLine();
            switch (choice) {
                case "1":
                    part1People();
                    break;
                case "2":
                    part2Attractions();
                    break;
                case "3":
                    part3WaitingLine();
                    break;
                case "4":
                    part4VisitHistory();
                    break;
                case "5":
                    part5OperatingAttraction();
                    break;
                case "6":
                    part6ManagingPark();
                    break;
                case "7":
                    part7BackupRestore();
                    break;
                case "8":
                    part8ConcurrentRunning();
                    break;
                case "0":
                    running = false;
                    System.out.println("Goodbye.");
                    break;
                default:
                    System.out.println("Unknown option, please try again.");
            }
        }
        SCANNER.close();
    }

    // ------------------------------------------------------------------
    // Main menu & shared input helpers
    // ------------------------------------------------------------------

    private static void printMainMenu() {
        System.out.println();
        System.out.println("---------------- MAIN MENU ----------------");
        System.out.println("1. Part 1 - Staff & Visitors (create / list / sort)");
        System.out.println("2. Part 2 - Attractions, Shows & Inspections");
        System.out.println("3. Part 3 - Waiting line (add / serve / display)");
        System.out.println("4. Part 4 - Visit history & ordering");
        System.out.println("5. Part 5 - Operating an attraction (cycles)");
        System.out.println("6. Part 6 - Managing the whole park");
        System.out.println("7. Part 7 - Backup & restore park data");
        System.out.println("8. Part 8 - Run attractions concurrently");
        System.out.println("0. Exit");
        System.out.println("-------------------------------------------");
        System.out.print("Please choose an option: ");
    }

    private static String readLine() {
        return SCANNER.nextLine().trim();
    }

    /** Read an integer with a friendly re-prompt on invalid input. */
    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = readLine();
            try {
                return Integer.parseInt(raw);
            } catch (NumberFormatException e) {
                System.out.println("  Please enter a whole number.");
            }
        }
    }

    /** Read a non-empty string; returns null if the user leaves it blank. */
    private static String readRequired(String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = readLine();
            if (!raw.isEmpty()) {
                return raw;
            }
            System.out.println("  This cannot be blank.");
        }
    }

    /** Read an optional string, returning a default when blank. */
    private static String readOptional(String prompt, String defaultValue) {
        System.out.print(prompt);
        String raw = readLine();
        return raw.isEmpty() ? defaultValue : raw;
    }

    // ------------------------------------------------------------------
    // Part 1 - Modelling the park's people
    // ------------------------------------------------------------------

    private static void part1People() {
        sectionHeader("Part 1 - Staff & Visitors (interactive)");
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("--- People menu ---");
            System.out.println("1. Add a staff member");
            System.out.println("2. Add a visitor");
            System.out.println("3. List all staff");
            System.out.println("4. List visitors (in entry order)");
            System.out.println("5. List visitors sorted by age");
            System.out.println("6. Check whether two visitor IDs are the same person");
            System.out.println("0. Back to main menu");
            System.out.print("Choose: ");
            switch (readLine()) {
                case "1":
                    addStaff();
                    break;
                case "2":
                    addVisitor();
                    break;
                case "3":
                    listStaff();
                    break;
                case "4":
                    listVisitors(false);
                    break;
                case "5":
                    listVisitors(true);
                    break;
                case "6":
                    checkSameVisitor();
                    break;
                case "0":
                    back = true;
                    break;
                default:
                    System.out.println("Unknown option.");
            }
        }
    }

    private static void addStaff() {
        String id = readRequired("Staff ID (digits only): ");
        String name = readRequired("Staff name: ");
        int age = readInt("Staff age: ");
        String title = readOptional("Job title (Enter for 'Attendant'): ", "Attendant");
        try {
            Staff staff = new Staff(id, name, age, title);
            STAFF_LIST.add(staff);
            System.out.println("  Added: " + staff);
        } catch (IllegalArgumentException e) {
            System.out.println("  Could not add staff: " + e.getMessage());
        }
    }

    private static void addVisitor() {
        String id = readRequired("Visitor ID (digits only): ");
        String name = readRequired("Visitor name: ");
        int age = readInt("Visitor age: ");
        String ticket = readOptional("Ticket type (Enter for 'General'): ", "General");
        try {
            Visitor visitor = new Visitor(id, name, age, ticket);
            VISITOR_LIST.add(visitor);
            System.out.println("  Added: " + visitor);
        } catch (IllegalArgumentException e) {
            System.out.println("  Could not add visitor: " + e.getMessage());
        }
    }

    private static void listStaff() {
        if (STAFF_LIST.isEmpty()) {
            System.out.println("  No staff added yet.");
            return;
        }
        System.out.println("--- Staff ---");
        for (Staff s : STAFF_LIST) {
            System.out.println("  " + s);
        }
    }

    private static void listVisitors(boolean sortByAge) {
        if (VISITOR_LIST.isEmpty()) {
            System.out.println("  No visitors added yet.");
            return;
        }
        List<Visitor> copy = new ArrayList<>(VISITOR_LIST);
        if (sortByAge) {
            Collections.sort(copy);
            System.out.println("--- Visitors sorted by age ---");
        } else {
            System.out.println("--- Visitors in entry order ---");
        }
        for (Visitor v : copy) {
            System.out.println("  " + v);
        }
    }

    private static void checkSameVisitor() {
        String idA = readRequired("First visitor ID: ");
        String idB = readRequired("Second visitor ID: ");
        Visitor a = findVisitor(idA);
        Visitor b = findVisitor(idB);
        if (a == null || b == null) {
            System.out.println("  One of the IDs was not found among added visitors.");
            return;
        }
        System.out.println("  Same person? " + a.equals(b));
    }

    /** Look up a visitor by ID from the interactive list. */
    private static Visitor findVisitor(String id) {
        for (Visitor v : VISITOR_LIST) {
            if (v.getVisitorId().equals(id)) {
                return v;
            }
        }
        return null;
    }

    // ------------------------------------------------------------------
    // Part 2 - Modelling attractions & inspectable items
    // ------------------------------------------------------------------

    private static void part2Attractions() {
        sectionHeader("Part 2 - Attractions, Shows & Inspections (interactive)");
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("--- Attraction menu ---");
            System.out.println("1. Add a ride");
            System.out.println("2. Add a show");
            System.out.println("3. Add a toilet (inspectable facility)");
            System.out.println("4. List all park attractions & facilities");
            System.out.println("5. Assign / remove operator on an attraction");
            System.out.println("6. Inspect a ride or toilet");
            System.out.println("0. Back to main menu");
            System.out.print("Choose: ");
            switch (readLine()) {
                case "1":
                    addRide();
                    break;
                case "2":
                    addShow();
                    break;
                case "3":
                    addToilet();
                    break;
                case "4":
                    listAllAttractions();
                    break;
                case "5":
                    manageOperator();
                    break;
                case "6":
                    inspectItem();
                    break;
                case "0":
                    back = true;
                    break;
                default:
                    System.out.println("Unknown option.");
            }
        }
    }

    private static void addRide() {
        String id = readRequired("Ride ID: ");
        String name = readRequired("Ride name: ");
        int capacity = readInt("Visitors per cycle: ");
        Ride ride = new Ride(id, name, capacity);
        PARK.registerAttraction(ride);
        offerOperator(ride);
    }

    private static void addShow() {
        String id = readRequired("Show ID: ");
        String name = readRequired("Show name: ");
        int capacity = readInt("Audience per cycle: ");
        Show show = new Show(id, name, capacity);
        PARK.registerAttraction(show);
        offerOperator(show);
    }

    /** If staff exist, offer to assign one as the attraction's operator. */
    private static void offerOperator(Attraction attraction) {
        if (STAFF_LIST.isEmpty()) {
            System.out.println("  (No staff yet; add one in Part 1, then assign an operator in Part 2 menu.)");
            return;
        }
        System.out.print("Assign an operator now? (y/N): ");
        if (readLine().equalsIgnoreCase("y")) {
            Staff s = pickStaff();
            if (s != null) {
                attraction.assignOperator(s);
            }
        }
    }

    private static void addToilet() {
        String id = readRequired("Toilet ID: ");
        String name = readRequired("Toilet name: ");
        PARK.registerToilet(new Toilet(id, name));
    }

    private static void listAllAttractions() {
        if (PARK.attractionCount() == 0 && PARK.toiletCount() == 0) {
            System.out.println("  No attractions or facilities yet.");
            return;
        }
        for (Attraction a : PARK.getAttractions().values()) {
            System.out.println("  " + a);
        }
        for (Toilet t : PARK.getToilets().values()) {
            System.out.println("  " + t);
        }
    }

    /** Find an attraction by ID from the interactive park. */
    private static Attraction findAttraction(String id) {
        return PARK.findById(id);
    }

    private static void manageOperator() {
        String id = readRequired("Attraction ID: ");
        Attraction a = findAttraction(id);
        if (a == null) {
            return;
        }
        System.out.println("1. Assign operator   2. Remove operator");
        System.out.print("Choose: ");
        String opChoice = readLine();
        if (STAFF_LIST.isEmpty()) {
            System.out.println("  No staff created yet. Add one in Part 1 first.");
            return;
        }
        if (opChoice.equals("1")) {
            Staff s = pickStaff();
            if (s != null) {
                a.assignOperator(s);
            }
        } else if (opChoice.equals("2")) {
            a.removeOperator();
        } else {
            System.out.println("Unknown option.");
        }
    }

    /** Let the user pick a staff member from the list. */
    private static Staff pickStaff() {
        listStaff();
        if (STAFF_LIST.isEmpty()) {
            return null;
        }
        String id = readRequired("Enter staff ID to use: ");
        for (Staff s : STAFF_LIST) {
            if (s.getStaffId().equals(id)) {
                return s;
            }
        }
        System.out.println("  Staff ID not found.");
        return null;
    }

    private static void inspectItem() {
        if (STAFF_LIST.isEmpty()) {
            System.out.println("  No staff created yet. Add one in Part 1 first.");
            return;
        }
        String id = readRequired("Attraction / toilet ID to inspect: ");
        Attraction a = findAttraction(id);
        Toilet t = PARK.findToilet(id);
        Staff s = pickStaff();
        if (s == null) {
            return;
        }
        if (a instanceof Inspectable) {
            s.performInspection((Inspectable) a);
        } else if (t != null) {
            s.performInspection(t);
        } else {
            System.out.println("  That item cannot be inspected (shows are not inspectable) or was not found.");
        }
    }

    // ------------------------------------------------------------------
    // Part 3 - The waiting line
    // ------------------------------------------------------------------

    private static void part3WaitingLine() {
        sectionHeader("Part 3 - Waiting line (interactive)");
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("--- Queue menu ---");
            System.out.println("1. Add a visitor to an attraction's line");
            System.out.println("2. Serve (remove) the next visitor");
            System.out.println("3. Display the waiting line");
            System.out.println("4. Show all attractions");
            System.out.println("0. Back to main menu");
            System.out.print("Choose: ");
            switch (readLine()) {
                case "1":
                    queueVisitor();
                    break;
                case "2":
                    serveNext();
                    break;
                case "3":
                    displayLine();
                    break;
                case "4":
                    listAllAttractions();
                    break;
                case "0":
                    back = true;
                    break;
                default:
                    System.out.println("Unknown option.");
            }
        }
    }

    private static Attraction pickAttraction() {
        listAllAttractions();
        String id = readRequired("Attraction ID: ");
        Attraction a = findAttraction(id);
        if (a == null) {
            System.out.println("  Attraction not found.");
        }
        return a;
    }

    private static void queueVisitor() {
        Attraction a = pickAttraction();
        if (a == null) {
            return;
        }
        Visitor v = pickOrCreateVisitor();
        if (v != null) {
            a.joinLine(v);
        }
    }

    /** Pick an existing visitor, or create a new one on the spot. */
    private static Visitor pickOrCreateVisitor() {
        if (!VISITOR_LIST.isEmpty()) {
            System.out.println("1. Use an existing visitor   2. Create a new visitor");
            System.out.print("Choose: ");
            if (readLine().equals("1")) {
                listVisitors(false);
                String id = readRequired("Visitor ID: ");
                Visitor v = findVisitor(id);
                if (v == null) {
                    System.out.println("  Visitor not found.");
                }
                return v;
            }
        }
        addVisitor();
        return VISITOR_LIST.isEmpty() ? null : VISITOR_LIST.get(VISITOR_LIST.size() - 1);
    }

    private static void serveNext() {
        Attraction a = pickAttraction();
        if (a != null) {
            a.pollNextVisitor();
        }
    }

    private static void displayLine() {
        Attraction a = pickAttraction();
        if (a != null) {
            a.displayWaitingLine();
        }
    }

    // ------------------------------------------------------------------
    // Part 4 - The visit history
    // ------------------------------------------------------------------

    private static void part4VisitHistory() {
        sectionHeader("Part 4 - Visit history & ordering (interactive)");
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("--- History menu ---");
            System.out.println("1. Record a served visitor on an attraction");
            System.out.println("2. Check whether a visitor was served");
            System.out.println("3. Show history size");
            System.out.println("4. Display history (serve order)");
            System.out.println("5. Display history sorted by age");
            System.out.println("6. Display history sorted by name then age");
            System.out.println("0. Back to main menu");
            System.out.print("Choose: ");
            switch (readLine()) {
                case "1": {
                    Attraction a = pickAttraction();
                    if (a != null) {
                        Visitor v = pickOrCreateVisitor();
                        if (v != null) {
                            a.recordServed(v);
                        }
                    }
                    break;
                }
                case "2": {
                    Attraction a = pickAttraction();
                    if (a != null) {
                        Visitor v = pickOrCreateVisitor();
                        if (v != null) {
                            System.out.println("  Already served? " + a.hasServed(v));
                        }
                    }
                    break;
                }
                case "3": {
                    Attraction a = pickAttraction();
                    if (a != null) {
                        System.out.println("  History size: " + a.historySize());
                    }
                    break;
                }
                case "4": {
                    Attraction a = pickAttraction();
                    if (a != null) {
                        a.displayHistory();
                    }
                    break;
                }
                case "5": {
                    Attraction a = pickAttraction();
                    if (a != null) {
                        a.displayHistoryByAge();
                    }
                    break;
                }
                case "6": {
                    Attraction a = pickAttraction();
                    if (a != null) {
                        a.displayHistoryByNameThenAge();
                    }
                    break;
                }
                case "0":
                    back = true;
                    break;
                default:
                    System.out.println("Unknown option.");
            }
        }
    }

    // ------------------------------------------------------------------
    // Part 5 - Operating an attraction
    // ------------------------------------------------------------------

    private static void part5OperatingAttraction() {
        sectionHeader("Part 5 - Operating an attraction (interactive)");
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("--- Operations menu ---");
            System.out.println("1. Add visitor to queue");
            System.out.println("2. Run one cycle");
            System.out.println("3. Close attraction for inspection");
            System.out.println("4. Reopen attraction after inspection");
            System.out.println("5. Show queue, history and cycle count");
            System.out.println("6. List attractions");
            System.out.println("0. Back to main menu");
            System.out.print("Choose: ");
            switch (readLine()) {
                case "1":
                    queueVisitor();
                    break;
                case "2": {
                    Attraction a = pickAttraction();
                    if (a != null) {
                        a.runCycle();
                    }
                    break;
                }
                case "3": {
                    Attraction a = pickAttraction();
                    if (a != null) {
                        a.closeForInspection();
                    }
                    break;
                }
                case "4": {
                    Attraction a = pickAttraction();
                    if (a != null) {
                        a.reopenAfterInspection();
                    }
                    break;
                }
                case "5": {
                    Attraction a = pickAttraction();
                    if (a != null) {
                        System.out.println("  Cycles run: " + a.getCycleCount());
                        a.displayWaitingLine();
                        a.displayHistory();
                    }
                    break;
                }
                case "6":
                    listAllAttractions();
                    break;
                case "0":
                    back = true;
                    break;
                default:
                    System.out.println("Unknown option.");
            }
        }
    }

    // ------------------------------------------------------------------
    // Part 6 - Managing the park
    // ------------------------------------------------------------------

    private static void part6ManagingPark() {
        sectionHeader("Part 6 - Managing the whole park (interactive)");
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("--- Park menu ---");
            System.out.println("1. Register a new attraction");
            System.out.println("2. Look up an attraction by ID");
            System.out.println("3. Add a visitor to an attraction");
            System.out.println("4. Run a cycle on an attraction");
            System.out.println("5. Show park statistics");
            System.out.println("6. List all attractions");
            System.out.println("0. Back to main menu");
            System.out.print("Choose: ");
            switch (readLine()) {
                case "1":
                    listAttractionTypeChoice();
                    break;
                case "2": {
                    String id = readRequired("Attraction ID to look up: ");
                    findAttraction(id);
                    break;
                }
                case "3":
                    queueVisitor();
                    break;
                case "4": {
                    Attraction a = pickAttraction();
                    if (a != null) {
                        a.runCycle();
                    }
                    break;
                }
                case "5":
                    PARK.reportParkStatistics();
                    break;
                case "6":
                    listAllAttractions();
                    break;
                case "0":
                    back = true;
                    break;
                default:
                    System.out.println("Unknown option.");
            }
        }
    }

    private static void listAttractionTypeChoice() {
        System.out.println("1. Ride   2. Show");
        System.out.print("Choose type: ");
        String t = readLine();
        if (t.equals("1")) {
            addRide();
        } else if (t.equals("2")) {
            addShow();
        } else {
            System.out.println("Unknown type, nothing registered.");
        }
    }

    // ------------------------------------------------------------------
    // Part 7 - Backup & restore
    // ------------------------------------------------------------------

    private static void part7BackupRestore() {
        sectionHeader("Part 7 - Backup & restore (interactive)");
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("--- Backup menu ---");
            System.out.println("1. Build up the current park (add attractions / visitors / cycles)");
            System.out.println("2. Save current park to file");
            System.out.println("3. Restore park from file into a fresh park");
            System.out.println("4. Compare current park vs restored backup");
            System.out.println("5. Try restoring a missing file (error handling demo)");
            System.out.println("0. Back to main menu");
            System.out.print("Choose: ");
            switch (readLine()) {
                case "1":
                    part6ManagingPark();
                    break;
                case "2":
                    PARK.backupToFile(BACKUP_FILE);
                    break;
                case "3": {
                    ThemePark restored = new ThemePark("Restored Park");
                    boolean ok = restored.restoreFromFile(BACKUP_FILE);
                    if (ok) {
                        restored.reportParkStatistics();
                        System.out.println("Restored attractions: " + restored.attractionCount());
                    }
                    break;
                }
                case "4":
                    compareWithBackup();
                    break;
                case "5":
                    PARK.restoreFromFile("data/does_not_exist.csv");
                    break;
                case "0":
                    back = true;
                    break;
                default:
                    System.out.println("Unknown option.");
            }
        }
    }

    /** Save the current park, reload it into a fresh park and compare counts. */
    private static void compareWithBackup() {
        boolean saved = PARK.backupToFile(BACKUP_FILE);
        if (!saved) {
            System.out.println("Backup failed; cannot compare.");
            return;
        }
        ThemePark restored = new ThemePark("Restored Park");
        boolean loaded = restored.restoreFromFile(BACKUP_FILE);
        if (!loaded) {
            return;
        }
        System.out.println("\n--- Consistency check ---");
        System.out.println("Current attractions: " + PARK.attractionCount()
                + ", Restored attractions: " + restored.attractionCount());
        for (Attraction oa : PARK.getAttractions().values()) {
            Attraction ra = restored.findById(oa.getAttractionId());
            if (ra != null) {
                System.out.println("  " + oa.getName() + ": current queue="
                        + oa.getWaitingLine().size() + ", restored queue="
                        + ra.getWaitingLine().size() + "; current served="
                        + oa.getServedHistory().size() + ", restored served="
                        + ra.getServedHistory().size());
            }
        }
    }

    // ------------------------------------------------------------------
    // Part 8 - Running the park concurrently
    // ------------------------------------------------------------------

    private static void part8ConcurrentRunning() {
        sectionHeader("Part 8 - Run attractions concurrently (interactive)");
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("--- Concurrency menu ---");
            System.out.println("1. Add attraction to the park");
            System.out.println("2. Add visitor to an attraction queue");
            System.out.println("3. Fill an attraction with visitors (quick batch)");
            System.out.println("4. Run all attractions concurrently for N cycles");
            System.out.println("5. Show final statistics and park-wide total");
            System.out.println("6. List attractions");
            System.out.println("0. Back to main menu");
            System.out.print("Choose: ");
            switch (readLine()) {
                case "1":
                    listAttractionTypeChoice();
                    break;
                case "2":
                    queueVisitor();
                    break;
                case "3":
                    batchFill();
                    break;
                case "4": {
                    int cycles = readInt("Cycles per attraction: ");
                    PARK.runParkConcurrently(cycles);
                    break;
                }
                case "5":
                    PARK.reportParkStatistics();
                    System.out.println("Park-wide concurrent total served: " + PARK.getTotalServed());
                    break;
                case "6":
                    listAllAttractions();
                    break;
                case "0":
                    back = true;
                    break;
                default:
                    System.out.println("Unknown option.");
            }
        }
    }

    /** Add several visitors to one attraction in one go. */
    private static void batchFill() {
        Attraction a = pickAttraction();
        if (a == null) {
            return;
        }
        int count = readInt("How many visitors to add? ");
        int baseId = 3000 + VISITOR_LIST.size();
        for (int i = 0; i < count; i++) {
            Visitor v = new Visitor(String.valueOf(baseId + i),
                    a.getName() + "-Guest" + i, 10 + i);
            VISITOR_LIST.add(v);
            a.joinLine(v);
        }
    }

    // ------------------------------------------------------------------

    private static void sectionHeader(String title) {
        System.out.println();
        System.out.println("####################################################");
        System.out.println("# " + title);
        System.out.println("####################################################");
    }
}
