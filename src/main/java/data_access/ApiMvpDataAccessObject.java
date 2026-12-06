package data_access;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;

import entity.MvpCandidate;
import use_case.DataAccessException;
import use_case.predict_mvp.NextGame;
import use_case.predict_mvp.PredictMvpDataAccessInterface;

/**
 * Loads teams, games and player statistics from API-NBA for the Predict MVP use case.
 */
public class ApiMvpDataAccessObject implements PredictMvpDataAccessInterface {

    public static final int DEMO_SEASON = 2024;
    public static final LocalDate DEMO_TODAY = LocalDate.of(2024, 11, 1);

    private static final ZoneId NBA_TIME_ZONE = ZoneId.of("America/Toronto");

    private final ApiGateway api;
    private final int season;
    private final LocalDate today;

    /** Player averages per team id, so repeated lookups don't use up API requests. */
    private final Map<Integer, List<MvpCandidate>> playerAveragesCache = new HashMap<>();

    public ApiMvpDataAccessObject(ApiGateway api) {
        this(api, DEMO_SEASON, DEMO_TODAY);
    }

    public ApiMvpDataAccessObject(ApiGateway api, int season, LocalDate today) {
        this.api = api;
        this.season = season;
        this.today = today;
    }

    @Override
    public Integer findTeamId(String teamName) throws DataAccessException {
        String name = teamName.trim().replace(" ", "%20");

        // Exact full name first, e.g. "Toronto Raptors".
        JSONArray teams = api.get("/teams?name=" + name);
        if (teams.isEmpty()) {
            // Then a partial match, e.g. "Raptors".
            teams = api.get("/teams?search=" + name);
        }
        for (int i = 0; i < teams.length(); i++) {
            JSONObject team = teams.getJSONObject(i);
            if (team.optBoolean("nbaFranchise", false)) {
                return team.getInt("id");
            }
        }
        return null;
    }

    @Override
    public NextGame findNextGame(int teamId1, int teamId2) throws DataAccessException {
        JSONArray games = api.get("/games?h2h=" + teamId1 + "-" + teamId2 + "&season=" + season);

        NextGame next = null;
        for (int i = 0; i < games.length(); i++) {
            JSONObject game = games.getJSONObject(i);
            if (game.optInt("stage") < 2) {
                continue; // stage 1 is preseason
            }
            LocalDate date = Instant.parse(game.getJSONObject("date").getString("start"))
                    .atZone(NBA_TIME_ZONE).toLocalDate();
            if (!date.isAfter(today)) {
                continue; // already played
            }
            if (next == null || date.isBefore(next.getDate())) {
                JSONObject teams = game.getJSONObject("teams");
                next = new NextGame(
                        teams.getJSONObject("home").getString("name"),
                        teams.getJSONObject("visitors").getString("name"),
                        date);
            }
        }
        return next;
    }

    @Override
    public List<MvpCandidate> getPlayerAverages(int teamId, String teamName) throws DataAccessException {
        if (playerAveragesCache.containsKey(teamId)) {
            return playerAveragesCache.get(teamId);
        }

        // One line per player per game; add up points and games for each player.
        JSONArray lines = api.get("/players/statistics?team=" + teamId + "&season=" + season);
        Map<Integer, String> names = new LinkedHashMap<>();
        Map<Integer, Integer> totalPoints = new HashMap<>();
        Map<Integer, Integer> gamesPlayed = new HashMap<>();

        for (int i = 0; i < lines.length(); i++) {
            JSONObject line = lines.getJSONObject(i);
            if (line.isNull("points") || !playedMinutes(line.opt("min"))) {
                continue; // did not play
            }
            JSONObject player = line.getJSONObject("player");
            int playerId = player.getInt("id");
            names.put(playerId, player.optString("firstname", "") + " " + player.optString("lastname", ""));
            totalPoints.merge(playerId, line.getInt("points"), Integer::sum);
            gamesPlayed.merge(playerId, 1, Integer::sum);
        }

        List<MvpCandidate> candidates = new ArrayList<>();
        for (Map.Entry<Integer, String> entry : names.entrySet()) {
            int playerId = entry.getKey();
            int games = gamesPlayed.get(playerId);
            double pointsPerGame = (double) totalPoints.get(playerId) / games;
            candidates.add(new MvpCandidate(playerId, entry.getValue().trim(), teamName, pointsPerGame, games));
        }

        playerAveragesCache.put(teamId, candidates);
        return candidates;
    }

    /** True if the "min" field shows the player was on the court. */
    private static boolean playedMinutes(Object min) {
        if (!(min instanceof String)) {
            return min instanceof Number && ((Number) min).doubleValue() > 0;
        }
        String text = ((String) min).trim();
        if (text.isEmpty() || text.equals("-")) {
            return false;
        }
        try {
            return Double.parseDouble(text.split(":")[0]) > 0;
        }
        catch (NumberFormatException e) {
            return false;
        }
    }
}
