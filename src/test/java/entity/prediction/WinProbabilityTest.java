package entity.prediction;

import entity.predictionDecorators.WinProbability;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WinProbabilityTest {

  @Test
  void evenMatchIsFiftyFifty() {
    assertEquals(0.5, WinProbability.fromMargin(0.0), 1e-12);
  }

  /** Sanity anchors: roughly what point spreads mean for NBA win chances. */
  @ParameterizedTest(name = "a {0}-point favourite wins about {1}")
  @CsvSource({
      "3,  0.606",
      "7,  0.731",
      "10, 0.807",
      "-3, 0.394",
  })
  void matchesKnownSpreads(double margin, double expected) {
    assertEquals(expected, WinProbability.fromMargin(margin), 0.001);
  }

  @ParameterizedTest
  @ValueSource(doubles = {0.5, 2.5, 6, 12.3, 40})
  void isSymmetric(double margin) {
    assertEquals(1.0, WinProbability.fromMargin(margin) + WinProbability.fromMargin(-margin), 1e-12);
  }

  @Test
  void biggerMarginMeansHigherProbability() {
    double previous = 0;
    for (int margin = -30; margin <= 30; margin++) {
      double p = WinProbability.fromMargin(margin);
      assertTrue(p > previous, "probability should rise at margin " + margin);
      previous = p;
    }
  }

  @ParameterizedTest
  @ValueSource(doubles = {-1e6, -200, 200, 1e6})
  void staysWithinZeroAndOneForExtremeMargins(double margin) {
    double p = WinProbability.fromMargin(margin);
    assertTrue(p >= 0.0 && p <= 1.0, "got " + p);
  }
}
