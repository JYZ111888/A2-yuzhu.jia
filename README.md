# A2-yuzhu.jia — PROG2004 Assessment 2

**Student:** Yuzhu Jia · **ID:** 25258800
**Unit:** PROG2004 Object Oriented Programming
**Topic:** Theme park attraction & visitor management system

## How to run

Requirements: JDK 17+ and `javac` on the PATH.

Compile:

```
javac -encoding UTF-8 -d out src/*.java
```

Run:

```
java -cp out AssignmentTwo
```

The program starts at an interactive main menu. Choose `1`–`8` to enter the
sub-menu for each required part. Inside each sub-menu you create staff,
visitors, rides, shows and toilets yourself, add visitors to queues, assign
operators, run cycles, inspect items, back up/restore data and run attractions
concurrently. Every printed result comes from calling real methods on objects
you created; there are no pre-filled demo datasets. Choose `0` to return or
exit.

## Project structure

```
A2-yuzhu.jia/
├── src/
│   ├── AssignmentTwo.java   # Main entry point + interactive menu (8 parts)
│   ├── Staff.java          # Park employee (Part 1)
│   ├── Visitor.java        # Guest, Comparable by age, equals/hashCode (Part 1)
│   ├── Inspectable.java    # Reusable inspection contract (Part 2)
│   ├── Toilet.java          # Inspectable facility, not an attraction (Part 2)
│   ├── Attraction.java      # Abstract base: queue, history, cycle template (Parts 2–5)
│   ├── Ride.java            # Ride: runs only when queue non-empty; inspectable (Part 5)
│   ├── Show.java            # Show: runs even to an empty house (Part 5)
│   └── ThemePark.java       # Park registry, backup/restore, concurrency (Parts 6–8)
├── data/                    # Backup CSV written at runtime
└── out/                     # Compiled classes
```

## How the eight parts are covered

| Part | Requirement | Where in the code |
|------|-------------|-------------------|
| 1 | Staff & Visitor modelling, ordering by age, equals | `Staff.java`, `Visitor.java` |
| 2 | Attraction family, shared base, inspection contract, Toilet | `Attraction.java`, `Ride.java`, `Show.java`, `Inspectable.java`, `Toilet.java` |
| 3 | FIFO waiting line, arrival order | `Attraction#getWaitingLine()` (`ArrayDeque`) |
| 4 | Served history, membership check, two orderings | `Attraction#recordServed`, `displayHistoryByAge`, `displayHistoryByNameThenAge` |
| 5 | Cycle rules: ride needs a visitor; show runs empty; refusal reasons | `Attraction#runCycle`, `Ride#canRunCycle`, `Show#canRunCycle` |
| 6 | Look up attraction by ID; distinct visitors | `ThemePark` (`HashMap`, `HashSet`) |
| 7 | Backup to file, restore, handle missing/corrupt records | `ThemePark#backupToFile`, `restoreFromFile` |
| 8 | Concurrent cycles, thread-safe park-wide total | `ThemePark#runParkConcurrently` (fixed thread pool, `AtomicInteger`) |

## Collection choices (for the video)

- **`ArrayDeque`** — waiting line: strict FIFO, arrival order, no fixed cap.
- **`ArrayList`** — served history: grows freely, traversable and re-orderable.
  The same visitor may appear more than once (one entry per ride), so
  membership is checked with `contains`.
- **`HashSet`** — distinct visitors across the park, so a guest who rides three
  times still counts once (relies on `Visitor#equals`/`#hashCode`).
- **`HashMap`** — attraction ID → attraction, single-step lookup.
- **`AtomicInteger`** — park-wide served total updated safely under threads.

## OOP pillars in the code

- **Encapsulation:** private fields with controlled getters; validation in
  constructors.
- **Inheritance:** `Ride` and `Show` extend the abstract `Attraction`.
- **Polymorphism:** `canRunCycle()`/`refusalReason()` overridden per kind;
  `Inspectable` used for unrelated `Ride` and `Toilet`.
- **Abstraction:** `Attraction` defines the shared cycle template;
  `Inspectable` defines the inspection contract.
