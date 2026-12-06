package interface_adapter.match_statistics;

import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

import use_case.match_statistics.MatchStatisticsInputBoundary;
import use_case.match_statistics.MatchStatisticsInputData;

/** Handles requests from the Match Statistics view. */
public final class MatchStatisticsController {
    private final MatchStatisticsInputBoundary interactor;
    private SwingWorker<Void, Void> pending;

    public MatchStatisticsController(MatchStatisticsInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Requests completed games for the selected team and season.
     *
     * @param teamId identifier of the selected team
     * @param season starting year of the selected NBA season
     */
    public void findGames(int teamId, int season) {
        MatchStatisticsInputData inputData = new MatchStatisticsInputData(teamId, season);
        interactor.execute(inputData);
    }

    /**
     * Starts a background box-score request and delivers its result on the Swing thread.
     *
     * @param gameId identifier of the selected game
     */
    public void viewStatistics(int gameId) {
        cancelStatistics();
        pending = new SwingWorker<>() {
            @Override
            protected Void doInBackground() {
                interactor.viewStatistics(gameId, result -> {
                    SwingUtilities.invokeLater(() -> {
                        if (pending == this) {
                            result.run();
                        }
                    });
                });
                return null;
            }
        };
        pending.execute();
    }

    /** Called on the Swing thread when the selected game changes. */
    public void cancelStatistics() {
        if (pending != null) {
            pending.cancel(true);
            pending = null;
        }
    }
}
