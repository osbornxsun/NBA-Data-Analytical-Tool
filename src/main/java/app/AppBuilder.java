package app;

// ===== SHARED imports =====
import data_access.ApiClient;
import data_access.ApiGateway;
import data_access.ApiMatchStatisticsDataAccessObject;
import data_access.ApiMvpDataAccessObject;
import data_access.ApiPlayerDataAccessObject;
import data_access.ApiTeamDataAccessObject;
import data_access.CachingApiGateway;
import entity.predictionDecorators.StatFactor;
import interface_adapter.ViewManagerModel;
import interface_adapter.home.HomeViewModel;
import interface_adapter.navigation.NavigationController;
import use_case.match_statistics.MatchStatisticsInputBoundary;
import use_case.match_statistics.MatchStatisticsOutputBoundary;
import view.HomeView;
import view.PageWithBackButton;
import view.ViewManager;

// ===== Use case 1: Team Stats Representation (Osborn) =====
import interface_adapter.teamstatsrepresentation.TeamStatsRepController;
import interface_adapter.teamstatsrepresentation.TeamStatsRepPresenter;
import interface_adapter.teamstatsrepresentation.TeamStatsRepViewModel;
import use_case.teamstatsrepresentation.TeamStatsRepInputBoundary;
import use_case.teamstatsrepresentation.TeamStatsRepInteractor;
import use_case.teamstatsrepresentation.TeamStatsRepOutputBoundary;
import view.TeamStatsRepView;

// ===== Use case 2: Predict Match Outcome (Shivanshu) =====
import data_access.FilePredictionHistoryDataAccessObject;
import interface_adapter.predict_match.PredictMatchController;
import interface_adapter.predict_match.PredictMatchPresenter;
import interface_adapter.predict_match.PredictMatchViewModel;
import use_case.predict_match.PredictMatchInputBoundary;
import use_case.predict_match.PredictMatchInteractor;
import use_case.predict_match.PredictMatchOutputBoundary;
import view.PredictMatchView;

// ===== Use case 3: Predict Next Matchup MVP (Quinton) =====
import interface_adapter.predict_mvp.PredictMvpController;
import interface_adapter.predict_mvp.PredictMvpPresenter;
import interface_adapter.predict_mvp.PredictMvpViewModel;
import use_case.predict_mvp.PredictMvpInputBoundary;
import use_case.predict_mvp.PredictMvpInteractor;
import use_case.predict_mvp.PredictMvpOutputBoundary;
import view.PredictMvpView;

// ===== Use case 4: Player Card Comparison (Lankai) =====
import interface_adapter.compare_players.ComparePlayersController;
import interface_adapter.compare_players.ComparePlayersPresenter;
import interface_adapter.compare_players.ComparePlayersViewModel;
import use_case.compare_players.ComparePlayersInputBoundary;
import use_case.compare_players.ComparePlayersInteractor;
import use_case.compare_players.ComparePlayersOutputBoundary;
import view.ComparePlayersView;

// ===== Use case 5: Match Statistics =====
import interface_adapter.match_statistics.MatchStatisticsController;
import interface_adapter.match_statistics.MatchStatisticsPresenter;
import interface_adapter.match_statistics.MatchStatisticsViewModel;
import use_case.match_statistics.MatchStatisticsInteractor;
import view.MatchStatisticsView;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import java.awt.CardLayout;
import java.nio.file.Path;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Builds the whole app (Builder pattern), following the CA login example.
 * <p>
 * TEAM RULES
 *  1. Each use case owns its own fields + addXView() + addXUseCase(). Edit only your block.
 *  2. Main calls addHomeView() FIRST, then ALL addXView(), then ALL addXUseCase().
 *  3. Each addXView() wraps its view in PageWithBackButton (adds "Back to Home") and
 *     adds its own home-page button with homeView.addNavigationButton(...).
 *  4. Use the shared viewManagerModel, navigationController and nbaApi gateway.
 *  *  Each use case gets its own DAO, typed as its own DataAccessInterface.
 *  5. Each ViewModel has a public static final String VIEW_NAME (like LoginViewModel.VIEW_NAME).
 */
public class AppBuilder {
    private final JPanel cardPanel = new JPanel();
    private final CardLayout cardLayout = new CardLayout();

    // ===================== SHARED =====================
    // ONE ViewManagerModel for the whole app. Pass it ONLY to Presenters that switch screens.
    private final ViewManagerModel viewManagerModel = new ViewManagerModel();
    // Listens to viewManagerModel and flips the CardLayout to the active view.
    private final ViewManager viewManager = new ViewManager(cardPanel, cardLayout, viewManagerModel);
    // ONE NavigationController for switching screens (home page buttons + every "Back" button).
    private final NavigationController navigationController = new NavigationController(viewManagerModel);

