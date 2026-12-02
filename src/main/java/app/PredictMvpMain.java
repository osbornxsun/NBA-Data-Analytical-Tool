package app;

import data_access.ApiClient;
import data_access.ApiMvpDataAccessObject;
import interface_adapter.predict_mvp.PredictMvpController;
import interface_adapter.predict_mvp.PredictMvpPresenter;
import interface_adapter.predict_mvp.PredictMvpViewModel;
import use_case.predict_mvp.PredictMvpInputBoundary;
import use_case.predict_mvp.PredictMvpInteractor;
import use_case.predict_mvp.PredictMvpOutputBoundary;
import view.PredictMvpView;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * Runs only the Predict MVP screen, for testing before it is added to AppBuilder.
 */
public class PredictMvpMain {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Data access (outer layer)
            ApiClient apiClient = new ApiClient(System.getenv("API_SPORTS_KEY"));
            ApiMvpDataAccessObject dao = new ApiMvpDataAccessObject(apiClient);

            // Interface adapters
            PredictMvpViewModel viewModel = new PredictMvpViewModel();
            PredictMvpOutputBoundary presenter = new PredictMvpPresenter(viewModel);

            // Use case
            PredictMvpInputBoundary interactor = new PredictMvpInteractor(dao, presenter);

            // View
            PredictMvpView view = new PredictMvpView(viewModel);
            view.setController(new PredictMvpController(interactor));

            JFrame frame = new JFrame(PredictMvpViewModel.TITLE_LABEL);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.add(view);
            frame.setSize(650, 300);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}