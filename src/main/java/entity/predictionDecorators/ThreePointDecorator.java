package entity.predictionDecorators;

import entity.SeasonTeamStats;

/** One percentage point of 3P% is worth about 1 point (~35 attempts x 0.01 x 3). */
public class ThreePointDecorator extends StatDifferentialDecorator {

    public ThreePointDecorator(MatchupModel wrapped) {
        super(wrapped);
    }

    @Override protected Double extract(SeasonTeamStats s) {
        return s.getThreePointPercent();
    }
    @Override protected double weight() {
        return 1.0;
    }
    @Override protected String label() {
        return "3P%";
    }
}
