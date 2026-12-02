package data_access;


import entity.BoxScore;
import entity.Game;
import use_case.match_statistics.MatchStatisticsDataAccessInterface;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import entity.Player;
import entity.PlayerGameStats;
import entity.SeasonTeam;
import entity.SeasonTeamStats;
import org.json.JSONArray;
import org.json.JSONObject;
import use_case.DataAccessException;
import use_case.compare_players.ComparePlayersDataAccessInterface;
import use_case.predict_match.PredictMatchDataAccessInterface;
import use_case.teamstatsrepresentation.TeamStatsRepDataAccessInterface;
import entity.MvpCandidate;
import use_case.predict_mvp.NextGame;
import use_case.predict_mvp.PredictMvpDataAccessInterface;

public class ApiTeamDataAccessObject implements TeamStatsRepDataAccessInterface, PredictMatchDataAccessInterface,
        MatchStatisticsDataAccessInterface, ComparePlayersDataAccessInterface, PredictMvpDataAccessInterface {

    private final ApiGateway api;
    private final ApiMatchStatisticsDataAccessObject matchStatistics;
    private final ApiPlayerDataAccessObject players;
    private final ApiMvpDataAccessObject mvpData;

    public ApiTeamDataAccessObject(ApiGateway api) {
        this.api = api;
        this.matchStatistics = new ApiMatchStatisticsDataAccessObject(api);
        this.players = new ApiPlayerDataAccessObject(api);
        this.mvpData = new ApiMvpDataAccessObject(api);
    }

    // Use case 3: Predict MVP (Quinton) -- forwards to ApiMvpDataAccessObject.
    @Override
    public Integer findTeamId(String teamName) throws DataAccessException {
        return mvpData.findTeamId(teamName);
    }

    @Override
    public NextGame findNextGame(int teamId1, int teamId2) throws DataAccessException {
        return mvpData.findNextGame(teamId1, teamId2);
    }

    @Override
    public List<MvpCandidate> getPlayerAverages(int teamId, String teamName) throws DataAccessException {
        return mvpData.getPlayerAverages(teamId, teamName);
    }

    // Use case 4: Player Card Comparison -- delegates to ApiPlayerDataAccessObject.
    @Override
    public List<Player> searchPlayers(String name) throws DataAccessException {
        return players.searchPlayers(name);
    }

    @Override
    public List<PlayerGameStats> getSeasonGameStats(int playerId, int season) throws DataAccessException {
        return players.getSeasonGameStats(playerId, season);
    }

    @Override
    public List<Game> getGamesForTeam(int teamId, int season) throws IOException {
        return matchStatistics.getGamesForTeam(teamId, season);
    }

    @Override
    public Optional<BoxScore> getBoxScore(int gameId) throws IOException {
        return matchStatistics.getBoxScore(gameId);
    }

    @Override
    public SeasonTeam getSeasonTeam(String teamName, int season) throws DataAccessException {

        // get team info by teamName
        String name = teamName.replace(" ", "%20");
        JSONArray teams = api.get("/teams?name=" + name);


        if (teams.isEmpty()) {
            return null;
        }
        //get team id using what the api returns
        JSONObject team = teams.getJSONObject(0);
        int id = team.getInt("id");

        //build SeasonTeam entity which holds SeasonTeamStats
        JSONArray statsArray = api.get("/teams/statistics?id=" + id + "&season=" + season);
        if (statsArray.isEmpty()) {
            return null;
        }
        SeasonTeamStats stats = parseStats(statsArray.getJSONObject(0));

        return new SeasonTeam(id, team.getString("name"), team.optString("city", null), season, stats);

    }

    private static SeasonTeamStats parseStats(JSONObject s) {
        return new SeasonTeamStats(
                intOrNull(s, "games"),
                intOrNull(s, "points"),
                intOrNull(s, "fastBreakPoints"),
                intOrNull(s, "pointsInPaint"),
                intOrNull(s, "pointsOffTurnovers"),
                intOrNull(s, "secondChancePoints"),
                intOrNull(s, "fgm"),
                intOrNull(s, "fga"),
                doubleOrNull(s, "fgp"),
                intOrNull(s, "ftm"),
                intOrNull(s, "fta"),
                doubleOrNull(s, "ftp"),
                intOrNull(s, "tpm"),
                intOrNull(s, "tpa"),
                doubleOrNull(s, "tpp"),
                intOrNull(s, "offReb"),
                intOrNull(s, "defReb"),
                intOrNull(s, "totReb"),
                intOrNull(s, "assists"),
                intOrNull(s, "pFouls"),
                intOrNull(s, "steals"),
                intOrNull(s, "turnovers"),
                intOrNull(s, "blocks"),
                intOrNull(s, "plusMinus"),
                intOrNull(s, "biggestLead"),
                intOrNull(s, "longestRun"));
    }

    // Returns the value as an Integer, or null if the key is missing or null.
    private static Integer intOrNull(JSONObject o, String key) {
        if (o.isNull(key)) {
            return null;
        }
        return o.getInt(key);
    }

    // Returns the value as a Double, or null if the key is missing or null.
    private static Double doubleOrNull(JSONObject o, String key) {
        if (o.isNull(key)) {
            return null;
        }
        return o.getDouble(key);
    }

}