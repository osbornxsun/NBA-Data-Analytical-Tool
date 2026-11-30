package use_case.predict_match;

import entity.predictionDecorators.StatFactor;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PredictMatchInputDataTest {

  private static final LocalDate DATE = LocalDate.of(2025, 2, 10);

  @Test
  void nullFactorsBecomeAnEmptySet() {
    assertTrue(new PredictMatchInputData("A", "B", DATE, null).getFactors().isEmpty());
  }

  @Test
  void laterChangesToTheCallersSetDoNotLeakIn() {
    Set<StatFactor> factors = EnumSet.of(StatFactor.ASSISTS);
    PredictMatchInputData input = new PredictMatchInputData("A", "B", DATE, factors);
    factors.add(StatFactor.REBOUNDS);
    assertEquals(Set.of(StatFactor.ASSISTS), input.getFactors());
  }

  @Test
  void factorsCannotBeModifiedThroughTheGetter() {
    PredictMatchInputData input = new PredictMatchInputData("A", "B", DATE, EnumSet.of(StatFactor.ASSISTS));
    assertThrows(UnsupportedOperationException.class, () -> input.getFactors().add(StatFactor.DEFENSE));
  }
}
