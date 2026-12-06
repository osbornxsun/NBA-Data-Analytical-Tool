package use_case.predict_mvp;

import java.time.LocalDate;
import java.util.List;

public class PredictMvpOutputData {

    private final String homeTeam;
    private final String awayTeam;
    private final LocalDate gameDate;
    private final String mvpName;
    private final String mvpTeam;
    private final double pointsPerGame;
    private final int gamesPlayed;
    private final List<String> candidateNames;

    public PredictMvpOutputData(String homeTeam, String awayTeam, LocalDate gameDate,
                                String mvpName, String mvpTeam,
                                double pointsPerGame, int gamesPlayed,
                                List<String> candidateNames) {
        this.homeTeam = homeTeam;
        this.awayTeam = awayTeam;
        this.gameDate = gameDate;
        this.mvpName = mvpName;
        this.mvpTeam = mvpTeam;
        this.pointsPerGame = pointsPerGame;
        this.gamesPlayed = gamesPlayed;
        this.candidateNames = candidateNames;
    }

    public String getHomeTeam() {
        return homeTeam;
    }

    public String getAwayTeam() {
        return awayTeam;
    }

    public LocalDate getGameDate() {
        return gameDate;
    }

    public String getMvpName() {
        return mvpName;
    }

    public String getMvpTeam() {
        return mvpTeam;
    }

    public double getPointsPerGame() {
        return pointsPerGame;
    }

    public int getGamesPlayed() {
        return gamesPlayed;
    }

    public List<String> getCandidateNames() {
        return candidateNames;
    }
}
