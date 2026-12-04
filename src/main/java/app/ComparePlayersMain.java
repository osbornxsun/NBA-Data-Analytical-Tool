package app;

import data_access.ApiClient;
import data_access.ApiGateway;
import data_access.ApiPlayerDataAccessObject;
import data_access.CachingApiGateway;
import interface_adapter.compare_players.ComparePlayersController;
import interface_adapter.compare_players.ComparePlayersPresenter;
import interface_adapter.compare_players.ComparePlayersViewModel;
import use_case.compare_players.ComparePlayersInputBoundary;
import use_case.compare_players.ComparePlayersInteractor;
import use_case.compare_players.ComparePlayersOutputBoundary;
import view.ComparePlayersView;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.nio.file.Path;
import java.time.Duration;

/**
 * Stand-alone launcher for trying the Player Card Comparison use case on its own.
 * The full app (with the home page) starts from {@link Main}.
 * Requires the API_SPORTS_KEY environment variable.
 */
public final class ComparePlayersMain {

    private ComparePlayersMain() { }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Data access (outer layer), with the same 12-hour file cache as the full app
            Path dataDir = Path.of(System.getProperty("user.home"), ".nba-analytics");
            ApiGateway api = new CachingApiGateway(
                    new ApiClient(System.getenv("API_SPORTS_KEY")),
                    dataDir.resolve("cache"), Duration.ofHours(12));
            ApiPlayerDataAccessObject dao = new ApiPlayerDataAccessObject(api);

            // Interface adapters
            ComparePlayersViewModel viewModel = new ComparePlayersViewModel();
            ComparePlayersOutputBoundary presenter = new ComparePlayersPresenter(viewModel);

            // Use case
            ComparePlayersInputBoundary interactor = new ComparePlayersInteractor(dao, presenter);

            // View
            ComparePlayersView view = new ComparePlayersView(viewModel);
            view.setController(new ComparePlayersController(interactor));

            JFrame frame = new JFrame(ComparePlayersViewModel.TITLE_LABEL);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.add(view);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
