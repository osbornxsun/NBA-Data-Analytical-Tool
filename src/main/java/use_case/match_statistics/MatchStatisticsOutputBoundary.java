package use_case.match_statistics;

import java.util.List;
import java.util.Optional;

import entity.BoxScore;

/** Allows the interactor to report the outcome of a game search. */
public interface MatchStatisticsOutputBoundary {

    /**
     * Presents the completed games returned by the search.
     *
     * @param completedGames matching games in newest-first order
     */
    void prepareSuccessView(List<CompletedGameOutputData> completedGames);

    /**
     * Presents a game search failure.
     *
     * @param message explanation to display to the user
     */
    void prepareFailView(String message);

    /**
     * Presents the selected game's statistics.
     *
     * @param score box score, or an empty result if statistics are unavailable
     */
    void presentBoxScore(Optional<BoxScore> score);
}
