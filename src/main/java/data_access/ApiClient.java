package data_access;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import org.json.JSONArray;
import org.json.JSONObject;

import use_case.DataAccessException;

/**
 * Sends requests to API-NBA (api-sports.io). Shared by all DAOs that use this API.
 */
public class ApiClient implements ApiGateway{

    private static final String BASE_URL = "https://v2.nba.api-sports.io";

    private static final Duration TIMEOUT = Duration.ofSeconds(15);

    private final String apiKey;
    private final HttpClient httpClient = HttpClient.newBuilder().connectTimeout(TIMEOUT).build();

    public ApiClient(String apiKey) {
        this.apiKey = apiKey;
    }

    /**
     * Sends a GET request and returns the "response" array.
     *
     * @param path the endpoint and query, e.g. "/teams?name=Toronto%20Raptors"
     * @return the "response" array (empty if nothing matched)
     * @throws DataAccessException if the API could not be reached or reported an error
     */
    public JSONArray get(String path) throws DataAccessException {
        if (apiKey == null || apiKey.isBlank()) {
            throw reportFailure("API_SPORTS_KEY is missing or blank in this run configuration.");
        }
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + path))
                    .timeout(TIMEOUT)
                    .header("x-apisports-key", apiKey)
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw reportFailure("HTTP " + response.statusCode());
            }
            JSONObject json = new JSONObject(response.body());
            Object errors = json.get("errors");
            if (!(errors instanceof JSONArray array && array.isEmpty())
                    && !(errors instanceof JSONObject object && object.isEmpty())) {
                String category = "API rejected the request";
                if (errors instanceof JSONObject object) {
                    for (String field : java.util.List.of("token", "key", "access", "requests", "rateLimit",
                            "plan", "team", "season", "league")) {
                        if (object.has(field)) {
                            category += " (" + field + ")";
                            break;
                        }
                    }
                }
                throw reportFailure("HTTP " + response.statusCode() + ": " + category);
            }
            return json.getJSONArray("response");
        }
        catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            System.err.println("NBA API lookup interrupted.");
            throw new DataAccessException("NBA lookup was interrupted.", exception);
        }
        catch (IOException | RuntimeException exception) {
            System.err.println("NBA API lookup failed: " + exception.getClass().getSimpleName());
            throw new DataAccessException("Could not load data from the API.", exception);
        }
    }

    private static DataAccessException reportFailure(String reason) {
        System.err.println("NBA API lookup failed: " + reason);
        return new DataAccessException(reason);
    }
}
