package testutil;

import data_access.ApiGateway;
import org.json.JSONArray;
import org.json.JSONObject;
import use_case.DataAccessException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Stands in for ApiClient by serving recorded API-NBA responses from
 * src/test/resources/api. A request for "/teams?name=Boston%20Celtics" is answered
 * with the file api/teams_name_Boston_20Celtics.json (the full response envelope,
 * exactly as the API sends it). Unknown requests get an empty response, like the real API.
 * <p>
 * Records every path requested, and can be switched "offline" to prove that
 * later requests are served from the cache.
 */
public class FixtureApiGateway implements ApiGateway {

  private final List<String> requests = new ArrayList<>();
  private boolean offline;

  @Override
  public JSONArray get(String path) throws DataAccessException {
    requests.add(path);
    if (offline) {
      throw new DataAccessException("Could not load data from the API.", null);
    }
    String file = "/api/" + path.replaceAll("[^A-Za-z0-9]+", "_").replaceAll("^_|_$", "") + ".json";
    try (InputStream in = getClass().getResourceAsStream(file)) {
      if (in == null) {
        return new JSONArray();
      }
      JSONObject envelope = new JSONObject(new String(in.readAllBytes(), StandardCharsets.UTF_8));
      return envelope.getJSONArray("response");
    } catch (IOException e) {
      throw new DataAccessException("Could not read fixture " + file, e);
    }
  }

  public void goOffline() { offline = true; }

  public List<String> getRequests() { return requests; }
}
