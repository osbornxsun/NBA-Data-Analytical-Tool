package e2e;

import app.PredictMatchUseCaseFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import testutil.FixtureApiGateway;
import view.PredictMatchView;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JProgressBar;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Drives the real Swing screen built by the same factory as the app:
 * type team names, pick a date, tick factors, click Predict, read what is shown.
 * The network is replaced by recorded API responses, so no window or API key is needed.
 */
@Tag("e2e")
class PredictMatchEndToEndTest {

  @TempDir
  Path dataDir;

  private FixtureApiGateway api;
  private SwingDriver ui;

  @BeforeEach
  void launch() {
    api = new FixtureApiGateway();
    ui = open(dataDir);
  }

  private SwingDriver open(Path dir) {
    PredictMatchView[] view = new PredictMatchView[1];
    SwingDriver temporary = new SwingDriver(null);
    temporary.onEdt(() -> view[0] = PredictMatchUseCaseFactory.create(api, dir));
    return new SwingDriver(view[0]);
  }

  private void enter(String home, String away, LocalDate date) {
    ui.onEdt(() -> {
      ui.find("homeTeamField", JTextField.class).setText(home);
      ui.find("awayTeamField", JTextField.class).setText(away);
      ui.find("dateSpinner", JSpinner.class)
          .setValue(Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant()));
    });
  }

  private void onlyTick(String... factorKeys) {
    ui.onEdt(() -> {
      for (String key : new String[] {"POINT_DIFFERENTIAL", "FIELD_GOAL_PCT", "THREE_POINT_PCT",
          "REBOUNDS", "TURNOVERS", "ASSISTS", "DEFENSE", "HOME_COURT"}) {
        ui.find("factor." + key, JCheckBox.class).setSelected(false);
      }
      for (String key : factorKeys) {
        ui.find("factor." + key, JCheckBox.class).setSelected(true);
      }
    });
  }

  private void clickPredict() {
    ui.onEdt(() -> ui.find("predictButton", JButton.class).doClick());
  }

  private String text(String labelName) {
    return ui.read(() -> ui.find(labelName, JLabel.class).getText());
  }

  private int historySize() {
    return ui.read(() -> ui.find("historyList", JList.class).getModel().getSize());
  }

  @Test
  void userPredictsAMatchAndSeesTheResult() {
    enter("Boston Celtics", "Washington Wizards", LocalDate.of(2025, 2, 10));
    onlyTick("POINT_DIFFERENTIAL", "HOME_COURT");
    clickPredict();

    ui.waitUntil("a prediction to appear", () -> ui.find("homeLabel", JLabel.class).getText()
        .startsWith("Boston Celtics"));

    assertTrue(text("homeLabel").matches("Boston Celtics {2}\\d+\\.\\d%"), text("homeLabel"));
    assertTrue(text("awayLabel").matches("\\d+\\.\\d% {2}Washington Wizards"), text("awayLabel"));
    assertTrue(text("summaryLabel").startsWith("Boston Celtics favoured by"), text("summaryLabel"));
    assertEquals("Model: Baseline + Point differential + Home court", text("modelLabel"));
    assertTrue(ui.read(() -> ui.find("probabilityBar", JProgressBar.class).getValue()) > 80);
    assertEquals(" ", text("errorLabel"), "the Loading... message is cleared");
    assertEquals(1, historySize());
    ui.waitUntil("the button to be re-enabled", () -> ui.find("predictButton", JButton.class).isEnabled());
  }

  @Test
  void blankTeamNamesShowAnErrorAndCallNoApi() {
    enter("", "Washington Wizards", LocalDate.of(2025, 2, 10));
    clickPredict();
    ui.waitUntil("an error message", () -> ui.find("errorLabel", JLabel.class).getText().startsWith("Please"));
    assertEquals("Please enter both team names.", text("errorLabel"));
    assertTrue(api.getRequests().isEmpty());
  }

  @Test
  void untickingEveryFactorIsRejected() {
    enter("Boston Celtics", "Washington Wizards", LocalDate.of(2025, 2, 10));
    onlyTick();
    clickPredict();
    ui.waitUntil("an error message", () -> ui.find("errorLabel", JLabel.class).getText().startsWith("Select"));
    assertEquals(0, historySize());
  }

  @Test
  void unknownTeamTellsTheUserToUseTheFullName() {
    enter("Celtics", "Washington Wizards", LocalDate.of(2025, 2, 10));
    clickPredict();
    ui.waitUntil("an error message", () -> ui.find("errorLabel", JLabel.class).getText().startsWith("No stats"));
    assertTrue(text("errorLabel").contains("Use the full team name"), text("errorLabel"));
  }

  @Test
  void savedPredictionsAppearWhenTheAppIsReopened() {
    enter("Boston Celtics", "Washington Wizards", LocalDate.of(2025, 2, 10));
    clickPredict();
    ui.waitUntil("the first prediction to be saved", () -> historySizeUnsafe() == 1);

    ui = open(dataDir); // reopen the app on the same data folder
    assertEquals(1, historySize(), "history is shown before the user does anything");
  }

  /** For use inside waitUntil, which already runs on the Event Dispatch Thread. */
  private int historySizeUnsafe() {
    return ui.find("historyList", JList.class).getModel().getSize();
  }
}
