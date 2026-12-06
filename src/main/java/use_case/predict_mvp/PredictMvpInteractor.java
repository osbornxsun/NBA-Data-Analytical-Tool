package use_case.predict_mvp;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

import entity.MvpCandidate;
import entity.MvpPrediction;
import use_case.DataAccessException;

/**
 * Predict MVP use case: finds the next game between two teams, takes the
 * top 2 scorers from each team, and picks one of
 * those 4 players at random as the predicted MVP.
 */
public class PredictMvpInteractor implements PredictMvpInputBoundary {

    /** How many top scorers are taken from each team. */
    public static final int TOP_SCORERS_PER_TEAM = 2;

    private final PredictMvpDataAccessInterface dataAccess;
    private final PredictMvpOutputBoundary presenter;
    private final Random random;

    public PredictMvpInteractor(PredictMvpDataAccessInterface dataAccess,
                                PredictMvpOutputBoundary presenter) {
        this(dataAccess, presenter, new Random());
    }

    /** Lets tests pass in a predictable Random. */
    public PredictMvpInteractor(PredictMvpDataAccessInterface dataAccess,
                                PredictMvpOutputBoundary presenter,
                                Random random) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
        this.random = random;
    }

    @Override
    public void execute(PredictMvpInputData inputData) {
        String team1 = inputData.getTeamName1();
        String team2 = inputData.getTeamName2();

        if (team1 == null || team1.isBlank() || team2 == null || team2.isBlank()) {
            presenter.prepareFailView("Please enter both team names.");
            return;
        }
        if (team1.trim().equalsIgnoreCase(team2.trim())) {
            presenter.prepareFailView("Please enter two different teams.");
            return;
        }

        try {
            Integer id1 = dataAccess.findTeamId(team1);
            if (id1 == null) {
                presenter.prepareFailView("Team \"" + team1 + "\" not found.");
                return;
            }
            Integer id2 = dataAccess.findTeamId(team2);
            if (id2 == null) {
                presenter.prepareFailView("Team \"" + team2 + "\" not found.");
                return;
            }

            NextGame game = dataAccess.findNextGame(id1, id2);
            if (game == null) {
                presenter.prepareFailView("No upcoming game found between " + team1 + " and " + team2 + ".");
                return;
            }

            List<MvpCandidate> candidates = new ArrayList<>();
            candidates.addAll(topScorers(dataAccess.getPlayerAverages(id1, team1)));
            candidates.addAll(topScorers(dataAccess.getPlayerAverages(id2, team2)));
            if (candidates.isEmpty()) {
                presenter.prepareFailView("Not enough player data to predict an MVP.");
                return;
            }

            MvpCandidate mvp = candidates.get(random.nextInt(candidates.size()));

            MvpPrediction prediction = new MvpPrediction(
                    game.getHomeTeam(), game.getAwayTeam(), game.getDate(), mvp, candidates);
            presenter.prepareSuccessView(toOutputData(prediction));

        }
        catch (DataAccessException e) {
            presenter.prepareFailView("Could not load data: " + e.getMessage());
        }
    }

    /** Returns a team's best scorers, highest points per game first. */
    private List<MvpCandidate> topScorers(List<MvpCandidate> players) {
        return players.stream()
                .sorted(Comparator.comparingDouble(MvpCandidate::getPointsPerGame).reversed())
                .limit(TOP_SCORERS_PER_TEAM)
                .toList();
    }

    private PredictMvpOutputData toOutputData(MvpPrediction prediction) {
        MvpCandidate mvp = prediction.getMvp();
        List<String> candidateNames = new ArrayList<>();
        for (MvpCandidate candidate : prediction.getCandidates()) {
            candidateNames.add(candidate.getPlayerName());
        }
        return new PredictMvpOutputData(
                prediction.getHomeTeam(),
                prediction.getAwayTeam(),
                prediction.getGameDate(),
                mvp.getPlayerName(),
                mvp.getTeamName(),
                mvp.getPointsPerGame(),
                mvp.getGamesPlayed(),
                candidateNames);
    }
}
