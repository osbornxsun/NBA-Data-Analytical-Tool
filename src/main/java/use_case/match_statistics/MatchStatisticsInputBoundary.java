package use_case.match_statistics;

import java.util.concurrent.Executor;

/** Requests completed games and presents box scores on the supplied delivery executor. */
public interface MatchStatisticsInputBoundary {
    /**
     * Searches for completed games matching the selection.
     *
     * @param inputData selected team and season
     */
    void execute(MatchStatisticsInputData inputData);

    /**
     * Retrieves and presents the box score for the selected game.
     *
     * @param gameId identifier of the selected game
     * @param delivery executor on which to present the result
     */
    void viewStatistics(int gameId, Executor delivery);
}
