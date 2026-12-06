package use_case.match_statistics;

import java.time.LocalDate;

/**
 * The information needed to display and select one completed game.
 *
 * @param gameId identifier used to request the box score
 * @param date date of the game
 * @param homeTeamName display name of the home team
 * @param awayTeamName display name of the away team
 */
public record CompletedGameOutputData(
        int gameId,
        LocalDate date,
        String homeTeamName,
        String awayTeamName) {
}
