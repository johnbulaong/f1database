import java.io.*;
import java.sql.*;
import java.util.*;
 
/**
 * F1 Database CLI Interface
 * Credentials are read from auth.cfg
 */
public class F1CLI {
 
    private static final String CONFIG_FILE = "auth.cfg";
    private static final String SERVER      = "uranium.cs.umanitoba.ca:1433";
    private static final String DATABASE    = "cs338003"; //cs3380 not sure which one tbh
    private static final int    PAGE_SIZE   = 20;
 
    private static final String RED    = "\u001B[31m";
    private static final String YELLOW = "\u001B[33m";
    private static final String CYAN   = "\u001B[36m";
    private static final String RESET  = "\u001B[0m";
 
    private static Connection conn;
    private static Scanner    scanner = new Scanner(System.in);
 
    // ---------------------------------------------------------------
    public static void main(String[] args) {
        printWelcome();
        conn = openConnection();
        if (conn == null) { System.exit(1); }
        mainMenu();
        try { conn.close(); } catch (SQLException ignored) {}
        System.out.println(YELLOW + "\nGoodbye." + RESET);
    }
 
    // ---------------------------------------------------------------
    // ASCII Art & Welcome
    // ---------------------------------------------------------------
 
    private static void printWelcome() {
        String div = RED + "=".repeat(76) + RESET;
        System.out.println(div);
        System.out.println(centerText(YELLOW + "WELCOME TO F1 DB" + RESET, 76));
        System.out.println(div);
        System.out.println();
        System.out.println(RED + "     ______                             _          __ " + RESET);
        System.out.println(RED + "    / ____/___  _________ ___  __  __  / /___ _  /_ |" + RESET);
        System.out.println(RED + "   / /_  / __ \\/ ___/ __ `__ \\/ / / / / / __ `/   | |" + RESET);
        System.out.println(RED + "  / __/ / /_/ / /  / / / / / / /_/ / / / /_/ /    | |" + RESET);
        System.out.println(RED + " /_/    \\____/_/  /_/ /_/ /_/\\__,_/ /_/\\__,_/     |_|" + RESET);
        System.out.println();
    }
 
    private static void printMenuOptions() {
        String div = RED + "=".repeat(76) + RESET;
        System.out.println(div);
        System.out.println(centerText(YELLOW + "FORMULA ONE DATABASE" + RESET, 76));
        System.out.println(div);
        System.out.println();
        printOpt("I", "Interesting Queries");
        printOpt("S", "Simple Queries");
        printOpt("P", "Populate Database");
        printOpt("D", "Delete Database");
        printOpt("H", "Show Menu Options");
        printOpt("Q", "Quit");
        System.out.println();
        System.out.println(div);
    }
 
    private static void printOpt(String key, String desc) {
        System.out.println("   " + CYAN + key + RESET + "  :  " + YELLOW + desc + RESET);
    }
 
    private static String centerText(String text, int width) {
        int visLen = text.replaceAll("\u001B\\[[;\\d]*m", "").length();
        int pad = Math.max(0, (width - visLen) / 2);
        return " ".repeat(pad) + text;
    }
 
    // ---------------------------------------------------------------
    // Main Menu
    // ---------------------------------------------------------------
 
    private static void mainMenu() {
        while (true) {
            printMenuOptions();
            System.out.print(RED + "\nf1> " + RESET);
            String choice = scanner.nextLine().trim().toUpperCase();
            switch (choice) {
                case "I": interestingMenu();     break;
                case "S": simpleMenu();          break;
                case "D": confirmAndDeleteAll(); break;
                case "P": repopulate();          break;
                case "H": printMenuOptions();    break;
                case "Q": return;
                default:
                    System.out.println(RED + "  Invalid option. Type H for Menu." + RESET);
            }
        }
    }
 
    // ---------------------------------------------------------------
    // Interesting Menu
    // ---------------------------------------------------------------
 
    private static void printInterestingMenuOptions() {
        String div = RED + "=".repeat(76) + RESET;
        System.out.println("\n" + div);
        System.out.println(centerText(YELLOW + "INTERESTING QUERIES" + RESET, 76));
        System.out.println(div);
        System.out.println();
        printOpt("1",  "Top 5 constructors with quickest avg pit stop");
        printOpt("2",  "Top 5 drivers with most career points but no win");
        printOpt("3",  "Top 5 closest finish gaps (1st vs 2nd)");
        printOpt("4",  "Driver with most 2nd-place finishes but never won");
        printOpt("5",  "Top 5 constructor seasons by wins in a year");
        printOpt("6",  "Constructor with most collisions in a single year");
        printOpt("7",  "British drivers who won in the UK (1981-1999)");
        printOpt("8",  "Top 5 drivers who raced for most constructors");
        printOpt("9",  "American driver + constructor wins on US circuits");
        printOpt("10", "Drivers who won on their birthday");
        printOpt("11", "5 quickest lap times by constructor at Monaco 2024");
        printOpt("12", "Last 5 pole-sitters who finished outside top 10");
        printOpt("13", "Drivers who swept pole, sprint & race win same weekend");
        printOpt("0",  "Back to main menu");
        System.out.println();
        System.out.println(div);
    }

