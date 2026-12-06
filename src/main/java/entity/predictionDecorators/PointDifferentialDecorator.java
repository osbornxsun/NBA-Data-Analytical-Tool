package entity.predictionDecorators;

import entity.SeasonTeamStats;

/**
 * Uses each team's average plus/minus per game (season point differential).
 * This is the single strongest predictor, so it carries a weight of 1 point per point.
 * NOTE: check the API's plusMinus scale on one known team. If it is the sum of
 * player +/- (about 5x the real team margin), set PLUS_MINUS_SCALE to 5.0.
 */
public class PointDifferentialDecorator extends StatDifferentialDecorator {

    static final double PLUS_MINUS_SCALE = 1.0;

    public PointDifferentialDecorator(MatchupModel wrapped) {
        super(wrapped);
    }

    @Override
  protected Double extract(SeasonTeamStats s) {
        Double perGame = perGame(s.getPlusMinus(), s);
        return perGame == null ? null : perGame / PLUS_MINUS_SCALE;
    }

  // Like the Simple Rating System: expected margin = marginA - marginB (+ home court).
    @Override protected double weight() {
        return 1.0;
    }
    @Override protected String label() {
        return "Point differential";
    }
}
