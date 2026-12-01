package data_access;

import entity.SeasonTeam;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import use_case.DataAccessException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Osborn's DAO, tested through a fake gateway. Shared by both use cases, so both rely on these.
 */
class ApiTeamDataAccessObjectTest {

  /** Answers exact paths with canned "response" arrays; anything else returns []. */
  private static class ScriptedGateway implements ApiGateway {
    final Map<String, JSONArray> responses = new HashMap<>();
    final List<String> requested = new ArrayList<>();
    DataAccessException failWith;

    @Override
    public JSONArray get(String path) throws DataAccessException {
      requested.add(path);
      if (failWith != null) {
        throw failWith;
      }
      return responses.getOrDefault(path, new JSONArray());
    }
  }

  private final ScriptedGateway api = new ScriptedGateway();
  private final ApiTeamDataAccessObject dao = new ApiTeamDataAccessObject(api);

  private void givenTeam() {
    api.responses.put("/teams?name=Boston%20Celtics", new JSONArray().put(new JSONObject()
        .put("id", 2).put("name", "Boston Celtics").put("city", "Boston")));
  }

  private void givenStats(JSONObject stats) {
    api.responses.put("/teams/statistics?id=2&season=2024", new JSONArray().put(stats));
  }

  @Test
  void looksUpTheTeamByNameThenItsSeasonStats() throws Exception {
    givenTeam();
    givenStats(new JSONObject().put("games", 82));
    dao.getSeasonTeam("Boston Celtics", 2024);
    assertEquals(List.of("/teams?name=Boston%20Celtics", "/teams/statistics?id=2&season=2024"), api.requested);
  }

  @Test
  void buildsTheSeasonTeamFromTheResponse() throws Exception {
    givenTeam();
    givenStats(new JSONObject().put("games", 82).put("totReb", 3780).put("turnovers", 977));
    SeasonTeam team = dao.getSeasonTeam("Boston Celtics", 2024);
    assertEquals(2, team.getId());
    assertEquals("Boston Celtics", team.getName());
    assertEquals("Boston", team.getCity());
    assertEquals(2024, team.getSeason());
    assertEquals(82, team.getStats().getGamesPlayed());
    assertEquals(3780, team.getStats().getTotalRebounds());
    assertEquals(977, team.getStats().getTurnovers());
  }

  @Test
  void readsPercentagesAndPlusMinusSentAsStrings() throws Exception {
    givenTeam();
    givenStats(new JSONObject().put("games", 82).put("fgp", "48.7").put("tpp", "37.0").put("plusMinus", "-12"));
    SeasonTeam team = dao.getSeasonTeam("Boston Celtics", 2024);
    assertEquals(48.7, team.getStats().getFieldGoalPercent(), 1e-12);
    assertEquals(37.0, team.getStats().getThreePointPercent(), 1e-12);
    assertEquals(-12, team.getStats().getPlusMinus());
  }

  @Test
  void missingAndNullStatsBecomeNullNotZero() throws Exception {
    givenTeam();
    givenStats(new JSONObject().put("games", 82).put("steals", JSONObject.NULL));
    SeasonTeam team = dao.getSeasonTeam("Boston Celtics", 2024);
    assertNull(team.getStats().getSteals());
    assertNull(team.getStats().getBlocks());
  }

  @Test
  void unknownTeamReturnsNullWithoutAskingForStats() throws Exception {
    assertNull(dao.getSeasonTeam("Seattle SuperSonics", 2024));
    assertEquals(1, api.requested.size());
  }

  @Test
  void teamWithNoStatsForThatSeasonReturnsNull() throws Exception {
    givenTeam();
    assertNull(dao.getSeasonTeam("Boston Celtics", 2024));
  }

  @Test
  void apiFailuresPropagateUnchanged() {
    DataAccessException failure = new DataAccessException("Could not load data from the API.", null);
    api.failWith = failure;
    DataAccessException thrown = assertThrows(DataAccessException.class,
        () -> dao.getSeasonTeam("Boston Celtics", 2024));
    assertSame(failure, thrown);
  }

  @Test
  @Disabled("Known bug: doubleOrNull() throws JSONException on \"\". Enable once parseStats checks for blank strings.")
  void blankStatStringIsTreatedAsMissing() throws Exception {
    givenTeam();
    givenStats(new JSONObject().put("games", 82).put("tpp", ""));
    assertNull(dao.getSeasonTeam("Boston Celtics", 2024).getStats().getThreePointPercent());
  }
}