    private static void interestingMenu() {

        while(true){
            printInterestingMenuOptions();
            System.out.print(RED + "interesting> " + RESET);
            String choice = scanner.nextLine().trim().toUpperCase();
            switch (choice) {
                case "1":  queryTopPitStopConstructors(); break;
                case "2":  queryPointsNoWin();            break;
                case "3":  queryClosestFinishes();        break;
                case "4":  queryMostSecondNoWin();        break;
                case "5":  queryTopConstructorSeasons();  break;
                case "6":  queryMostCollisions();         break;
                case "7":  queryBritishWinnersUK();       break;
                case "8":  queryMostConstructors();       break;
                case "9":  queryAmericanAllAmerican();    break;
                case "10": queryBirthdayWinners();        break;
                case "11": queryMonacoFastestLaps();      break;
                case "12": queryPoleToFlop();             break;
                case "13": queryPoleSprintRaceSweep();    break;
                case "0":  return;
                case "Q":  quitProgram(); return;
                default:   System.out.println(RED + "  Invalid option. Type 0 to go back. Q to quit." + RESET);
            }
        }
    }
 
    // ---------------------------------------------------------------
    // Simple Menu
    // ---------------------------------------------------------------
 
    private static void printSimpleMenuOptions() {
        String div = RED + "=".repeat(76) + RESET;
        System.out.println("\n" + div);
        System.out.println(centerText(YELLOW + "SIMPLE QUERIES" + RESET, 76));
        System.out.println(div);
        System.out.println();
        printOpt("1", "Search driver by surname");
        printOpt("2", "All wins for a driver");
        printOpt("3", "Driver career points summary");
        printOpt("4", "Constructor standings for a season");
        printOpt("5", "All drivers for a constructor");
        printOpt("6", "Race results for a specific race");
        printOpt("7", "All races at a circuit");
        printOpt("8", "Fastest lap holders for a season");
        printOpt("9", "Pit stop summary for a race");
        printOpt("0", "Back to main menu");
        System.out.println();
        System.out.println(div);
    }

    private static void simpleMenu() {
 
        while (true){
            printSimpleMenuOptions();
            System.out.print(RED + "simple> " + RESET);
            String choice = scanner.nextLine().trim().toUpperCase();
            switch (choice) {
                case "1": queryDriverByName();              break;
                case "2": queryDriverWins();                break;
                case "3": queryDriverCareerPoints();        break;
                case "4": queryConstructorStandings();      break;
                case "5": queryConstructorDrivers();        break;
                case "6": queryRaceResults();               break;
                case "7": queryCircuitRaces();              break;
                case "8": queryFastestLaps();               break;
                case "9": queryPitStops();                  break;
                // case "H": printMenuOptions();          break;
                case "0": return;
                case "Q":  quitProgram(); return;
                default:  System.out.println(RED + "  Invalid option. Type 0 to go back. Q to quit." + RESET);
            }
        }
    }
 
    // ---------------------------------------------------------------
    // PICK-LIST HELPERS
    // These query the DB for valid values and let the user pick by
    // number (no string input, no injection risk)
    // ---------------------------------------------------------------
 
    /**
     * Prompts the user to type a year between 1950 and 2024.
     * Loops until a valid integer in range is entered, or 0 to cancel.
     * Returns the chosen year as a String, or null if the user cancels.
     */
    private static String pickYear() {
        System.out.println(CYAN + "\n  Enter a year between 1950 and 2024 (0 to cancel):" + RESET);
        while (true) {
            System.out.print(RED + "  Year: " + RESET);
            String line = scanner.nextLine().trim();
            try {
                int val = Integer.parseInt(line);
                if (val == 0) return null;
                if (val >= 1950 && val <= 2024) return String.valueOf(val);
                System.out.println(RED + "  Please enter a year between 1950 and 2024 (or 0 to cancel)." + RESET);
            } catch (NumberFormatException e) {
                System.out.println(RED + "  Invalid input. Please enter a number." + RESET);
            }
        }
    }
 