    // Folder for everything the app saves between runs (API cache, prediction history).
    private final Path dataDirectory = Path.of(System.getProperty("user.home"), ".nba-analytics");

    // ONE gateway to the NBA API (key from the API_SPORTS_KEY environment variable; never hard-code it).
    // The real ApiClient is wrapped in a file cache: repeat requests are answered from disk for 12 hours, which saves
    // the free plan's 100 requests/day for every use case.
    private final ApiGateway nbaApi = new CachingApiGateway(
        new ApiClient(System.getenv("API_SPORTS_KEY")),
        dataDirectory.resolve("cache"),
        Duration.ofHours(12));
    // Team Stats and Predict Match both need getSeasonTeam, so they share this DAO.
    private final ApiTeamDataAccessObject nbaDataAccessObject = new ApiTeamDataAccessObject(nbaApi);

    // ===================== HOME PAGE =====================
    private HomeViewModel homeViewModel;
    private HomeView homeView;

    // ===================== FIELDS (one block per use case) =====================
    // Use case 1: Team Stats Representation (Osborn)
    private TeamStatsRepViewModel teamStatsRepViewModel;
    private TeamStatsRepView teamStatsRepView;

    // Use case 2: Predict Match Outcome (Shivanshu)
    private PredictMatchViewModel predictMatchViewModel;
    private PredictMatchView predictMatchView;
    private final FilePredictionHistoryDataAccessObject predictionHistoryDataAccessObject =
        new FilePredictionHistoryDataAccessObject(dataDirectory.resolve("predictions.json"));

    // Use case 3: Predict Next Matchup MVP (Quinton)
    private PredictMvpViewModel predictMvpViewModel;
    private PredictMvpView predictMvpView;

    // Use case 4: Player Card Comparison (Lankai)
    private ComparePlayersViewModel comparePlayersViewModel;
    private ComparePlayersView comparePlayersView;

    // Use case 5: Match Statistics
    private MatchStatisticsViewModel matchStatisticsViewModel;
    private MatchStatisticsView matchStatisticsView;

    public AppBuilder() {
        cardPanel.setLayout(cardLayout);
    }

    // ===================== VIEWS =====================

    /** Home page with one button per use case. Call this FIRST in Main. */
    public AppBuilder addHomeView() {
        homeViewModel = new HomeViewModel();
        homeView = new HomeView(homeViewModel);
        homeView.setNavigationController(navigationController);
        cardPanel.add(homeView, HomeViewModel.VIEW_NAME);
        return this;
    }

    /** Use case 1: Team Stats Representation view (Osborn). */
    public AppBuilder addTeamStatsRepView() {
        teamStatsRepViewModel = new TeamStatsRepViewModel();
        teamStatsRepView = new TeamStatsRepView(teamStatsRepViewModel);
        // Wrapped so the page gets a "Back to Home" button underneath it.
        cardPanel.add(new PageWithBackButton(teamStatsRepView, navigationController),
                TeamStatsRepViewModel.VIEW_NAME);
        homeView.addNavigationButton("Team Statistics", TeamStatsRepViewModel.VIEW_NAME);
        return this;
    }

    /** Use case 2: Predict Match Outcome view (Shivanshu).  */
    public AppBuilder addPredictMatchView() {
        // The checkbox labels come from here, prevents view from accessing enum.
        Map<String, String> options = new LinkedHashMap<>();
        for (StatFactor factor : StatFactor.values()) {
            options.put(factor.name(), factor.getLabel());
        }
        predictMatchViewModel = new PredictMatchViewModel(options);
        predictMatchView = new PredictMatchView(predictMatchViewModel);
        cardPanel.add(new PageWithBackButton(predictMatchView, navigationController),
            PredictMatchViewModel.VIEW_NAME);
        homeView.addNavigationButton("Predict Match Outcome", PredictMatchViewModel.VIEW_NAME);
        return this;
    }

    /** Use case 3: Predict Next Matchup MVP view (Quinton). */
    public AppBuilder addPredictMvpView() {
        predictMvpViewModel = new PredictMvpViewModel();
        predictMvpView = new PredictMvpView(predictMvpViewModel);
        cardPanel.add(new PageWithBackButton(predictMvpView, navigationController),
                PredictMvpViewModel.VIEW_NAME);
        homeView.addNavigationButton("Predict Next Matchup MVP", PredictMvpViewModel.VIEW_NAME);
        return this;
    }

