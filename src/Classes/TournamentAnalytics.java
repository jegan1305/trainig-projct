package Classes;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Extended analytics for Tournament Management and Schedule Management -
 * the two most-used features of the system. Rather than just listing rows
 * in a table (what TournamentList / ScheduleMatches already do), this class
 * aggregates that same data so it can be visualized on the new Analytics
 * Dashboard: totals, tournament status breakdown, matches scheduled per
 * tournament, matches per sport, and win counts per team.
 *
 * All queries reuse the existing DbConnection/UCanAccess plumbing so no new
 * dependencies or DB configuration are required.
 */
public class TournamentAnalytics {

    private static final String DB_URL = "jdbc:ucanaccess://project.accdb";

    public int totalTournaments;
    public int upcomingTournaments;
    public int ongoingTournaments;
    public int completedTournaments;

    public int totalScheduledMatches;
    public int totalRecordedResults;

    /** Sport type -> number of tournaments of that sport */
    public Map<String, Integer> tournamentsBySport = new LinkedHashMap<>();

    /** Tournament name -> number of matches scheduled under it */
    public Map<String, Integer> matchesByTournament = new LinkedHashMap<>();

    /** Team name -> number of recorded wins */
    public Map<String, Integer> winsByTeam = new LinkedHashMap<>();

    /** Department name -> number of scheduled matches */
    public Map<String, Integer> matchesByDepartment = new LinkedHashMap<>();

    public void load() {
        loadTournamentStats();
        loadScheduleStats();
        loadResultStats();
    }

    private void loadTournamentStats() {
        DbConnection db = new DbConnection(DB_URL);
        ResultSet rs = db.runSelect("SELECT * FROM tournament");
        SimpleDateFormat[] possibleFormats = {
            new SimpleDateFormat("yyyy-MM-dd"),
            new SimpleDateFormat("MM/dd/yyyy"),
            new SimpleDateFormat("dd/MM/yyyy")
        };
        Date today = new Date();
        try {
            while (rs != null && rs.next()) {
                totalTournaments++;
                String sport = safe(rs.getString("SportType"));
                tournamentsBySport.merge(sport, 1, Integer::sum);

                String startStr = rs.getString("StartDate");
                String endStr = rs.getString("EndDate");
                Date start = parseDate(startStr, possibleFormats);
                Date end = parseDate(endStr, possibleFormats);

                if (start != null && today.before(start)) {
                    upcomingTournaments++;
                } else if (end != null && today.after(end)) {
                    completedTournaments++;
                } else if (start != null || end != null) {
                    ongoingTournaments++;
                } else {
                    // Dates unavailable/unparseable - don't guess, just skip status bucket
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } catch (NullPointerException e) {
            e.printStackTrace();
        }
    }

    private void loadScheduleStats() {
        DbConnection db = new DbConnection(DB_URL);
        ResultSet rs = db.runSelect("SELECT * FROM schedule");
        try {
            while (rs != null && rs.next()) {
                totalScheduledMatches++;
                String tournament = safe(rs.getString("Tournament"));
                matchesByTournament.merge(tournament, 1, Integer::sum);
                String department = safe(rs.getString("Department"));
                matchesByDepartment.merge(department, 1, Integer::sum);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } catch (NullPointerException e) {
            e.printStackTrace();
        }
    }

    private void loadResultStats() {
        DbConnection db = new DbConnection(DB_URL);
        ResultSet rs = db.runSelect("SELECT * FROM results");
        try {
            while (rs != null && rs.next()) {
                totalRecordedResults++;
                String winner = safe(rs.getString("Winner"));
                winsByTeam.merge(winner, 1, Integer::sum);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } catch (NullPointerException e) {
            e.printStackTrace();
        }
    }

    /** Returns the top N entries of a map sorted by value, descending. */
    public static List<Map.Entry<String, Integer>> topN(Map<String, Integer> map, int n) {
        List<Map.Entry<String, Integer>> entries = new ArrayList<>(map.entrySet());
        entries.sort((a, b) -> b.getValue() - a.getValue());
        if (entries.size() > n) {
            return entries.subList(0, n);
        }
        return entries;
    }

    private static String safe(String s) {
        return (s == null || s.trim().isEmpty()) ? "Unspecified" : s.trim();
    }

    private static Date parseDate(String s, SimpleDateFormat[] formats) {
        if (s == null || s.trim().isEmpty()) {
            return null;
        }
        for (SimpleDateFormat f : formats) {
            try {
                f.setLenient(false);
                return f.parse(s.trim());
            } catch (ParseException ignored) {
                // try next format
            }
        }
        return null;
    }
}
