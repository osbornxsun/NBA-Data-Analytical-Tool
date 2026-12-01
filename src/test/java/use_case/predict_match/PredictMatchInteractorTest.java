package use_case.predict_match;

import entity.MatchPrediction;
import entity.SeasonTeam;
import entity.predictionDecorators.StatFactor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import use_case.DataAccessException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static testutil.StatsBuilder.stats;

/**
 * The interactor with hand-written fakes for both data access interfaces and the presenter.
 * No network, no files, no Swing.
 */
class PredictMatchInteractorTest {

  private static final LocalDate FEB_2025 = LocalDate.of(2025, 2, 10);

  /** Behaves like ApiTeamDataAccessObject: null when not found, exception when offline. */
  static class FakeTeamDao implements PredictMatchDataAccessInterface {
    final Map<String, SeasonTeam> teams = new HashMap<>();
    final List<String> requestedNames = new ArrayList<>();
    final List<Integer> requestedSeasons = new ArrayList<>();
    DataAccessException failWith;

    void add(SeasonTeam team) {
      teams.put(team.getName(), team);
    }

    @Override
    public SeasonTeam getSeasonTeam(String name, int season) throws DataAccessException {
      requestedNames.add(name);
      requestedSeasons.add(season);
      if (failWith != null) {
        throw failWith;
      }
      return teams.get(name);
    }
  }

  static class FakeHistoryDao implements PredictionHistoryDataAccessInterface {
    final List<MatchPrediction> saved = new ArrayList<>();

    @Override
    public void save(MatchPrediction prediction) {
      saved.add(prediction);
    }

    @Override
    public List<MatchPrediction> loadRecent(int limit) {
      List<MatchPrediction> recent = new ArrayList<>();
      for (int i = saved.size() - 1; i >= 0 && recent.size() < limit; i--) {
        recent.add(saved.get(i));
      }
      return recent;
    }
  }

  static class RecordingPresenter implements PredictMatchOutputBoundary {
    PredictMatchOutputData success;
    String error;
    List<String> history;
    int calls;

    @Override public void prepareSuccessView(PredictMatchOutputData o) { success = o; calls++; }
    @Override public void prepareFailView(String e) { error = e; calls++; }
    @Override public void prepareHistoryView(List<String> h) { history = h; calls++; }
  }

  private FakeTeamDao teamDao;
  private FakeHistoryDao historyDao;
  private RecordingPresenter presenter;
  private PredictMatchInteractor interactor;

  @BeforeEach
  void setUp() {
    teamDao = new FakeTeamDao();
    historyDao = new FakeHistoryDao();
    presenter = new RecordingPresenter();
    interactor = new PredictMatchInteractor(teamDao, historyDao, presenter);

    // +10 and -8 points per game over 10 games.
    teamDao.add(stats().plusMinus(100).team(2, "Boston Celtics", 2024));
    teamDao.add(stats().plusMinus(-80).team(41, "Washington Wizards", 2024));
  }

  private static PredictMatchInputData input(String home, String away, LocalDate date, Set<StatFactor> factors) {
    return new PredictMatchInputData(home, away, date, factors);
  }

  private static PredictMatchInputData celticsHostWizards(StatFactor... factors) {
    EnumSet<StatFactor> set = EnumSet.noneOf(StatFactor.class);
    set.addAll(List.of(factors));
    return input("Boston Celtics", "Washington Wizards", FEB_2025, set);
  }

  /** Kept in the outer class so it also works on Java versions before 16. */
  static Stream<Arguments> invalidInputs() {
    Set<StatFactor> one = EnumSet.of(StatFactor.HOME_COURT);
    return Stream.of(
        Arguments.of(input(null, "Washington Wizards", FEB_2025, one), "Please enter both team names."),
        Arguments.of(input("Boston Celtics", "", FEB_2025, one), "Please enter both team names."),
        Arguments.of(input("   ", "Washington Wizards", FEB_2025, one), "Please enter both team names."),
        Arguments.of(input("Boston Celtics", " boston celtics ", FEB_2025, one),
            "Please choose two different teams."),
        Arguments.of(input("Boston Celtics", "Washington Wizards", null, one), "Please choose a match date."),
        Arguments.of(input("Boston Celtics", "Washington Wizards", FEB_2025, Set.of()),
            "Select at least one factor for the model to consider."));
  }

