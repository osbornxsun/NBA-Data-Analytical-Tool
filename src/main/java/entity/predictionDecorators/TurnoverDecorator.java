package entity.predictionDecorators;

import entity.SeasonTeamStats;

/** More turnovers is bad: each extra turnover per game costs about 1 point. */
public class TurnoverDecorator extends StatDifferentialDecorator {

    public TurnoverDecorator(MatchupModel wrapped) {
        super(wrapped);
    }

    @Override protected Double extract(SeasonTeamStats s) {
        return perGame(s.getTurnovers(), s);
    }
    @Override protected double weight() {
        return -1.0;
    }
    @Override protected String label() {
        return "Turnovers";
    }
}
