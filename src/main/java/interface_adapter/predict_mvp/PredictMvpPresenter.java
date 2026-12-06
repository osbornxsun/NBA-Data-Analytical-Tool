package interface_adapter.predict_mvp;

import java.time.format.DateTimeFormatter;
import java.util.Locale;

import use_case.predict_mvp.PredictMvpOutputBoundary;
import use_case.predict_mvp.PredictMvpOutputData;

/**
 * Turns the raw values in {@link PredictMvpOutputData} into display-ready text,
 * stores them in the view model's state, and notifies the view.
 */
public class PredictMvpPresenter implements PredictMvpOutputBoundary {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.CANADA);

    private final PredictMvpViewModel viewModel;

    public PredictMvpPresenter(PredictMvpViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(PredictMvpOutputData outputData) {
        final PredictMvpState state = viewModel.getState();
        state.setMatchupLine("Next game: " + outputData.getAwayTeam() + " at "
                + outputData.getHomeTeam() + ", " + outputData.getGameDate().format(DATE_FORMAT));
        state.setMvpLine("Predicted MVP: " + outputData.getMvpName()
                + " (" + outputData.getMvpTeam() + ")");
        state.setStatsLine(String.format("%.1f points per game over %d games",
                outputData.getPointsPerGame(), outputData.getGamesPlayed()));
        state.setCandidatesLine("Picked at random from: "
                + String.join(", ", outputData.getCandidateNames()));
        state.setErrorMessage(null);
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final PredictMvpState state = viewModel.getState();
        state.setMatchupLine("");
        state.setMvpLine("");
        state.setStatsLine("");
        state.setCandidatesLine("");
        state.setErrorMessage(errorMessage);
        viewModel.notifyStateChanged();
    }
}
