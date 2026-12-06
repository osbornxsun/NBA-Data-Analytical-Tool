package use_case.match_statistics;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import entity.BoxScore;
import entity.Game;

/** Provides games for the requested team and season. */
public interface MatchStatisticsDataAccessInterface {

    /**
     * Returns the team's games for the season, including unfinished games.
     *
     * @param teamId identifier of the team to look up
     * @param season starting year of the NBA season
     * @return games for the requested team and season
     * @throws IOException if the games cannot be retrieved
     */
    List<Game> getGamesForTeam(int teamId, int season) throws IOException;

    /**
     * Retrieves the box score for a game when the source provides one.
     *
     * @param gameId identifier of the game to look up
     * @return the box score, or an empty result when unavailable
     * @throws IOException if the box score cannot be retrieved
     */
    default Optional<BoxScore> getBoxScore(int gameId) throws IOException {
        return Optional.empty();
    }
}