    /**
     * Shows a numbered list of circuits. Returns the chosen circuitId,
     * or -1 if cancelled.
     */
    private static int pickCircuit() {
        List<String> ids   = new ArrayList<>();
        List<String> names = new ArrayList<>();
        String sql = "SELECT circuitId, name, country FROM circuits ORDER BY country, name";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                ids.add(rs.getString(1));
                names.add(rs.getString(2) + " (" + rs.getString(3) + ")");
            }
        } catch (SQLException e) { sqlError(e); return -1; }
 
        System.out.println(CYAN + "\n  Select a circuit:" + RESET);
        int idx = printNumberedListAndPick(names);
        return (idx == 0) ? -1 : Integer.parseInt(ids.get(idx - 1));
    }
 
    /**
     * Shows a numbered list of constructors. Returns the chosen constructorId,
     * or -1 if cancelled.
     */
    private static int pickConstructor() {
        List<String> ids   = new ArrayList<>();
        List<String> names = new ArrayList<>();
        String sql = "SELECT constructorId, name FROM constructors ORDER BY name";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                ids.add(rs.getString(1));
                names.add(rs.getString(2));
            }
        } catch (SQLException e) { sqlError(e); return -1; }
 
        System.out.println(CYAN + "\n  Select a constructor:" + RESET);
        int idx = printNumberedListAndPick(names);
        return (idx == 0) ? -1 : Integer.parseInt(ids.get(idx - 1));
    }
 
    /**
     * Shows a numbered list of races for a given year.
     * Returns the chosen raceId, or -1 if cancelled.
     */
    private static int pickRace(String year) {
        List<String> ids   = new ArrayList<>();
        List<String> names = new ArrayList<>();
        String sql = "SELECT raceId, name FROM races WHERE year = ? ORDER BY round";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, Integer.parseInt(year));
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                ids.add(rs.getString(1));
                names.add(rs.getString(2));
            }
        } catch (SQLException e) { sqlError(e); return -1; }
 
        if (ids.isEmpty()) {
            System.out.println(RED + "  No races found for " + year + RESET);
            return -1;
        }
 
        System.out.println(CYAN + "\n  Select a race:" + RESET);
        for (int i = 0; i < names.size(); i++)
            System.out.printf("  %s%3d%s. %s%s%s%n", CYAN, i + 1, RESET, YELLOW, names.get(i), RESET);
        System.out.print(RED + "  Choice (0 to cancel): " + RESET);
 
        int idx = readInt(0, names.size());
        return (idx == 0) ? -1 : Integer.parseInt(ids.get(idx - 1));
    }
 
    /**
     * Shows a numbered list of drivers whose surname matches the search.
     * Returns the chosen driverId, or -1 if cancelled.
     */
    private static int pickDriver(String search) {
        List<String> ids   = new ArrayList<>();
        List<String> names = new ArrayList<>();
        String sql = "SELECT driverId, forename, surname FROM drivers " +
                     "WHERE surname LIKE ? ORDER BY surname, forename";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + search + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                ids.add(rs.getString(1));
                names.add(rs.getString(2) + " " + rs.getString(3));
            }
        } catch (SQLException e) { sqlError(e); return -1; }
 
        if (ids.isEmpty()) {
            System.out.println(RED + "  No drivers found matching: " + search + RESET);
            return -1;
        }
        if (ids.size() == 1) {
            System.out.println(CYAN + "  Found: " + YELLOW + names.get(0) + RESET);
            return Integer.parseInt(ids.get(0));
        }
 
        System.out.println(CYAN + "\n  Multiple matches — select a driver:" + RESET);
        int idx = printNumberedListAndPick(names);
        return (idx == 0) ? -1 : Integer.parseInt(ids.get(idx - 1));
    }
 
    /**
     * Prints a numbered list page by page.
     * At each page break the user can type a number to pick immediately,
     * press Enter (blank) to see the next page, or 0 to cancel.
     * Returns the chosen 1-based index, or 0 if cancelled.
     */
    private static int printNumberedListAndPick(List<String> items) {
        int i = 0;
        while (i < items.size()) {
            int end = Math.min(i + PAGE_SIZE, items.size());
            for (int j = i; j < end; j++)
                System.out.printf("  %s%3d%s. %s%s%s%n", CYAN, j + 1, RESET, YELLOW, items.get(j), RESET);
            i = end;
            if (i < items.size()) {
                System.out.print(RED + "-- Number to pick, Enter for more, 0 to cancel: " + RESET);
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) continue;
                try {
                    int val = Integer.parseInt(line);
                    if (val == 0) return 0;
                    if (val >= 1 && val <= items.size()) return val;
                    System.out.println(RED + "  Out of range — keep browsing." + RESET);
                } catch (NumberFormatException ignored) {
                    System.out.println(RED + "  Not a number — keep browsing." + RESET);
                }
            }
        }
        // All items shown — read final choice
        System.out.print(RED + "  Choice (0 to cancel): " + RESET);
        return readInt(0, items.size());
    }

    /** Reads an integer in [min, max] from stdin. Loops until valid. */
    private static int readInt(int min, int max) {
        while (true) {
            String line = scanner.nextLine().trim();
            try {
                int val = Integer.parseInt(line);
                if (val >= min && val <= max) return val;
            } catch (NumberFormatException ignored) {}
            System.out.printf(RED + "  Please enter a number between %d and %d: " + RESET, min, max);
        }
    }
 
    /** Prints a "Running query..." spinner line so the user knows we're working. */
    private static void printRunning() {
        System.out.println(CYAN + "\n  Running query..." + RESET);
    }
 
    // ---------------------------------------------------------------
    // ANALYTICAL QUERY IMPLEMENTATIONS
    // ---------------------------------------------------------------
 
    private static void queryTopPitStopConstructors() {
        printQueryHeader("Top 5 Constructors — Quickest Average Pit Stop");
        printRunning();
        String sql =
            "SELECT TOP 5 c.name AS team_name, " +
            "       ROUND(AVG(CAST(p.milliseconds AS FLOAT)) / 1000.0, 3) AS avg_pitstop_seconds " +
            "FROM pit_stops p " +
            "JOIN results r      ON p.raceId = r.raceId AND p.driverId = r.driverId " +
            "JOIN constructors c ON r.constructorId = c.constructorId " +
            "WHERE p.milliseconds IS NOT NULL " +
            "GROUP BY c.name " +
            "ORDER BY avg_pitstop_seconds ASC";
        runQuery(sql,
            new String[]{"Constructor",    "Avg Pit Stop (s)"},
            new int[]   {30,               17});
    }
 
    private static void queryPointsNoWin() {
        printQueryHeader("Top 5 Drivers — Most Career Points, Never Won");
        printRunning();
        String sql =
            "SELECT TOP 5 d.forename, d.surname, SUM(r.points) AS career_points " +
            "FROM results r " +
            "JOIN drivers d ON r.driverId = d.driverId " +
            "WHERE d.driverId NOT IN " +
            "      (SELECT driverId FROM results WHERE positionOrder = 1) " +
            "GROUP BY d.driverId, d.forename, d.surname " +
            "ORDER BY career_points DESC";
        runQuery(sql,
            new String[]{"First",  "Last",   "Career Points"},
            new int[]   {14,       16,        14});
    }
 
    private static void queryClosestFinishes() {
        printQueryHeader("Top 5 Closest Finishes (1st vs 2nd Place Gap)");
        printRunning();
        String sql =
            "SELECT TOP 5 ra.year, ra.name AS race_name, " +
            "       d1.surname AS winner, d2.surname AS runner_up, " +
            "       (res2.milliseconds - res1.milliseconds) AS gap_ms " +
            "FROM results res1 " +
            "JOIN results res2 ON res1.raceId   = res2.raceId " +
            "JOIN races ra     ON res1.raceId   = ra.raceId " +
            "JOIN drivers d1   ON res1.driverId = d1.driverId " +
            "JOIN drivers d2   ON res2.driverId = d2.driverId " +
            "WHERE res1.positionOrder = 1 " +
            "  AND res2.positionOrder = 2 " +
            "  AND res1.milliseconds IS NOT NULL " +
            "  AND res2.milliseconds IS NOT NULL " +
            "  AND (res2.milliseconds - res1.milliseconds) > 0 " +
            "ORDER BY gap_ms ASC";
        runQuery(sql,
            new String[]{"Year", "Race",                    "Winner",      "Runner-Up",   "Gap (ms)"},
            new int[]   {5,      32,                        15,            15,            9});
    }
 
    private static void queryMostSecondNoWin() {
        printQueryHeader("Driver — Most 2nd-Place Finishes, Never Won");
        printRunning();
        String sql =
            "SELECT TOP 1 d.forename, d.surname, " +
            "       COUNT(r.resultId) AS second_place_finishes " +
            "FROM results r " +
            "JOIN drivers d ON r.driverId = d.driverId " +
            "WHERE r.positionOrder = 2 " +
            "  AND d.driverId NOT IN " +
            "      (SELECT driverId FROM results WHERE positionOrder = 1) " +
            "GROUP BY d.driverId, d.forename, d.surname " +
            "ORDER BY second_place_finishes DESC";
        runQuery(sql,
            new String[]{"First",  "Last",   "2nd-Place Finishes"},
            new int[]   {14,       16,        19});
    }
 
    private static void queryTopConstructorSeasons() {
        printQueryHeader("Top 5 Constructor Seasons by Race Wins");
        printRunning();
        String sql =
            "SELECT TOP 5 c.name AS constructor_name, ra.year, " +
            "       COUNT(r.resultId) AS total_wins " +
            "FROM results r " +
            "JOIN constructors c ON r.constructorId = c.constructorId " +
            "JOIN races ra       ON r.raceId        = ra.raceId " +
            "WHERE r.positionOrder = 1 " +
            "GROUP BY c.constructorId, c.name, ra.year " +
            "ORDER BY total_wins DESC";
        runQuery(sql,
            new String[]{"Constructor",    "Year", "Wins"},
            new int[]   {25,               5,      5});
    }
 
    private static void queryMostCollisions() {
        printQueryHeader("Top 5 — Most Collisions by Constructor in a Single Year");
        printRunning();
        String sql =
            "SELECT TOP 5 c.name AS team_name, ra.year, " +
            "       COUNT(r.resultId) AS total_collisions " +
            "FROM results r " +
            "JOIN constructors c ON r.constructorId = c.constructorId " +
            "JOIN races ra       ON r.raceId        = ra.raceId " +
            "JOIN status s       ON r.statusId      = s.statusId " +
            "WHERE s.statusText IN ('Collision', 'Collision damage') " +
            "GROUP BY c.name, ra.year " +
            "ORDER BY total_collisions DESC";
        runQuery(sql,
            new String[]{"Constructor",    "Year", "Collisions"},
            new int[]   {25,               5,      11});
    }
 
    private static void queryBritishWinnersUK() {
        printQueryHeader("British Drivers Who Won in the UK (1981-1999)");
        printRunning();
        String sql =
            "SELECT ra.year, d.forename, d.surname, ci.name AS circuit_name " +
            "FROM results r " +
            "JOIN drivers d   ON r.driverId   = d.driverId " +
            "JOIN races ra    ON r.raceId     = ra.raceId " +
            "JOIN circuits ci ON ra.circuitId = ci.circuitId " +
            "WHERE d.nationality   = 'British' " +
            "  AND ci.country      = 'UK' " +
            "  AND r.positionOrder = 1 " +
            "  AND ra.year >= 1981 AND ra.year <= 1999 " +
            "ORDER BY ra.year ASC";
        runQuery(sql,
            new String[]{"Year", "First",  "Last",   "Circuit"},
            new int[]   {5,      12,       15,       35});
    }
 
    private static void queryMostConstructors() {
        printQueryHeader("Top 5 Drivers — Most Constructors Raced For");
        printRunning();
        String sql =
            "SELECT TOP 5 d.forename, d.surname, " +
            "       COUNT(DISTINCT r.constructorId) AS total_unique_teams " +
            "FROM results r " +
            "JOIN drivers d ON r.driverId = d.driverId " +
            "GROUP BY d.driverId, d.forename, d.surname " +
            "ORDER BY total_unique_teams DESC";
        runQuery(sql,
            new String[]{"First",  "Last",   "Teams"},
            new int[]   {14,       16,        6});
    }
 
    private static void queryAmericanAllAmerican() {
        printQueryHeader("American Driver + Constructor — Wins on US Circuits");
        printRunning();
        String sql =
            "SELECT d.forename, d.surname, c.name AS constructor_name, " +
            "       ra.name AS race_name, ra.year " +
            "FROM results r " +
            "JOIN drivers d      ON r.driverId      = d.driverId " +
            "JOIN constructors c ON r.constructorId = c.constructorId " +
            "JOIN races ra       ON r.raceId        = ra.raceId " +
            "JOIN circuits ci    ON ra.circuitId    = ci.circuitId " +
            "WHERE r.positionOrder = 1 " +
            "  AND d.nationality   = 'American' " +
            "  AND c.nationality   = 'American' " +
            "  AND ci.country      = 'USA' " +
            "ORDER BY ra.year ASC";
        runQuery(sql,
            new String[]{"First",  "Last",   "Constructor",    "Race",               "Year"},
            new int[]   {12,       14,        20,               30,                   5});
    }
 
    private static void queryBirthdayWinners() {
        printQueryHeader("Drivers Who Won a Race on Their Birthday");
        printRunning();
        String sql =
            "SELECT DISTINCT d.forename, d.surname, d.dob, ra.name AS race, ra.year " +
            "FROM drivers d " +
            "JOIN results res ON d.driverId = res.driverId " +
            "JOIN races ra    ON res.raceId = ra.raceId " +
            "WHERE res.positionOrder = 1 " +
            "  AND MONTH(d.dob) = MONTH(ra.date) " +
            "  AND DAY(d.dob)   = DAY(ra.date) " +
            "ORDER BY d.surname, ra.year";
        runQuery(sql,
            new String[]{"First",  "Last",   "DOB",   "Race",               "Year"},
            new int[]   {12,       14,        12,      30,                   5});
    }
 
    private static void queryMonacoFastestLaps() {
        printQueryHeader("5 Quickest Lap Times by Constructor — Monaco 2024");
        printRunning();
        String sql =
            "SELECT TOP 5 c.name AS constructor_name, " +
            "       MIN(lt.milliseconds) / 1000.0 AS fastest_lap_seconds " +
            "FROM lap_times lt " +
            "JOIN races ra       ON lt.raceId    = ra.raceId " +
            "JOIN circuits ci    ON ra.circuitId = ci.circuitId " +
            "JOIN results res    ON lt.raceId    = res.raceId AND lt.driverId = res.driverId " +
            "JOIN constructors c ON res.constructorId = c.constructorId " +
            "WHERE ra.year = 2024 " +
            "  AND ci.name = 'Circuit de Monaco' " +
            "GROUP BY c.name " +
            "ORDER BY fastest_lap_seconds ASC";
        runQuery(sql,
            new String[]{"Constructor",    "Fastest Lap (s)"},
            new int[]   {25,               16});
    }
 
    private static void queryPoleToFlop() {
        printQueryHeader("Last 5 Pole-Sitters Who Finished Outside the Top 10");
        printRunning();
        String sql =
            "SELECT TOP 5 " +
            "       d.forename + ' ' + d.surname AS driver, " +
            "       ra.name AS race, ra.year, " +
            "       res.positionOrder AS finish_pos " +
            "FROM qualifying q " +
            "JOIN results res ON q.raceId   = res.raceId " +
            "                AND q.driverId = res.driverId " +
            "JOIN drivers d   ON q.driverId = d.driverId " +
            "JOIN races ra    ON q.raceId   = ra.raceId " +
            "WHERE q.position = 1 " +
            "  AND res.positionOrder > 10 " +
            "ORDER BY ra.year DESC, ra.round DESC";
        runQuery(sql,
            new String[]{"Driver",              "Race",               "Year", "Finish"},
            new int[]   {25,                     35,                   5,      6});
    }
 
    private static void queryPoleSprintRaceSweep() {
        printQueryHeader("Drivers Who Swept Pole, Sprint Win & Race Win — Same Weekend");
        printRunning();
        String sql =
            "SELECT d.forename + ' ' + d.surname AS driver, " +
            "       ra.name AS race, ra.year " +
            "FROM qualifying q " +
            "JOIN sprint_results sr ON q.raceId   = sr.raceId " +
            "                      AND q.driverId = sr.driverId " +
            "JOIN results res       ON q.raceId   = res.raceId " +
            "                      AND q.driverId = res.driverId " +
            "JOIN drivers d         ON q.driverId = d.driverId " +
            "JOIN races ra          ON q.raceId   = ra.raceId " +
            "WHERE q.position        = 1 " +
            "  AND sr.positionOrder  = 1 " +
            "  AND res.positionOrder = 1 " +
            "ORDER BY ra.year DESC";
        runQuery(sql,
            new String[]{"Driver",              "Race",               "Year"},
            new int[]   {25,                     35,                   5});
    }
 
    // ---------------------------------------------------------------
    // BASIC QUERY IMPLEMENTATIONS
    // ---------------------------------------------------------------
 
    private static void queryDriverByName() {
        printQueryHeader("Search Driver by Surname");
        System.out.print(CYAN + "  Enter surname (or part): " + RESET);
        String search = scanner.nextLine().trim();
        if (search.isEmpty()) { System.out.println(RED + "  No input given." + RESET); return; }
 
        int driverId = pickDriver(search);
        if (driverId == -1) return;
 
        printRunning();
        String sql =
            "SELECT driverId, code, forename, surname, dob, nationality " +
            "FROM drivers WHERE driverId = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, driverId);
            printResults(ps.executeQuery(),
                new String[]{"ID", "Code", "First",  "Last",   "DOB",   "Nationality"},
                new int[]   {5,    4,      12,       15,       12,      15});
        } catch (SQLException e) { sqlError(e); }
    }
 
    private static void queryDriverWins() {
        printQueryHeader("All Wins for a Driver");
        System.out.print(CYAN + "  Enter driver surname (or part): " + RESET);
        String search = scanner.nextLine().trim();
        if (search.isEmpty()) { System.out.println(RED + "  No input given." + RESET); return; }
 
        int driverId = pickDriver(search);
        if (driverId == -1) return;
 
        printRunning();
        String sql =
            "SELECT ra.year, ra.name AS race, ci.name AS circuit, res.time, res.points " +
            "FROM results res " +
            "JOIN races ra    ON res.raceId   = ra.raceId " +
            "JOIN circuits ci ON ra.circuitId = ci.circuitId " +
            "WHERE res.driverId = ? AND res.positionOrder = 1 " +
            "ORDER BY ra.year, ra.round";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, driverId);
            printResults(ps.executeQuery(),
                new String[]{"Year", "Race",                    "Circuit",           "Time",  "Pts"},
                new int[]   {5,      30,                        30,                  12,      5});
        } catch (SQLException e) { sqlError(e); }
    }
 
    private static void queryDriverCareerPoints() {
        printQueryHeader("Driver Career Points Summary");
        System.out.print(CYAN + "  Enter driver surname (or part): " + RESET);
        String search = scanner.nextLine().trim();
        if (search.isEmpty()) { System.out.println(RED + "  No input given." + RESET); return; }
 
        int driverId = pickDriver(search);
        if (driverId == -1) return;
 
        printRunning();
        String sql =
            "SELECT d.forename, d.surname, " +
            "       SUM(res.points) AS total_points, " +
            "       COUNT(CASE WHEN res.positionOrder = 1 THEN 1 END) AS wins, " +
            "       COUNT(DISTINCT ra.year) AS seasons " +
            "FROM results res " +
            "JOIN drivers d ON res.driverId = d.driverId " +
            "JOIN races ra  ON res.raceId   = ra.raceId " +
            "WHERE res.driverId = ? " +
            "GROUP BY d.driverId, d.forename, d.surname";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, driverId);
            printResults(ps.executeQuery(),
                new String[]{"First",  "Last",   "Total Pts", "Wins", "Seasons"},
                new int[]   {12,       15,        10,          5,      7});
        } catch (SQLException e) { sqlError(e); }
    }
 
    private static void queryConstructorStandings() {
        printQueryHeader("Constructor Standings for a Season");
        String year = pickYear();
        if (year == null) return;
 
        printRunning();
        String sql =
            "SELECT con.name AS constructor, SUM(res.points) AS points, " +
            "       COUNT(CASE WHEN res.positionOrder = 1 THEN 1 END) AS wins " +
            "FROM results res " +
            "JOIN constructors con ON res.constructorId = con.constructorId " +
            "JOIN races ra         ON res.raceId        = ra.raceId " +
            "WHERE ra.year = ? " +
            "GROUP BY con.constructorId, con.name " +
            "ORDER BY points DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, Integer.parseInt(year));
            printResults(ps.executeQuery(),
                new String[]{"Constructor",    "Points", "Wins"},
                new int[]   {25,               8,        5});
        } catch (SQLException e) { sqlError(e); }
    }
 
    private static void queryConstructorDrivers() {
        printQueryHeader("All Drivers for a Constructor");
        int constructorId = pickConstructor();
        if (constructorId == -1) return;
 
        printRunning();
        String sql =
            "SELECT DISTINCT d.forename, d.surname, d.nationality, ra.year " +
            "FROM results res " +
            "JOIN drivers d ON res.driverId = d.driverId " +
            "JOIN races ra  ON res.raceId   = ra.raceId " +
            "WHERE res.constructorId = ? " +
            "ORDER BY ra.year, d.surname";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, constructorId);
            printResults(ps.executeQuery(),
                new String[]{"First",  "Last",   "Nationality", "Year"},
                new int[]   {12,       15,        15,            5});
        } catch (SQLException e) { sqlError(e); }
    }
 
    private static void queryRaceResults() {
        printQueryHeader("Race Results");
        String year = pickYear();
        if (year == null) return;
 
        int raceId = pickRace(year);
        if (raceId == -1) return;
 
        printRunning();
        String sql =
            "SELECT TOP 25 res.positionOrder AS pos, " +
            "       d.forename + ' ' + d.surname AS driver, " +
            "       con.name AS constructor, res.points, res.laps, " +
            "       res.time, s.statusText " +
            "FROM results res " +
            "JOIN drivers d        ON res.driverId      = d.driverId " +
            "JOIN constructors con ON res.constructorId = con.constructorId " +
            "JOIN status s         ON res.statusId      = s.statusId " +
            "WHERE res.raceId = ? " +
            "ORDER BY res.positionOrder";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, raceId);
            printResults(ps.executeQuery(),
                new String[]{"Pos", "Driver",    "Constructor",        "Pts", "Laps", "Time",  "Status"},
                new int[]   {3,     22,           20,                   4,     4,      14,       12});
        } catch (SQLException e) { sqlError(e); }
    }
 
    private static void queryCircuitRaces() {
        printQueryHeader("All Races at a Circuit");
        int circuitId = pickCircuit();
        if (circuitId == -1) return;
 
        printRunning();
        String sql =
            "SELECT ra.year, ra.round, ra.name AS race, ra.date " +
            "FROM races ra " +
            "WHERE ra.circuitId = ? " +
            "ORDER BY ra.year DESC, ra.round";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, circuitId);
            printResults(ps.executeQuery(),
                new String[]{"Year", "Rnd", "Race",                    "Date"},
                new int[]   {5,      4,     35,                        12});
        } catch (SQLException e) { sqlError(e); }
    }
 
    private static void queryFastestLaps() {
        printQueryHeader("Fastest Lap Holders for a Season");
        String year = pickYear();
        if (year == null) return;
 
        printRunning();
        String sql =
            "SELECT ra.round, ra.name AS race, " +
            "       d.forename + ' ' + d.surname AS driver, " +
            "       res.fastestLapTime, res.fastestLapSpeed " +
            "FROM results res " +
            "JOIN races ra  ON res.raceId   = ra.raceId " +
            "JOIN drivers d ON res.driverId = d.driverId " +
            "WHERE ra.year = ? AND res.rank = 1 " +
            "ORDER BY ra.round";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, Integer.parseInt(year));
            printResults(ps.executeQuery(),
                new String[]{"Rnd", "Race",                    "Driver",    "Fastest Lap", "Speed"},
                new int[]   {3,     35,                        22,          12,            10});
        } catch (SQLException e) { sqlError(e); }
    }
 
    private static void queryPitStops() {
        printQueryHeader("Pit Stop Summary for a Race");
        String year = pickYear();
        if (year == null) return;
 
        int raceId = pickRace(year);
        if (raceId == -1) return;
 
        printRunning();
        String sql =
            "SELECT d.forename + ' ' + d.surname AS driver, " +
            "       ps.stop, ps.lap, ps.time, " +
            "       CAST(ps.milliseconds AS FLOAT) / 1000.0 AS seconds " +
            "FROM pit_stops ps " +
            "JOIN drivers d ON ps.driverId = d.driverId " +
            "WHERE ps.raceId = ? " +
            "ORDER BY ps.milliseconds";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, raceId);
            printResults(ps.executeQuery(),
                new String[]{"Driver",    "Stop#", "Lap", "Time",  "Duration (s)"},
                new int[]   {22,           5,       4,     10,      13});
        } catch (SQLException e) { sqlError(e); }
    }
 
    // ---------------------------------------------------------------
    // Delete / Repopulate
    // ---------------------------------------------------------------
 
    private static void confirmAndDeleteAll() {
        String div = RED + "=".repeat(76) + RESET;
        System.out.println("\n" + div);
        System.out.println(centerText(YELLOW + "CLEAR DATABASE" + RESET, 76));
        System.out.println(div);
        System.out.println(RED + "\n  WARNING: This will DELETE ALL ROWS from every table.\n" + RESET);
        System.out.print(CYAN + "  Type YES to confirm: " + RESET);
        if (!"YES".equals(scanner.nextLine().trim())) {
            System.out.println(YELLOW + "  Cancelled." + RESET);
            return;
        }
        String[] tables = {
            "sprint_results", "lap_times", "pit_stops", "qualifying",
            "results", "races", "constructors", "drivers", "circuits", "status"
        };
        try (Statement st = conn.createStatement()) {
            for (String table : tables) {
                st.executeUpdate("DELETE FROM " + table);
                System.out.println(YELLOW + "  Cleared: " + table + RESET);
            }
            conn.commit();
            System.out.println(RED + "\n  All data deleted. Type H for Menu." + RESET);
        } catch (SQLException e) { sqlError(e); }
    }
 
    private static void repopulate() {
    String div = RED + "=".repeat(76) + RESET;
    System.out.println("\n" + div);
    System.out.println(centerText(YELLOW + "SEED DATABASE" + RESET, 76));
    System.out.println(div);
    System.out.print(CYAN + "\n  Enter path to SQL file [data.sql]: " + RESET);
    String path = scanner.nextLine().trim();
    if (path.isEmpty()) path = "data.sql";

    System.out.println(YELLOW + "\n  Loading from: " + path + RESET);
    System.out.println(YELLOW + "  This may take a few minutes...\n" + RESET);

    try (BufferedReader br = new BufferedReader(new FileReader(path));
         Statement st = conn.createStatement()) {

        String line;
        int count = 0;
        while ((line = br.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty() || line.startsWith("--")) continue;
            st.addBatch(line); // read batches for faster processing
            count++;
            if (count % 2000 == 0) {
                st.executeBatch();
                System.out.println(YELLOW + "  Inserted " + count + " rows..." + RESET);
            }
        }
        st.executeBatch(); // flush remainder
        conn.commit();
        System.out.println(CYAN + "\n  Done. " + count + " statements executed." + RESET);

    } catch (Exception e) {
        System.err.println(RED + "  Error: " + e.getMessage() + RESET);
    }
}
 
    // ---------------------------------------------------------------
    // Display helpers
    // ---------------------------------------------------------------
 
    private static void printQueryHeader(String title) {
        String div = RED + "-".repeat(76) + RESET;
        System.out.println("\n" + div);
        System.out.println(centerText(YELLOW + title + RESET, 76));
        System.out.println(div);
    }
 
    private static void runQuery(String sql, String[] headers, int[] widths) {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            printResults(ps.executeQuery(), headers, widths);
        } catch (SQLException e) { sqlError(e); }
    }
 
    private static void printResults(ResultSet rs, String[] headers, int[] widths)
            throws SQLException {
 
        StringBuilder sep = new StringBuilder();
        for (int i = 0; i < headers.length; i++)
            sep.append(RED).append("-".repeat(widths[i])).append("  ").append(RESET);
 
        StringBuilder headerLine = new StringBuilder();
        for (int i = 0; i < headers.length; i++)
            headerLine.append(CYAN).append(padRight(headers[i], widths[i])).append(RESET).append("  ");
 
        System.out.println();
        System.out.println(headerLine);
        System.out.println(sep);
 
        int rowNum = 0, total = 0;
        while (rs.next()) {
            StringBuilder row = new StringBuilder();
            for (int i = 0; i < headers.length; i++) {
                Object v   = rs.getObject(i + 1);
                String val = (v == null) ? "-" : v.toString();
                if (val.length() > widths[i]) val = val.substring(0, widths[i] - 1) + "~";
                row.append(YELLOW).append(padRight(val, widths[i])).append(RESET).append("  ");
            }
            System.out.println(row);
            rowNum++;
            total++;
 
            if (rowNum == PAGE_SIZE) {
                System.out.print(RED + "-- Press Enter for more, Q to stop -- " + RESET);
                if ("Q".equalsIgnoreCase(scanner.nextLine().trim())) break;
                System.out.println(headerLine);
                System.out.println(sep);
                rowNum = 0;
            }
        }
        rs.close();
        System.out.println(sep);
        System.out.println(CYAN + "  " + total + " row(s) returned."  + RESET);
    }
 
    private static String padRight(String s, int width) {
        if (s.length() >= width) return s.substring(0, width);
        return s + " ".repeat(width - s.length());
    }
 
    // ---------------------------------------------------------------
    // Connection
    // ---------------------------------------------------------------
 
    private static void quitProgram() {
        try { if (conn != null) conn.close(); } catch (SQLException ignored) {}
        System.out.println(YELLOW + "\nGoodbye." + RESET);
        System.exit(0);
    }
 
    private static Connection openConnection() {
        Properties prop = new Properties();
        try (FileInputStream fis = new FileInputStream(CONFIG_FILE)) {
            prop.load(fis);
        } catch (IOException e) {
            System.err.println(RED + "Cannot read " + CONFIG_FILE + RESET);
            return null;
        }
        String username = prop.getProperty("username");
        String password = prop.getProperty("password");
        String url = "jdbc:sqlserver://" + SERVER + ";"
                   + "database=" + DATABASE + ";"
                   + "user=" + username + ";"
                   + "password=" + password + ";"
                   + "encrypt=false;trustServerCertificate=false;loginTimeout=30;";
        try {
            System.out.println(YELLOW + "Connecting to database..." + RESET);
            Connection c = DriverManager.getConnection(url);
            System.out.println(CYAN + "Connected.\n" + RESET);
            return c;
        } catch (SQLException e) {
            System.err.println(RED + "Connection failed: " + e.getMessage() + RESET);
            return null;
        }
    }
 
    private static void sqlError(SQLException e) {
        System.err.println(RED + "  SQL Error: " + e.getMessage() + RESET);
    }
}