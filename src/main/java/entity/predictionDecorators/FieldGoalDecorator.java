package entity.predictionDecorators;

import entity.SeasonTeamStats;

/** One percentage point of FG% is worth about 1.7 points (~85 attempts x 0.01 x 2). */
public class FieldGoalDecorator extends StatDifferentialDecorator {

    public FieldGoalDecorator(MatchupModel wrapped) {
        super(wrapped);
    }

    @Override protected Double extract(SeasonTeamStats s) {
        return s.getFieldGoalPercent();
    }
    @Override protected double weight() {
        return 1.7;
    }
    @Override protected String label() {
        return "FG%";
    }
}
