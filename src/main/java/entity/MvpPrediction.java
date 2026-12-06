package entity;

import java.time.LocalDate;
import java.util.List;

/**
 * The predicted MVP for the next game between two teams,
 * together with the candidates the MVP was chosen from.
 */
public class MvpPrediction {
    private final String homeTeam;
    private final String awayTeam;
    private final LocalDate gameDate;
    private final MvpCandidate mvp;
    private final List<MvpCandidate> candidates;

    public MvpPrediction(String homeTeam, String awayTeam, LocalDate gameDate,
                         MvpCandidate mvp, List<MvpCandidate> candidates) {
        if (homeTeam == null || homeTeam.isBlank() || awayTeam == null || awayTeam.isBlank()) {
            throw new IllegalArgumentException("Both teams must be named");
        }
        if (gameDate == null) {
            throw new IllegalArgumentException("The game date cannot be empty");
        }
        if (candidates == null || candidates.isEmpty()) {
            throw new IllegalArgumentException("A prediction needs at least one candidate");
        }
        if (!candidates.contains(mvp)) {
            throw new IllegalArgumentException("The MVP must be one of the candidates");
        }
        this.homeTeam = homeTeam;
        this.awayTeam = awayTeam;
        this.gameDate = gameDate;
        this.mvp = mvp;
        this.candidates = List.copyOf(candidates);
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

    public MvpCandidate getMvp() {
        return mvp;
    }

    public List<MvpCandidate> getCandidates() {
        return candidates;
    }
}