  @Nested
  class Validation {

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("use_case.predict_match.PredictMatchInteractorTest#invalidInputs")
    void rejectsBadInputBeforeCallingTheApi(PredictMatchInputData bad, String expectedMessage) {
      interactor.execute(bad);
      assertEquals(expectedMessage, presenter.error);
      assertNull(presenter.success);
      assertTrue(teamDao.requestedNames.isEmpty(), "no API calls for invalid input");
      assertTrue(historyDao.saved.isEmpty());
    }
  }

  @Nested
  class SeasonSelection {

    @ParameterizedTest(name = "{0} is in the {1} season")
    @CsvSource({
        "2025-10-01, 2025",  // first day of October starts the new season
        "2025-09-30, 2024",  // last day of September is still the old one
        "2025-12-31, 2025",
        "2026-01-01, 2025",
        "2026-06-20, 2025",  // the Finals belong to the season that started the previous October
    })
    void mapsDatesToApiSeasons(LocalDate date, int expectedSeason) {
      assertEquals(expectedSeason, PredictMatchInteractor.seasonFor(date));
    }

    @Test
    void asksTheDataAccessForThatSeason() {
      interactor.execute(celticsHostWizards(StatFactor.HOME_COURT));
      assertEquals(List.of(2024, 2024), teamDao.requestedSeasons);
    }
  }

  @Nested
  class Success {

    @Test
    void predictsFromTheSelectedFactors() {
      interactor.execute(celticsHostWizards(StatFactor.POINT_DIFFERENTIAL, StatFactor.HOME_COURT));

      assertNull(presenter.error);
      PredictMatchOutputData out = presenter.success;
      // (10 - -8) + 2.5 home court
      assertEquals(20.5, out.getExpectedHomeMargin(), 1e-9);
      assertTrue(out.getHomeWinProbability() > 0.9);
      assertEquals(1.0, out.getHomeWinProbability() + out.getAwayWinProbability(), 1e-12);
      assertEquals("Baseline + Point differential + Home court", out.getModelDescription());
      assertEquals(2024, out.getSeasonUsed());
      assertEquals(FEB_2025, out.getMatchDate());
    }

    @Test
    void usesTheApisTeamNamesInTheResult() {
      teamDao.teams.put("celtics", teamDao.teams.get("Boston Celtics"));
      interactor.execute(input("celtics", "Washington Wizards", FEB_2025, EnumSet.of(StatFactor.HOME_COURT)));
      assertEquals("Boston Celtics", presenter.success.getHomeTeam());
    }

    @Test
    void trimsNamesBeforeLookingThemUp() {
      interactor.execute(input("  Boston Celtics ", "Washington Wizards\t", FEB_2025,
          EnumSet.of(StatFactor.HOME_COURT)));
      assertEquals(List.of("Boston Celtics", "Washington Wizards"), teamDao.requestedNames);
      assertNull(presenter.error);
    }

    @Test
    void savesExactlyWhatItShows() {
      interactor.execute(celticsHostWizards(StatFactor.POINT_DIFFERENTIAL));
      assertEquals(1, historyDao.saved.size());
      MatchPrediction saved = historyDao.saved.get(0);
      assertEquals(presenter.success.getHomeWinProbability(), saved.getHomeWinProbability(), 1e-12);
      assertEquals(presenter.success.getModelDescription(), saved.getModelDescription());
      assertEquals(FEB_2025, saved.getMatchDate());
    }

