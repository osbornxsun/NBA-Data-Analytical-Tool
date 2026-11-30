package data_access;

import org.json.JSONArray;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import use_case.DataAccessException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CachingApiGatewayTest {

  private static final Duration HOUR = Duration.ofHours(1);

  @TempDir
  Path cacheDir;

  /** Counts real calls so each test can tell whether the cache answered. */
  private static class CountingGateway implements ApiGateway {
    final List<String> paths = new ArrayList<>();
    boolean fail;

    @Override
    public JSONArray get(String path) throws DataAccessException {
      paths.add(path);
      if (fail) {
        throw new DataAccessException("Could not load data from the API.", null);
      }
      return new JSONArray().put(new org.json.JSONObject().put("id", 2).put("path", path));
    }
  }

  private final CountingGateway api = new CountingGateway();

  @Test
  void firstRequestGoesToTheApiAndIsSaved() throws Exception {
    JSONArray result = new CachingApiGateway(api, cacheDir, HOUR).get("/teams?name=Boston%20Celtics");
    assertEquals(1, api.paths.size());
    assertEquals(2, result.getJSONObject(0).getInt("id"));
    assertTrue(Files.exists(cacheDir.resolve("teams_name_Boston_20Celtics.json")));
  }

  @Test
  void repeatRequestIsAnsweredFromDisk() throws Exception {
    CachingApiGateway cache = new CachingApiGateway(api, cacheDir, HOUR);
    cache.get("/teams?name=Boston%20Celtics");
    JSONArray second = cache.get("/teams?name=Boston%20Celtics");
    assertEquals(1, api.paths.size());
    assertEquals("/teams?name=Boston%20Celtics", second.getJSONObject(0).getString("path"));
  }

  @Test
  void savedResponsesSurviveARestartEvenWhenOffline() throws Exception {
    new CachingApiGateway(api, cacheDir, HOUR).get("/teams/statistics?id=2&season=2024");
    api.fail = true;
    JSONArray loaded = new CachingApiGateway(api, cacheDir, HOUR).get("/teams/statistics?id=2&season=2024");
    assertEquals(2, loaded.getJSONObject(0).getInt("id"));
    assertEquals(1, api.paths.size());
  }

  @Test
  void differentRequestsAreCachedSeparately() throws Exception {
    CachingApiGateway cache = new CachingApiGateway(api, cacheDir, HOUR);
    cache.get("/teams/statistics?id=2&season=2024");
    cache.get("/teams/statistics?id=2&season=2023");
    assertEquals(2, api.paths.size());
  }

  @Test
  void expiredEntryIsFetchedAgain() throws Exception {
    CachingApiGateway cache = new CachingApiGateway(api, cacheDir, Duration.ZERO);
    cache.get("/teams?name=X");
    cache.get("/teams?name=X");
    assertEquals(2, api.paths.size());
  }

  @Test
  void failuresPropagateAndAreNeverCached() throws Exception {
    api.fail = true;
    CachingApiGateway cache = new CachingApiGateway(api, cacheDir, HOUR);
    assertThrows(DataAccessException.class, () -> cache.get("/teams?name=X"));
    assertFalse(Files.exists(cacheDir.resolve("teams_name_X.json")));

    api.fail = false;
    cache.get("/teams?name=X");
    assertEquals(2, api.paths.size(), "the API is tried again once it is back");
  }

  @Test
  void corruptCacheFileFallsBackToTheApiAndIsRepaired() throws Exception {
    Files.writeString(cacheDir.resolve("teams_name_X.json"), "{ this is not json");
    JSONArray result = new CachingApiGateway(api, cacheDir, HOUR).get("/teams?name=X");
    assertEquals(1, api.paths.size());
    assertEquals(2, result.getJSONObject(0).getInt("id"));
    assertEquals(result.toString(), Files.readString(cacheDir.resolve("teams_name_X.json")));
  }

  @Test
  void unwritableCacheStillReturnsTheResponse() throws Exception {
    Path notADirectory = Files.writeString(cacheDir.resolve("blocker"), "a file, not a folder");
    JSONArray result = new CachingApiGateway(api, notADirectory, HOUR).get("/teams?name=X");
    assertEquals(2, result.getJSONObject(0).getInt("id"));
  }

  @ParameterizedTest(name = "{0} -> {1}")
  @CsvSource({
      "'/teams?name=Boston%20Celtics',          teams_name_Boston_20Celtics.json",
      "'/teams/statistics?id=17&season=2025',   teams_statistics_id_17_season_2025.json",
      "'/games?h2h=1-2&season=2024',            games_h2h_1_2_season_2024.json",
  })
  void fileNamesAreSafeAndReadable(String path, String expected) {
    assertEquals(expected, CachingApiGateway.fileNameFor(path));
  }
}
