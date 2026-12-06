package use_case.match_statistics;

/**
 * The team and season selected by the user.
 *
 * @param teamId identifier of the selected team
 * @param season starting year of the selected NBA season
 */
public record MatchStatisticsInputData(int teamId, int season) {
}
