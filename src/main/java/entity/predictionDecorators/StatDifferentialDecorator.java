package entity.predictionDecorators;

import entity.SeasonTeamStats;

/**
 * A decorator whose contribution is weight * (homeValue - awayValue).
 * <p>
 * The algorithm is fixed here (Template Method); each subclass only says which
 * statistic to read and how many points one unit of it is worth.
 * If either team is missing the statistic, the factor is skipped (adds 0)
 * instead of treating the missing value as zero.
 */
public abstract class StatDifferentialDecorator extends ModelDecorator {

    protected StatDifferentialDecorator(MatchupModel wrapped) {
        super(wrapped);
    }

    @Override
  protected final double contribution(SeasonTeamStats home, SeasonTeamStats away) {
        Double homeValue = extract(home);
        Double awayValue = extract(away);
        if (homeValue == null || awayValue == null) {
            return 0.0;
        }
        return weight() * (homeValue - awayValue);
    }

    /** The value for one team, or null if unavailable. */
    protected abstract Double extract(SeasonTeamStats stats);

    /** Points of margin per unit of difference in the statistic. */
    protected abstract double weight();

    /** Converts a season total into a per-game value; null if it can't be computed. */
    protected static Double perGame(Integer total, SeasonTeamStats stats) {
        Integer games = stats.getGamesPlayed();
        if (total == null || games == null || games == 0) {
            return null;
        }
        return (double) total / games;
    }
}
