package interface_adapter.predict_match;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import use_case.predict_match.PredictMatchOutputData;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PredictMatchPresenterTest {

  private PredictMatchViewModel viewModel;
  private PredictMatchPresenter presenter;
  private int notifications;

  @BeforeEach
  void setUp() {
    viewModel = new PredictMatchViewModel(Map.of());
    viewModel.addListener(() -> notifications++);
    presenter = new PredictMatchPresenter(viewModel);
  }

  private static PredictMatchOutputData output(double homeProbability, double margin, int season) {
    return new PredictMatchOutputData("Boston Celtics", "Washington Wizards", LocalDate.of(2025, 2, 10),
        season, homeProbability, 1 - homeProbability, margin, "Baseline + FG%", List.of("line 1", "line 2"));
  }

  @Test
  void successFillsEveryFieldTheViewShows() {
    presenter.prepareSuccessView(output(0.6234, 3.5, 2024));
    PredictMatchState state = viewModel.getState();

    assertEquals("Boston Celtics", state.getHomeTeam());
    assertEquals("Washington Wizards", state.getAwayTeam());
    assertEquals("62.3%", state.getHomeProbabilityText());
    assertEquals("37.7%", state.getAwayProbabilityText());
    assertEquals(62, state.getHomeProbabilityPercent());
    assertEquals("Boston Celtics favoured by 3.5 pts on 2025-02-10 (using 2024-25 season stats)",
        state.getSummary());
    assertEquals("Model: Baseline + FG%", state.getModelDescription());
    assertEquals(List.of("line 1", "line 2"), state.getHistory());
    assertNull(state.getError());
  }

  @Test
  void negativeMarginMakesTheAwayTeamTheFavourite() {
    presenter.prepareSuccessView(output(0.3, -6.04, 2024));
    assertEquals("Washington Wizards favoured by 6.0 pts on 2025-02-10 (using 2024-25 season stats)",
        viewModel.getState().getSummary());
  }

  @ParameterizedTest(name = "season {0} is shown as {1}")
  @CsvSource({"2024, 2024-25", "2009, 2009-10", "2099, 2099-00"})
  void seasonLabelUsesTwoDigitEndYear(int season, String label) {
    presenter.prepareSuccessView(output(0.5, 0, season));
    assertEquals("Boston Celtics favoured by 0.0 pts on 2025-02-10 (using " + label + " season stats)",
        viewModel.getState().getSummary());
  }

  @ParameterizedTest
  @CsvSource({"0.004, 0", "0.996, 100", "0.506, 51", "0.5, 50"})
  void barPercentIsRounded(double homeProbability, int expectedPercent) {
    presenter.prepareSuccessView(output(homeProbability, 0, 2024));
    assertEquals(expectedPercent, viewModel.getState().getHomeProbabilityPercent());
  }

  @Test
  void failureShowsTheErrorButKeepsThePreviousResultOnScreen() {
    presenter.prepareSuccessView(output(0.7, 6, 2024));
    presenter.prepareFailView("No stats found");
    PredictMatchState state = viewModel.getState();
    assertEquals("No stats found", state.getError());
    assertEquals("70.0%", state.getHomeProbabilityText());
  }

  @Test
  void successClearsAnEarlierError() {
    presenter.prepareFailView("No stats found");
    presenter.prepareSuccessView(output(0.7, 6, 2024));
    assertNull(viewModel.getState().getError());
  }

  @Test
  void historyViewOnlyTouchesTheHistory() {
    presenter.prepareHistoryView(List.of("saved 1"));
    PredictMatchState state = viewModel.getState();
    assertEquals(List.of("saved 1"), state.getHistory());
    assertEquals("", state.getHomeTeam(), "no prediction should appear yet");
    assertNull(state.getError());
  }

  @Test
  void everyPresenterCallNotifiesTheViewOnce() {
    presenter.prepareSuccessView(output(0.7, 6, 2024));
    presenter.prepareFailView("x");
    presenter.prepareHistoryView(List.of());
    assertEquals(3, notifications);
  }
}
