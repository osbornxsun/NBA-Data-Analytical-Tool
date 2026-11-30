package entity.prediction;

import entity.predictionDecorators.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static testutil.StatsBuilder.strong;
import static testutil.StatsBuilder.weak;

class StatFactorTest {

  @Test
  void noFactorsGivesThePlainBaseline() {
    assertInstanceOf(BaselineModel.class, StatFactor.buildModel(Set.of()));
    assertInstanceOf(BaselineModel.class, StatFactor.buildModel(null));
  }

  @ParameterizedTest
  @EnumSource(StatFactor.class)
  void everyFactorHasALabelAndWrapsTheModel(StatFactor factor) {
    assertFalse(factor.getLabel().isBlank());
    MatchupModel model = factor.decorate(new BaselineModel());
    assertInstanceOf(ModelDecorator.class, model);
    assertTrue(model.describe().startsWith("Baseline + "));
  }

  @Test
  void orderTheUserTickedBoxesInDoesNotMatter() {
    Set<StatFactor> oneOrder = new LinkedHashSet<>(List.of(StatFactor.TURNOVERS, StatFactor.FIELD_GOAL_PCT));
    Set<StatFactor> otherOrder = new LinkedHashSet<>(List.of(StatFactor.FIELD_GOAL_PCT, StatFactor.TURNOVERS));
    assertEquals(StatFactor.buildModel(oneOrder).describe(), StatFactor.buildModel(otherOrder).describe());
  }

  @Test
  void allFactorsTogetherEqualTheSumOfEachFactorAlone() {
    double sumOfParts = 0;
    for (StatFactor factor : StatFactor.values()) {
      sumOfParts += factor.decorate(new BaselineModel()).predictMargin(strong(), weak());
    }
    double whole = StatFactor.buildModel(EnumSet.allOf(StatFactor.class)).predictMargin(strong(), weak());
    assertEquals(sumOfParts, whole, 1e-9);
  }

  @Test
  void fullModelFavoursTheClearlyBetterTeam() {
    MatchupModel model = StatFactor.buildModel(EnumSet.allOf(StatFactor.class));
    assertTrue(model.predictMargin(strong(), weak()) > 0);
    assertTrue(WinProbability.fromMargin(model.predictMargin(strong(), weak())) > 0.9);
  }

  @Test
  void onlyHomeCourtBreaksSymmetry() {
    EnumSet<StatFactor> allButHomeCourt = EnumSet.complementOf(EnumSet.of(StatFactor.HOME_COURT));
    MatchupModel model = StatFactor.buildModel(allButHomeCourt);
    assertEquals(-model.predictMargin(strong(), weak()), model.predictMargin(weak(), strong()), 1e-9);
  }
}
