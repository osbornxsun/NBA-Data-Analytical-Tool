package use_case.predict_mvp;

import java.util.List;

import entity.MvpCandidate;
import use_case.DataAccessException;

/**
 * What the Predict MVP use case needs from the data layer.
 */
public interface PredictMvpDataAccessInterface {

    /**
     * Looks up a team by name.
     *
     * @return the team's API id, or null if no team has that name
     */
    Integer findTeamId(String teamName) throws DataAccessException;

    /**
     * Finds the next scheduled matchup.
     *
     * @return the next game that has not started yet between the two teams, or null if none
     */
    NextGame findNextGame(int teamId1, int teamId2) throws DataAccessException;

    /**
     * Retrieves season scoring averages for the team.
     *
     * @return each player's points-per-game average for the current season
     *         (empty if no player has played yet)
     */
    List<MvpCandidate> getPlayerAverages(int teamId, String teamName) throws DataAccessException;
}
