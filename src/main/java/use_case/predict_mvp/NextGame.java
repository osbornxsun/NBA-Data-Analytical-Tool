package use_case.predict_mvp;

import java.time.LocalDate;

/**
 * The next scheduled game between two selected teams.
 */
public class NextGame {

    private final String homeTeam;
    private final String awayTeam;
    private final LocalDate date;

    public NextGame(String homeTeam, String awayTeam, LocalDate date) {
        this.homeTeam = homeTeam;
        this.awayTeam = awayTeam;
        this.date = date;
    }

    public String getHomeTeam() {
        return homeTeam;
    }

    public String getAwayTeam() {
        return awayTeam;
    }

    public LocalDate getDate() {
        return date;
    }
}
