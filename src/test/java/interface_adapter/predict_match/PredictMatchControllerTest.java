package interface_adapter.predict_match;

import entity.predictionDecorators.StatFactor;
import org.junit.jupiter.api.Test;
import use_case.predict_match.PredictMatchInputBoundary;
import use_case.predict_match.PredictMatchInputData;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PredictMatchControllerTest {

  private static class RecordingInteractor implements PredictMatchInputBoundary {
    PredictMatchInputData received;
    int historyRequests;

    @Override public void execute(PredictMatchInputData inputData) { received = inputData; }
    @Override public void loadHistory() { historyRequests++; }
  }

  private final RecordingInteractor interactor = new RecordingInteractor();
  private final PredictMatchController controller = new PredictMatchController(interactor);
  private final LocalDate date = LocalDate.of(2025, 2, 10);

  @Test
  void passesTeamsAndDateThroughUnchanged() {
    controller.execute("Boston Celtics", "Washington Wizards", date, List.of("HOME_COURT"));
    assertEquals("Boston Celtics", interactor.received.getHomeTeamName());
    assertEquals("Washington Wizards", interactor.received.getAwayTeamName());
    assertEquals(date, interactor.received.getMatchDate());
  }

  @Test
  void turnsCheckboxKeysIntoFactors() {
    controller.execute("A", "B", date, List.of("FIELD_GOAL_PCT", "TURNOVERS"));
    assertEquals(EnumSet.of(StatFactor.FIELD_GOAL_PCT, StatFactor.TURNOVERS), interactor.received.getFactors());
  }

  @Test
  void noCheckedBoxesMeansNoFactors() {
    controller.execute("A", "B", date, List.of());
    assertTrue(interactor.received.getFactors().isEmpty());
  }

  @Test
  void unknownKeyIsAProgrammingErrorNotAUserError() {
    // Keys come from the view model, never from typing, so a bad one is a bug worth failing loudly on.
    assertThrows(IllegalArgumentException.class,
        () -> controller.execute("A", "B", date, List.of("NOT_A_FACTOR")));
  }

  @Test
  void loadHistoryDelegatesToTheInteractor() {
    controller.loadHistory();
    assertEquals(1, interactor.historyRequests);
  }
}
