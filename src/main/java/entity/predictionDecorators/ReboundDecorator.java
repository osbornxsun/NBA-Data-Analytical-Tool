package entity.predictionDecorators;

import entity.SeasonTeamStats;

/** Each extra rebound per game is roughly an extra half-possession: ~0.5 points. */
public class ReboundDecorator extends StatDifferentialDecorator {

    public ReboundDecorator(MatchupModel wrapped) {
        super(wrapped);
    }

    @Override protected Double extract(SeasonTeamStats s) {
        return perGame(s.getTotalRebounds(), s);
    }
    @Override protected double weight() {
        return 0.5;
    }
    @Override protected String label() {
        return "Rebounds";
    }
}
