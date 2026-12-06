package entity.predictionDecorators;

import entity.SeasonTeamStats;

/** Ball movement: a small bonus per extra assist per game. */
public class AssistDecorator extends StatDifferentialDecorator {

    public AssistDecorator(MatchupModel wrapped) {
        super(wrapped);
    }

    @Override protected Double extract(SeasonTeamStats s) {
        return perGame(s.getAssists(), s);
    }
    @Override protected double weight() {
        return 0.3;
    }
    @Override protected String label() {
        return "Assists";
    }
}
