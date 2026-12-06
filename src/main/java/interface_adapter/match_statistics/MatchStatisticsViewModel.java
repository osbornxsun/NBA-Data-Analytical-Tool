package interface_adapter.match_statistics;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.List;
import java.util.Optional;

import entity.BoxScore;
import use_case.match_statistics.CompletedGameOutputData;

/** Holds the rows and message displayed by the Match Statistics view. */
public final class MatchStatisticsViewModel {
    public static final String VIEW_NAME = "match statistics";
    private final PropertyChangeSupport changes = new PropertyChangeSupport(this);
    private List<CompletedGameOutputData> games = List.of();
    private Optional<BoxScore> boxScore = Optional.empty();
    private String message = "";

    public List<CompletedGameOutputData> getGames() {
        return games;
    }

    public String getMessage() {
        return message;
    }

    /**
     * Publishes search results and clears the previous box score.
     *
     * @param completedGames completed games to display
     * @param statusMessage message to display alongside the results
     */
    public void setResult(List<CompletedGameOutputData> completedGames, String statusMessage) {
        boxScore = Optional.empty();
        games = List.copyOf(completedGames);
        message = statusMessage;
        changes.firePropertyChange("result", null, games);
    }

    /**
     * Registers a listener for search and box-score updates.
     *
     * @param listener listener to notify when the display state changes
     */
    public void addPropertyChangeListener(PropertyChangeListener listener) {
        changes.addPropertyChangeListener(listener);
    }

    public Optional<BoxScore> getBoxScore() {
        return boxScore;
    }

    /**
     * Publishes the selected game's box score and status message.
     *
     * @param score box score to display, or an empty result to clear the statistics
     * @param statusMessage message to display alongside the statistics
     */
    public void setBoxScore(Optional<BoxScore> score, String statusMessage) {
        boxScore = score;
        message = statusMessage;
        changes.firePropertyChange("boxScore", null, score);
    }
}
