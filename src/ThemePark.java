import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ThemePark manages the whole collection of attractions and their visitors.
 *
 * <p>Part 6: attractions are stored in a {@link HashMap} keyed by attraction ID
 * so any attraction can be looked up in one step. Distinct visitors across the
 * park are held in a {@link HashSet}: the same visitor admitted on multiple
 * attractions counts only once. Membership relies on Visitor's
 * equals/hashCode.</p>
 *
 * <p>Part 7: the park state (attractions, operators, waiting line, history) is
 * written to a delimited text file and restored on restart. Missing files,
 * unreadable files and malformed lines are reported and skipped gracefully
 * instead of crashing the program.</p>
 *
 * <p>Part 8: attractions can run their cycles concurrently on a fixed thread
 * pool; a park-wide served total is kept in an {@link AtomicInteger} so the
 * shared counter stays correct under concurrent updates.</p>
 *
 * @author Yuzhu Jia (25258800)
 */
public class ThemePark {

    private final String parkName;

    /** Part 6: ID -> Attraction, single-step lookup. */
    private final Map<String, Attraction> attractions = new HashMap<>();

    /** Inspectable facilities that are NOT attractions (e.g. toilets). */
    private final Map<String, Toilet> toilets = new HashMap<>();

    /** Part 6: distinct visitors admitted across the whole park. */
    private final Set<Visitor> distinctVisitors = new HashSet<>();

    /** Part 8: thread-safe park-wide total of seats served. */
    private final AtomicInteger totalServed = new AtomicInteger(0);

    /** Delimiter used in the backup file. */
    private static final String DELIM = ",";

    /**
     * @param parkName display name of the park
     */
    public ThemePark(String parkName) {
        this.parkName = parkName;
    }

    // ------------------------------------------------------------------
    // Part 6: registering and looking up attractions
    // ------------------------------------------------------------------

    /**
     * Register an attraction in the park.
     *
     * @param attraction attraction to add
     */
    public void registerAttraction(Attraction attraction) {
        if (attraction == null) {
            System.out.println("[Park] Cannot register a null attraction.");
            return;
        }
        attractions.put(attraction.getAttractionId(), attraction);
        System.out.println("[Park] Registered " + attraction + ".");
    }

    /**
     * Register a non-attraction inspectable facility (e.g. a toilet).
     *
     * @param toilet facility to add
     */
    public void registerToilet(Toilet toilet) {
        if (toilet == null) {
            System.out.println("[Park] Cannot register a null toilet.");
            return;
        }
        toilets.put(toilet.getFacilityId(), toilet);
        System.out.println("[Park] Registered " + toilet + ".");
    }

    /**
     * Look up an attraction by its identifier in a single step.
     *
     * @param attractionId attraction ID
     * @return the attraction, or null if not found
     */
    public Attraction findById(String attractionId) {
        Attraction found = attractions.get(attractionId);
        if (found == null) {
            System.out.println("[Park] No attraction found with ID " + attractionId + ".");
        } else {
            System.out.println("[Park] Looked up " + found.getName() + " by ID " + attractionId + ".");
        }
        return found;
    }

    /**
     * Look up a toilet by its facility ID.
     *
     * @param facilityId facility ID
     * @return the toilet, or null if not found
     */
    public Toilet findToilet(String facilityId) {
        return toilets.get(facilityId);
    }

    /**
     * @return number of registered toilets
     */
    public int toiletCount() {
        return toilets.size();
    }

    /**
     * @return internal map of toilets
     */
    public Map<String, Toilet> getToilets() {
        return toilets;
    }

    /**
     * Print seats served per attraction and the number of distinct visitors.
     */
    public void reportParkStatistics() {
        System.out.println("===== Park statistics for " + parkName + " =====");
        if (attractions.isEmpty()) {
            System.out.println("  (no attractions registered)");
            return;
        }
        int totalSeats = 0;
        for (Attraction a : attractions.values()) {
            System.out.println("  - " + a.getName() + " (" + a.getAttractionId()
                    + "): seats served = " + a.seatsServed()
                    + ", cycles = " + a.getCycleCount());
            totalSeats += a.seatsServed();
        }
        refreshDistinctVisitors();
        System.out.println("  Total seats served (repeats counted again): " + totalSeats);
        System.out.println("  Distinct visitors admitted: " + distinctVisitors.size());
    }

