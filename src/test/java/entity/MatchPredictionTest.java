package entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MatchPredictionTest {

  private static final LocalDate DATE = LocalDate.of(2025, 2, 10);

  private static MatchPrediction prediction(double homeProbability) {
    return new MatchPrediction("Boston Celtics", "Washington Wizards", DATE, homeProbability, "Baseline");
  }

  @Test
  void storesAllFieldsAndDerivesAwayProbability() {
    MatchPrediction p = prediction(0.7);
    assertEquals("Boston Celtics", p.getHomeTeam());
    assertEquals("Washington Wizards", p.getAwayTeam());
    assertEquals(DATE, p.getMatchDate());
    assertEquals(0.7, p.getHomeWinProbability(), 1e-12);
    assertEquals(0.3, p.getAwayWinProbability(), 1e-12);
    assertEquals("Baseline", p.getModelDescription());
  }

  @ParameterizedTest
  @ValueSource(doubles = {0.0, 0.25, 0.5, 0.999, 1.0})
  void probabilitiesAlwaysSumToOne(double homeProbability) {
    MatchPrediction p = prediction(homeProbability);
    assertEquals(1.0, p.getHomeWinProbability() + p.getAwayWinProbability(), 1e-12);
  }

  @ParameterizedTest
  @ValueSource(doubles = {-0.01, 1.01, Double.NaN, Double.POSITIVE_INFINITY})
  void rejectsProbabilityOutsideZeroToOne(double homeProbability) {
    assertThrows(IllegalArgumentException.class, () -> prediction(homeProbability));
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"   "})
  void rejectsMissingHomeTeam(String name) {
    assertThrows(IllegalArgumentException.class,
        () -> new MatchPrediction(name, "Washington Wizards", DATE, 0.5, ""));
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"   "})
  void rejectsMissingAwayTeam(String name) {
    assertThrows(IllegalArgumentException.class,
        () -> new MatchPrediction("Boston Celtics", name, DATE, 0.5, ""));
  }

  @Test
  @DisplayName("a team cannot play itself, regardless of letter case")
  void rejectsSameTeamIgnoringCase() {
    assertThrows(IllegalArgumentException.class,
        () -> new MatchPrediction("Boston Celtics", "boston celtics", DATE, 0.5, ""));
  }

  @Test
  void rejectsMissingDate() {
    assertThrows(IllegalArgumentException.class,
        () -> new MatchPrediction("Boston Celtics", "Washington Wizards", null, 0.5, ""));
  }

  @Test
  void nullModelDescriptionBecomesEmpty() {
    assertEquals("", new MatchPrediction("A team", "B team", DATE, 0.5, null).getModelDescription());
  }

  @Test
  void favouriteIsTheMoreLikelyWinner() {
    assertEquals("Boston Celtics", prediction(0.51).getFavourite());
    assertEquals("Washington Wizards", prediction(0.49).getFavourite());
  }

  @Test
  void exactTieFavoursHomeTeam() {
    assertEquals("Boston Celtics", prediction(0.5).getFavourite());
  }
}
