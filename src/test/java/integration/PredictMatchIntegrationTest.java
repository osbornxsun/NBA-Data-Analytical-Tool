package integration;

import data_access.ApiTeamDataAccessObject;
import data_access.CachingApiGateway;
import data_access.FilePredictionHistoryDataAccessObject;
import interface_adapter.predict_match.PredictMatchController;
import interface_adapter.predict_match.PredictMatchPresenter;
import interface_adapter.predict_match.PredictMatchState;
import interface_adapter.predict_match.PredictMatchViewModel;
import org.json.JSONArray;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import testutil.FixtureApiGateway;
import use_case.predict_match.PredictMatchInteractor;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Controller -> Interactor -> real DAOs -> CachingApiGateway -> files on disk, and back
 * through the Presenter into the ViewModel. Only the network is replaced, by recorded
 * API responses in src/test/resources/api.
 */
@Tag("integration")
class PredictMatchIntegrationTest {

  private static final LocalDate MATCH_DATE = LocalDate.of(2025, 2, 10); // 2024-25 season
  private static final List<String> ALL_FACTORS = List.of("POINT_DIFFERENTIAL", "FIELD_GOAL_PCT",
      "THREE_POINT_PCT", "REBOUNDS", "TURNOVERS", "ASSISTS", "DEFENSE", "HOME_COURT");

  @TempDir
  Path dataDir;

  private FixtureApiGateway api;
  private PredictMatchViewModel viewModel;
  private PredictMatchController controller;

  @BeforeEach
  void startApp() {
    api = new FixtureApiGateway();
    wire();
  }

  /** Builds the slice the way the app does. Calling it again simulates restarting the app. */
  private void wire() {
    CachingApiGateway cached = new CachingApiGateway(api, dataDir.resolve("cache"), Duration.ofHours(12));
    viewModel = new PredictMatchViewModel(Map.of());
    controller = new PredictMatchController(new PredictMatchInteractor(
        new ApiTeamDataAccessObject(cached),
        new FilePredictionHistoryDataAccessObject(dataDir.resolve("predictions.json")),
        new PredictMatchPresenter(viewModel)));
  }

  @Test
  void fullPredictionFromRecordedApiData() {
    controller.execute("Boston Celtics", "Washington Wizards", MATCH_DATE, ALL_FACTORS);
    PredictMatchState state = viewModel.getState();

    assertNull(state.getError());
    assertEquals("Boston Celtics", state.getHomeTeam());
    assertEquals("Washington Wizards", state.getAwayTeam());
    assertTrue(state.getHomeProbabilityPercent() > 85,
        "Celtics (+9/game) at home should be heavy favourites, got " + state.getHomeProbabilityText());
    assertTrue(state.getSummary().startsWith("Boston Celtics favoured by"), state.getSummary());
    assertTrue(state.getSummary().endsWith("(using 2024-25 season stats)"), state.getSummary());
    assertEquals(List.of(
        "/teams?name=Boston%20Celtics", "/teams/statistics?id=2&season=2024",
        "/teams?name=Washington%20Wizards", "/teams/statistics?id=41&season=2024"), api.getRequests());
  }

  @Test
  void swappingHomeAndAwayOnlyMovesTheHomeCourtEdge() {
    controller.execute("Boston Celtics", "Washington Wizards", MATCH_DATE, List.of("HOME_COURT", "FIELD_GOAL_PCT"));
    int celticsAtHome = viewModel.getState().getHomeProbabilityPercent();
    controller.execute("Washington Wizards", "Boston Celtics", MATCH_DATE, List.of("HOME_COURT", "FIELD_GOAL_PCT"));
    int wizardsAtHome = viewModel.getState().getHomeProbabilityPercent();
    assertTrue(celticsAtHome > 50 && wizardsAtHome < 50);
    assertTrue(celticsAtHome + wizardsAtHome > 100, "home court helps whoever is at home");
  }

  @Test
  void predictionIsWrittenToDiskAsJson() throws Exception {
    controller.execute("Boston Celtics", "Washington Wizards", MATCH_DATE, List.of("HOME_COURT"));
    JSONArray saved = new JSONArray(Files.readString(dataDir.resolve("predictions.json")));
    assertEquals(1, saved.length());
    assertEquals("Boston Celtics", saved.getJSONObject(0).getString("home"));
    assertEquals("2025-02-10", saved.getJSONObject(0).getString("date"));
  }

  @Test
  void historyAndCacheSurviveARestartWithNoNetwork() {
    controller.execute("Boston Celtics", "Washington Wizards", MATCH_DATE, List.of("POINT_DIFFERENTIAL"));
    String firstResult = viewModel.getState().getHomeProbabilityText();

    api.goOffline();
    wire(); // "restart": new objects, same folder
    controller.loadHistory();
    assertEquals(1, viewModel.getState().getHistory().size(), "saved prediction reloaded");

    controller.execute("Boston Celtics", "Washington Wizards", MATCH_DATE, List.of("POINT_DIFFERENTIAL"));
    assertNull(viewModel.getState().getError(), "answered from the cache while offline");
    assertEquals(firstResult, viewModel.getState().getHomeProbabilityText());
    assertEquals(2, viewModel.getState().getHistory().size());
  }

  @Test
  void unknownTeamShowsAHelpfulErrorAndSavesNothing() {
    controller.execute("Seattle SuperSonics", "Washington Wizards", MATCH_DATE, List.of("HOME_COURT"));
    assertTrue(viewModel.getState().getError().contains("Seattle SuperSonics"));
    assertTrue(Files.notExists(dataDir.resolve("predictions.json")));
  }

  @Test
  void apiOutageWithEmptyCacheShowsTheError() {
    api.goOffline();
    controller.execute("Boston Celtics", "Washington Wizards", MATCH_DATE, List.of("HOME_COURT"));
    assertEquals("Could not load data from the API.", viewModel.getState().getError());
  }
}
