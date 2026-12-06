package entity.predictionDecorators;

import entity.SeasonTeamStats;

/**
 * Not every decorator has to read a stat: home-court advantage is a flat
 * bonus of about 2.5 points for the home team.
 */
public class HomeCourtDecorator extends ModelDecorator {

    static final double HOME_COURT_POINTS = 2.5;

    public HomeCourtDecorator(MatchupModel wrapped) {
        super(wrapped);
    }

    @Override
  protected double contribution(SeasonTeamStats home, SeasonTeamStats away) {
        return HOME_COURT_POINTS;
    }

    @Override protected String label() {
        return "Home court";
    }
}