    @Test
    void resultIncludesUpdatedHistoryNewestFirst() {
      interactor.execute(celticsHostWizards(StatFactor.HOME_COURT));
      interactor.execute(input("Washington Wizards", "Boston Celtics", FEB_2025, EnumSet.of(StatFactor.HOME_COURT)));
      List<String> history = presenter.success.getHistory();
      assertEquals(2, history.size());
      assertTrue(history.get(0).startsWith("2025-02-10: Washington Wizards"), history.get(0));
    }

    @Test
    void historyIsCappedAtTenEntries() {
      for (int i = 0; i < 12; i++) {
        interactor.execute(celticsHostWizards(StatFactor.HOME_COURT));
      }
      assertEquals(PredictMatchInteractor.HISTORY_SIZE, presenter.success.getHistory().size());
      assertEquals(12, historyDao.saved.size(), "everything is saved; only the display is capped");
    }

    @Test
    void historyLineShowsDateTeamsPercentagesAndModel() {
      interactor.execute(celticsHostWizards(StatFactor.HOME_COURT));
      // home court only: margin 2.5 -> 58.8% / 41.2%
      assertEquals("2025-02-10: Boston Celtics 59% vs Washington Wizards 41%  [Baseline + Home court]",
          presenter.success.getHistory().get(0));
    }
  }

  @Nested
  class Failures {

    @Test
    void unknownHomeTeamIsNamedInTheMessage() {
      interactor.execute(input("Seattle SuperSonics", "Washington Wizards", FEB_2025,
          EnumSet.of(StatFactor.HOME_COURT)));
      assertEquals("No stats found for \"Seattle SuperSonics\" in the 2024-25 season. "
          + "Use the full team name, e.g. \"Boston Celtics\".", presenter.error);
    }

    @Test
    void unknownAwayTeamIsNamedInTheMessage() {
      interactor.execute(input("Boston Celtics", "Celts", FEB_2025, EnumSet.of(StatFactor.HOME_COURT)));
      assertTrue(presenter.error.contains("\"Celts\""), presenter.error);
    }

    @Test
    void apiErrorMessageIsPassedThroughAndNothingIsSaved() {
      teamDao.failWith = new DataAccessException("Could not load data from the API.", null);
      interactor.execute(celticsHostWizards(StatFactor.HOME_COURT));
      assertEquals("Could not load data from the API.", presenter.error);
      assertNull(presenter.success);
      assertTrue(historyDao.saved.isEmpty());
    }

    @Test
    void twoNamesForTheSameTeamAreRejected() {
      teamDao.teams.put("Celtics", teamDao.teams.get("Boston Celtics"));
      interactor.execute(input("Boston Celtics", "Celtics", FEB_2025, EnumSet.of(StatFactor.HOME_COURT)));
      assertEquals("Both names refer to the same team: Boston Celtics", presenter.error);
      assertTrue(historyDao.saved.isEmpty());
    }

    @Test
    void presenterIsCalledExactlyOncePerRequest() {
      interactor.execute(input("Seattle SuperSonics", "Washington Wizards", FEB_2025,
          EnumSet.of(StatFactor.HOME_COURT)));
      assertEquals(1, presenter.calls);
    }
  }

  @Nested
  class LoadHistory {

    @Test
    void emptyWhenNothingSavedYet() {
      interactor.loadHistory();
      assertTrue(presenter.history.isEmpty());
      assertTrue(teamDao.requestedNames.isEmpty(), "loading history never calls the API");
    }

    @Test
    void showsPreviouslySavedPredictions() {
      historyDao.save(new MatchPrediction("Boston Celtics", "Washington Wizards", FEB_2025, 0.8, "Baseline"));
      interactor.loadHistory();
      assertEquals(List.of("2025-02-10: Boston Celtics 80% vs Washington Wizards 20%  [Baseline]"),
          presenter.history);
    }
  }
}