    /** Use case 4: Player Card Comparison view (Lankai). */
    public AppBuilder addComparePlayersView() {
        comparePlayersViewModel = new ComparePlayersViewModel();
        comparePlayersView = new ComparePlayersView(comparePlayersViewModel);
        cardPanel.add(new PageWithBackButton(comparePlayersView, navigationController),
                ComparePlayersViewModel.VIEW_NAME);
        homeView.addNavigationButton("Compare Players", ComparePlayersViewModel.VIEW_NAME);
        return this;
    }

    /** Use case 5 view. */
    public AppBuilder addMatchStatisticsView() {
        matchStatisticsViewModel = new MatchStatisticsViewModel();
        matchStatisticsView = new MatchStatisticsView(matchStatisticsViewModel);
        cardPanel.add(new PageWithBackButton(matchStatisticsView, navigationController),
                MatchStatisticsViewModel.VIEW_NAME);
        homeView.addNavigationButton("Match Statistics", MatchStatisticsViewModel.VIEW_NAME);
        return this;
    }

    // ===================== USE CASES =====================

    /** Use case 1: Team Stats Representation (Osborn). */
    public AppBuilder addTeamStatsRepUseCase() {
        final TeamStatsRepOutputBoundary teamStatsRepOutputBoundary =
                new TeamStatsRepPresenter(teamStatsRepViewModel);
        final TeamStatsRepInputBoundary teamStatsRepInteractor =
                new TeamStatsRepInteractor(nbaDataAccessObject, teamStatsRepOutputBoundary);

        final TeamStatsRepController teamStatsRepController =
                new TeamStatsRepController(teamStatsRepInteractor);
        teamStatsRepView.setController(teamStatsRepController);
        return this;
    }

    /** Use case 2: Predict Match Outcome view (Shivanshu). */
    public AppBuilder addPredictMatchUseCase() {
        // No viewManagerModel: this presenter never switches screens.
        final PredictMatchOutputBoundary predictMatchOutputBoundary =
                new PredictMatchPresenter(predictMatchViewModel);
        final PredictMatchInputBoundary predictMatchInteractor = new PredictMatchInteractor(
                nbaDataAccessObject, predictionHistoryDataAccessObject, predictMatchOutputBoundary);

        final PredictMatchController predictMatchController = new PredictMatchController(predictMatchInteractor);
        predictMatchView.setController(predictMatchController);
        // Show predictions saved in earlier runs as soon as the page opens.
        predictMatchController.loadHistory();
        return this;
    }

    /** Use case 3: Predict Next Matchup MVP (Quinton). */
    public AppBuilder addPredictMvpUseCase() {
        // No viewManagerModel: this presenter never switches screens.
        final PredictMvpOutputBoundary predictMvpOutputBoundary =
                new PredictMvpPresenter(predictMvpViewModel);
        final PredictMvpInputBoundary predictMvpInteractor =
                new PredictMvpInteractor(new ApiMvpDataAccessObject(nbaApi), predictMvpOutputBoundary);

        final PredictMvpController predictMvpController = new PredictMvpController(predictMvpInteractor);
        predictMvpView.setController(predictMvpController);
        return this;
    }

    /** Use case 4: Player Card Comparison (Lankai). */
    public AppBuilder addComparePlayersUseCase() {
        // No viewManagerModel: this presenter never switches screens.
        final ComparePlayersOutputBoundary comparePlayersOutputBoundary =
                new ComparePlayersPresenter(comparePlayersViewModel);
        final ComparePlayersInputBoundary comparePlayersInteractor =
                new ComparePlayersInteractor(new ApiPlayerDataAccessObject(nbaApi), comparePlayersOutputBoundary);

        comparePlayersView.setController(new ComparePlayersController(comparePlayersInteractor));
        return this;
    }

    /** Use case 5. */
    public AppBuilder addMatchStatisticsUseCase() {
        final MatchStatisticsOutputBoundary presenter = new MatchStatisticsPresenter(matchStatisticsViewModel);
        final MatchStatisticsInputBoundary interactor =
          new MatchStatisticsInteractor(new ApiMatchStatisticsDataAccessObject(nbaApi), presenter);
        matchStatisticsView.setController(new MatchStatisticsController(interactor));
        return this;
    }

    // ===================== BUILD =====================

    public JFrame build() {
        final JFrame application = new JFrame("NBA Data Analytical Tool");
        application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        application.add(cardPanel);

        // First screen shown when the app opens: the home page.
        viewManagerModel.setState(HomeViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();

        return application;
    }
}