    /** Rebuild the distinct-visitor set from every attraction's history. */
    private void refreshDistinctVisitors() {
        distinctVisitors.clear();
        for (Attraction a : attractions.values()) {
            distinctVisitors.addAll(a.getServedHistory());
        }
    }

    /**
     * @return number of registered attractions
     */
    public int attractionCount() {
        return attractions.size();
    }

    /**
     * @return the internal map of attractions (used by backup and concurrency)
     */
    public Map<String, Attraction> getAttractions() {
        return attractions;
    }

    // ------------------------------------------------------------------
    // Part 7: backup to file
    // ------------------------------------------------------------------

    /**
     * Save the park state to a text file.
     *
     * @param filePath target file path
     * @return true if the backup succeeded
     */
    public boolean backupToFile(String filePath) {
        Path path = Paths.get(filePath);
        refreshDistinctVisitors();
        try {
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
        } catch (IOException e) {
            System.out.println("[Backup] Could not create data directory: " + e.getMessage());
            return false;
        }
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            // Header line
            writer.write("# ThemePark backup | park=" + parkName);
            writer.newLine();

            for (Attraction a : attractions.values()) {
                String type = a.getClass().getSimpleName();
                String operatorId = a.getOperator() == null ? "" : a.getOperator().getStaffId();
                String operatorName = a.getOperator() == null ? "" : a.getOperator().getName();
                String operatorAge = a.getOperator() == null ? "" : String.valueOf(a.getOperator().getAge());
                String operatorTitle = a.getOperator() == null ? "" : a.getOperator().getJobTitle();

                writer.write("ATTR" + DELIM + type + DELIM + a.getAttractionId() + DELIM
                        + a.getName() + DELIM + a.getCapacityPerCycle() + DELIM
                        + operatorId + DELIM + operatorName + DELIM + operatorAge + DELIM + operatorTitle);
                writer.newLine();

                // Waiting visitors
                for (Visitor v : a.getWaitingLine()) {
                    writer.write("WAIT" + DELIM + a.getAttractionId() + DELIM
                            + v.getVisitorId() + DELIM + v.getName() + DELIM
                            + v.getAge() + DELIM + v.getTicketType());
                    writer.newLine();
                }
                // Served visitors
                for (Visitor v : a.getServedHistory()) {
                    writer.write("SERVED" + DELIM + a.getAttractionId() + DELIM
                            + v.getVisitorId() + DELIM + v.getName() + DELIM
                            + v.getAge() + DELIM + v.getTicketType());
                    writer.newLine();
                }
            }
            System.out.println("[Backup] Park state saved to " + filePath + ".");
            return true;
        } catch (IOException e) {
            System.out.println("[Backup] Failed to write backup: " + e.getMessage());
            return false;
        }
    }

    /**
     * Restore park state from a text file into this (fresh) park.
     *
     * @param filePath source file path
     * @return true if the file was read and restored
     */
    public boolean restoreFromFile(String filePath) {
        Path path = Paths.get(filePath);
        if (!Files.exists(path)) {
            System.out.println("[Restore] Backup file not found: " + filePath + ".");
            return false;
        }
        if (!Files.isReadable(path)) {
            System.out.println("[Restore] Backup file is not readable: " + filePath + ".");
            return false;
        }

        // Temporary lookups while the file is parsed.
        Map<String, Attraction> byId = new HashMap<>();
        int badLines = 0;

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] parts = line.split(DELIM, -1);
                try {
                    String recordType = parts[0];
                    switch (recordType) {
                        case "ATTR":
                            parseAttraction(parts, byId);
                            break;
                        case "WAIT":
                            parseVisitor(parts, byId, false);
                            break;
                        case "SERVED":
                            parseVisitor(parts, byId, true);
                            break;
                        default:
                            badLines++;
                            System.out.println("[Restore] Unknown record type: " + recordType);
                    }
                } catch (Exception e) {
                    badLines++;
                    System.out.println("[Restore] Skipping malformed line: \"" + line + "\" (" + e.getMessage() + ")");
                }
            }
            attractions.putAll(byId);
            refreshDistinctVisitors();
            System.out.println("[Restore] Loaded " + attractions.size() + " attraction(s)"
                    + (badLines > 0 ? ", skipped " + badLines + " bad line(s)." : "."));
            return true;
        } catch (IOException e) {
            System.out.println("[Restore] Failed to read backup: " + e.getMessage());
            return false;
        }
    }

    /** Parse an ATTR record and create the matching attraction + operator. */
    private void parseAttraction(String[] p, Map<String, Attraction> byId) {
        // ATTR, type, id, name, capacity, opId, opName, opAge, opTitle
        if (p.length < 5) {
            throw new IllegalArgumentException("ATTR record too short");
        }
        String type = p[1];
        String id = p[2];
        String name = p[3];
        int capacity = Integer.parseInt(p[4]);
        Attraction a;
        if (type.equalsIgnoreCase("Ride")) {
            a = new Ride(id, name, capacity);
        } else if (type.equalsIgnoreCase("Show")) {
            a = new Show(id, name, capacity);
        } else {
            throw new IllegalArgumentException("Unknown attraction type: " + type);
        }
        if (p.length >= 9 && !p[5].isEmpty()) {
            Staff op = new Staff(p[5], p[6], Integer.parseInt(p[7]), p[8]);
            a.assignOperator(op);
        }
        byId.put(id, a);
    }

    /** Parse a WAIT / SERVED record and attach the visitor to the attraction. */
    private void parseVisitor(String[] p, Map<String, Attraction> byId, boolean served) {
        // WAIT|SERVED, attractionId, visitorId, name, age, ticketType
        if (p.length < 6) {
            throw new IllegalArgumentException("Visitor record too short");
        }
        Attraction a = byId.get(p[1]);
        if (a == null) {
            throw new IllegalArgumentException("Attraction " + p[1] + " not found");
        }
        Visitor v = new Visitor(p[2], p[3], Integer.parseInt(p[4]), p[5]);
        if (served) {
            a.recordServed(v);
        } else {
            a.joinLine(v);
        }
    }

    // ------------------------------------------------------------------
    // Part 8: concurrent operation
    // ------------------------------------------------------------------

    /**
     * Run a fixed number of cycles for every attraction concurrently on a
     * thread pool, then wait until all finish. The park-wide total is updated
     * through an AtomicInteger.
     *
     * @param cyclesPerAttraction how many cycles each attraction should run
     */
    public void runParkConcurrently(int cyclesPerAttraction) {
        if (attractions.isEmpty()) {
            System.out.println("[Concurrent] No attractions to run.");
            return;
        }
        totalServed.set(0);
        int poolSize = Math.max(1, Math.min(attractions.size(), 4));
        ExecutorService pool = Executors.newFixedThreadPool(poolSize);
        List<Future<?>> futures = new ArrayList<>();

        System.out.println("[Concurrent] Starting " + attractions.size()
                + " attraction(s) on a pool of " + poolSize + " thread(s)...");

        for (Attraction a : attractions.values()) {
            futures.add(pool.submit(() -> {
                for (int i = 0; i < cyclesPerAttraction; i++) {
                    int before = a.seatsServed();
                    a.runCycle();
                    int after = a.seatsServed();
                    totalServed.addAndGet(after - before);
                }
            }));
        }

        // Wait for every future to complete before reporting the total.
        for (Future<?> f : futures) {
            try {
                f.get();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("[Concurrent] Interrupted while waiting: " + e.getMessage());
            } catch (ExecutionException e) {
                System.out.println("[Concurrent] A task failed: " + e.getMessage());
            }
        }
        pool.shutdown();
        System.out.println("[Concurrent] All attractions finished. Park-wide total served: "
                + totalServed.get());
    }

    /**
     * @return park-wide total seats served (thread-safe)
     */
    public int getTotalServed() {
        return totalServed.get();
    }

    /**
     * @return a copy of the distinct visitors set
     */
    public Set<Visitor> getDistinctVisitors() {
        refreshDistinctVisitors();
        return new HashSet<>(distinctVisitors);
    }
}
