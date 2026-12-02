package use_case.predict_mvp;

import entity.MvpCandidate;
import use_case.DataAccessException;

import java.util.List;

/**
 * What the Predict MVP use case needs from the data layer.
 */

public interface PredictMvpDataAccessInterface {

    /**
     * @return the team's API id, or null if no team has that name
     */
    Integer findTeamId(String teamName) throws DataAccessException;

    /**
     * @return the next game that has not started yet between the two teams, or null if none
     */
    NextGame findNextGame(int teamId1, int teamId2) throws DataAccessException;

    /**
     * @return each player's points-per-game average for the current season
     *         (empty if no player has played yet)
     */
    List<MvpCandidate> getPlayerAverages(int teamId, String teamName) throws DataAccessException;
}