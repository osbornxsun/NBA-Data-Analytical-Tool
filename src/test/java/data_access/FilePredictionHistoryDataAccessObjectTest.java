package data_access;

import entity.MatchPrediction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FilePredictionHistoryDataAccessObjectTest {

  @TempDir
  Path dir;

  private static MatchPrediction prediction(String home, double probability) {
    return new MatchPrediction(home, "Washington Wizards", LocalDate.of(2025, 2, 10), probability,
        "Baseline + FG%");
  }

  @Test
  void startsEmptyWhenNoFileExists() {
    assertTrue(new FilePredictionHistoryDataAccessObject(dir.resolve("predictions.json")).loadRecent(10).isEmpty());
  }

  @Test
  void saveWritesAFileThatANewInstanceLoadsBack() {
    Path file = dir.resolve("predictions.json");
    new FilePredictionHistoryDataAccessObject(file).save(prediction("Boston Celtics", 0.734));

    List<MatchPrediction> loaded = new FilePredictionHistoryDataAccessObject(file).loadRecent(10);
    assertEquals(1, loaded.size());
    MatchPrediction p = loaded.get(0);
    assertEquals("Boston Celtics", p.getHomeTeam());
    assertEquals("Washington Wizards", p.getAwayTeam());
    assertEquals(LocalDate.of(2025, 2, 10), p.getMatchDate());
    assertEquals(0.734, p.getHomeWinProbability(), 1e-12);
    assertEquals("Baseline + FG%", p.getModelDescription());
  }

  @Test
  void loadRecentIsNewestFirstAndRespectsTheLimit() {
    FilePredictionHistoryDataAccessObject dao = new FilePredictionHistoryDataAccessObject(dir.resolve("p.json"));
    dao.save(prediction("First team", 0.5));
    dao.save(prediction("Second team", 0.5));
    dao.save(prediction("Third team", 0.5));

    List<MatchPrediction> recent = dao.loadRecent(2);
    assertEquals(2, recent.size());
    assertEquals("Third team", recent.get(0).getHomeTeam());
    assertEquals("Second team", recent.get(1).getHomeTeam());
  }

  @Test
  void appendsToHistoryFromEarlierRuns() {
    Path file = dir.resolve("p.json");
    new FilePredictionHistoryDataAccessObject(file).save(prediction("First team", 0.5));
    new FilePredictionHistoryDataAccessObject(file).save(prediction("Second team", 0.5));
    assertEquals(2, new FilePredictionHistoryDataAccessObject(file).loadRecent(10).size());
  }

  @Test
  void createsMissingParentFolders() {
    Path file = dir.resolve("nested/folder/p.json");
    new FilePredictionHistoryDataAccessObject(file).save(prediction("Boston Celtics", 0.5));
    assertTrue(Files.exists(file));
  }

  @Test
  void corruptFileIsIgnoredAndThenOverwritten() throws Exception {
    Path file = Files.writeString(dir.resolve("p.json"), "[{ broken");
    FilePredictionHistoryDataAccessObject dao = new FilePredictionHistoryDataAccessObject(file);
    assertTrue(dao.loadRecent(10).isEmpty());

    dao.save(prediction("Boston Celtics", 0.5));
    assertEquals(1, new FilePredictionHistoryDataAccessObject(file).loadRecent(10).size());
  }
}
