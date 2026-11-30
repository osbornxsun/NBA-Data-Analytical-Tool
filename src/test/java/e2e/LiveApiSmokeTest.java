package e2e;

import data_access.ApiClient;
import data_access.ApiTeamDataAccessObject;
import entity.SeasonTeam;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Talks to the REAL API-NBA. Skipped unless API_SPORTS_KEY is set, and excluded from
 * the normal build by its "live" tag, because it spends free-plan requests (2 per test).
 * Run it on purpose: mvn test -Dgroups=live
 */
@Tag("live")
class LiveApiSmokeTest {

  private ApiTeamDataAccessObject dao;

  @BeforeEach
  void requireKey() {
    String key = System.getenv("API_SPORTS_KEY");
    assumeTrue(key != null && !key.isBlank(), "API_SPORTS_KEY not set; skipping live test");
    dao = new ApiTeamDataAccessObject(new ApiClient(key));
  }

  @Test
  void realApiReturnsAFullSeasonForAKnownTeam() throws Exception {
    SeasonTeam celtics = dao.getSeasonTeam("Boston Celtics", 2024);
    assertNotNull(celtics, "team lookup by full name should work");
    assertEquals("Boston Celtics", celtics.getName());
    assertTrue(celtics.getStats().getGamesPlayed() >= 70, "a finished season has ~82 games");
    assertNotNull(celtics.getStats().getFieldGoalPercent());
  }

  /**
   * Settles the open question about plusMinus: a real team's average margin is between
   * about -15 and +15 per game. If this fails with values around 5x that, plusMinus is the
   * sum of player +/- and PointDifferentialDecorator.PLUS_MINUS_SCALE must be 5.0.
   */
  @Test
  void plusMinusIsOnTheTeamMarginScale() throws Exception {
    SeasonTeam celtics = dao.getSeasonTeam("Boston Celtics", 2024);
    double perGame = (double) celtics.getStats().getPlusMinus() / celtics.getStats().getGamesPlayed();
    assertTrue(Math.abs(perGame) < 20, "plusMinus per game was " + perGame);
  }
}
