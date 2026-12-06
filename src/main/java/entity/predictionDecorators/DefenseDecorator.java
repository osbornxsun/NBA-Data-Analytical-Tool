package entity.predictionDecorators;

import entity.SeasonTeamStats;

/** Defensive activity: steals + blocks per game. */
public class DefenseDecorator extends StatDifferentialDecorator {

    public DefenseDecorator(MatchupModel wrapped) {
        super(wrapped);
    }

    @Override
  protected Double extract(SeasonTeamStats s) {
        Double steals = perGame(s.getSteals(), s);
        Double blocks = perGame(s.getBlocks(), s);
        if (steals == null || blocks == null) {
            return null;
        }
        return steals + blocks;
    }

    @Override protected double weight() {
        return 0.5;
    }
    @Override protected String label() {
        return "Steals + Blocks";
    }
}
