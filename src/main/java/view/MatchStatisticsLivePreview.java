package view;

import data_access.ApiClient;
import data_access.ApiMatchStatisticsDataAccessObject;
import interface_adapter.match_statistics.MatchStatisticsController;
import interface_adapter.match_statistics.MatchStatisticsPresenter;
import interface_adapter.match_statistics.MatchStatisticsViewModel;
import use_case.match_statistics.MatchStatisticsDataAccessInterface;
import use_case.match_statistics.MatchStatisticsInteractor;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public final class MatchStatisticsLivePreview {
    private MatchStatisticsLivePreview() {
    }

    public static void main(String[] args) {
        String apiKey = System.getenv("API_SPORTS_KEY");
        if (apiKey == null || apiKey.isBlank()) {
            System.err.println(
                    "Set API_SPORTS_KEY in the IntelliJ run configuration, then run again.");
            return;
        }

        MatchStatisticsDataAccessInterface liveData =
                new ApiMatchStatisticsDataAccessObject(new ApiClient(apiKey));

        SwingUtilities.invokeLater(() -> {
            MatchStatisticsViewModel viewModel = new MatchStatisticsViewModel();
            MatchStatisticsPresenter presenter = new MatchStatisticsPresenter(viewModel);
            MatchStatisticsInteractor interactor =
                    new MatchStatisticsInteractor(liveData, presenter);
            MatchStatisticsController controller = new MatchStatisticsController(interactor);

            MatchStatisticsView view = new MatchStatisticsView(viewModel);
            view.setController(controller);

            JFrame frame = new JFrame("Match Statistics – Live API");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(view);
            frame.setSize(760, 450);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
