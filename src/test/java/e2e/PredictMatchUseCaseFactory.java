package e2e;

import data_access.ApiGateway;
import data_access.ApiTeamDataAccessObject;
import data_access.CachingApiGateway;
import data_access.FilePredictionHistoryDataAccessObject;
import entity.predictionDecorators.StatFactor;
import interface_adapter.predict_match.PredictMatchController;
import interface_adapter.predict_match.PredictMatchPresenter;
import interface_adapter.predict_match.PredictMatchViewModel;
import use_case.predict_match.PredictMatchInteractor;
import view.PredictMatchView;

import java.nio.file.Path;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Builds the complete Predict Match slice (view to data access) around a given API gateway.
 * Production passes the real ApiClient; end-to-end tests pass a fake that serves
 * recorded JSON, so both run exactly the same wiring.
 */
public final class PredictMatchUseCaseFactory {

  static final Duration CACHE_TIME_TO_LIVE = Duration.ofHours(12);

  private PredictMatchUseCaseFactory() { }

  /**
   * @param api     the source of API-NBA responses (decorated with a file cache here)
   * @param dataDir folder for the response cache and the saved prediction history
   * @return a ready-to-show view whose saved history is already loaded
   */
  public static PredictMatchView create(ApiGateway api, Path dataDir) {
    ApiGateway cachedApi = new CachingApiGateway(api, dataDir.resolve("cache"), CACHE_TIME_TO_LIVE);
    ApiTeamDataAccessObject teamDao = new ApiTeamDataAccessObject(cachedApi);
    FilePredictionHistoryDataAccessObject historyDao =
      new FilePredictionHistoryDataAccessObject(dataDir.resolve("predictions.json"));

    PredictMatchViewModel viewModel = new PredictMatchViewModel(factorOptions());
    PredictMatchView view = new PredictMatchView(viewModel);
    PredictMatchController controller = new PredictMatchController(
      new PredictMatchInteractor(teamDao, historyDao, new PredictMatchPresenter(viewModel)));
    view.setController(controller);

    controller.loadHistory(); // show predictions saved in earlier runs
    return view;
  }

  /** Factor key to checkbox label, in the enum's order. */
  static Map<String, String> factorOptions() {
    Map<String, String> options = new LinkedHashMap<>();
    for (StatFactor factor : StatFactor.values()) {
      options.put(factor.name(), factor.getLabel());
    }
    return options;
  }
}
