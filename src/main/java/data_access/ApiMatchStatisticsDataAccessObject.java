package data_access;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import entity.BoxScore;
import entity.Game;
import use_case.DataAccessException;
import use_case.match_statistics.MatchStatisticsDataAccessInterface;

public final class ApiMatchStatisticsDataAccessObject
        implements MatchStatisticsDataAccessInterface {

    private static final int REGULATION_PERIODS = 4;
    private static final String ID_KEY = "id";
    private static final String HOME_KEY = "home";
    private static final String VISITORS_KEY = "visitors";
    private static final String NAME_KEY = "name";

    private final ApiGateway api;

    public ApiMatchStatisticsDataAccessObject(ApiGateway api) {
        this.api = api;
    }

    @Override
    public List<Game> getGamesForTeam(int teamId, int season) throws IOException {
        return parseGames(fetch("/games?team=" + teamId + "&season=" + season + "&league=standard"));
    }

    @Override
    public Optional<BoxScore> getBoxScore(int gameId) throws IOException {
        JSONArray games = fetch("/games?id=" + gameId);
        if (games.isEmpty()) {
            return Optional.empty();
        }
        JSONArray statistics = fetch("/games/statistics?id=" + gameId);
        return parseBoxScore(gameId, games, statistics);
    }

    private JSONArray fetch(String path) throws IOException {
        try {
            return api.get(path);
        }
        catch (DataAccessException | JSONException exception) {
            throw new IOException("Could not load NBA game data.", exception);
        }
    }

    static Optional<BoxScore> parseBoxScore(int gameId, JSONArray games, JSONArray statistics)
            throws IOException {
        try {
            JSONObject game = games.optJSONObject(0);
            if (game == null || game.getInt(ID_KEY) != gameId) {
                return Optional.empty();
            }
            Map<Integer, JSONObject> totals = new HashMap<>();
            for (int i = 0; i < statistics.length(); i++) {
                JSONObject row = statistics.getJSONObject(i);
                JSONArray entries = row.optJSONArray("statistics");
                if (entries != null && entries.optJSONObject(0) != null) {
                    totals.put(row.getJSONObject("team").getInt(ID_KEY), entries.getJSONObject(0));
                }
            }
            JSONObject teams = game.getJSONObject("teams");
            JSONObject scores = game.optJSONObject("scores", new JSONObject());
            JSONObject away = scores.optJSONObject(VISITORS_KEY, new JSONObject());
            JSONObject home = scores.optJSONObject(HOME_KEY, new JSONObject());
            JSONArray awayLine = away.optJSONArray("linescore", new JSONArray());
            JSONArray homeLine = home.optJSONArray("linescore", new JSONArray());
            int periods = Math.max(REGULATION_PERIODS, Math.max(awayLine.length(), homeLine.length()));
            periods = Math.max(periods, game.optJSONObject("periods", new JSONObject()).optInt("current", 0));
            return Optional.of(new BoxScore(
                    teamScore(teams.getJSONObject(VISITORS_KEY), away, awayLine, totals, periods),
                    teamScore(teams.getJSONObject(HOME_KEY), home, homeLine, totals, periods)));
        }
        catch (JSONException exception) {
            throw new IOException("Could not read the NBA box score.", exception);
        }
    }

    private static BoxScore.Team teamScore(JSONObject team, JSONObject score, JSONArray line,
                                          Map<Integer, JSONObject> totals, int periods) {
        JSONObject stats = totals.getOrDefault(team.getInt(ID_KEY), new JSONObject());
        List<Integer> points = new ArrayList<>();
        for (int period = 0; period < periods; period++) {
            points.add(line.optIntegerObject(period, null));
        }
        return new BoxScore.Team(team.optString(NAME_KEY, "Unavailable"),
                score.optIntegerObject("points", null), points,
                stats.optIntegerObject("totReb", null), stats.optIntegerObject("assists", null),
                stats.optIntegerObject("steals", null));
    }

    private static List<Game> parseGames(JSONArray rows) throws IOException {
        try {
            List<Game> games = new ArrayList<>();
            for (int index = 0; index < rows.length(); index++) {
                JSONObject row = rows.getJSONObject(index);
                JSONObject teams = row.getJSONObject("teams");
                String start = row.getJSONObject("date").getString("start");

                games.add(new Game(
                        row.getInt(ID_KEY),
                        OffsetDateTime.parse(start).toLocalDate(),
                        teams.getJSONObject(HOME_KEY).getString(NAME_KEY),
                        teams.getJSONObject(VISITORS_KEY).getString(NAME_KEY),
                        row.getJSONObject("status").getString("long")
                ));
            }
            return games;
        }
        catch (JSONException | DateTimeParseException exception) {
            System.err.println("Match Statistics game list could not be parsed: "
                    + exception.getClass().getSimpleName());
            throw new IOException("Could not read the NBA game data.", exception);
        }
    }
}
