package entity.predictionDecorators;

import entity.SeasonTeamStats;

/**
 * Abstract decorator which holds a reference to the wrapped MatchupModel and,
 * by default, simply delegates to it. Subclasses add their own part in the matter.
 */
public abstract class ModelDecorator implements MatchupModel {

    private final MatchupModel wrapped;

    protected ModelDecorator(MatchupModel wrapped) {
        if (wrapped == null) {
            throw new IllegalArgumentException("Wrapped model cannot be null");
        }
        this.wrapped = wrapped;
    }

    @Override
  public double predictMargin(SeasonTeamStats home, SeasonTeamStats away) {
        return wrapped.predictMargin(home, away) + contribution(home, away);
    }

    @Override
  public String describe() {
        return wrapped.describe() + " + " + label();
    }

    /** Points this decorator adds to (or removes from) the home team's margin. */
    protected abstract double contribution(SeasonTeamStats home, SeasonTeamStats away);

    /** Short name shown in describe(). */
    protected abstract String label();
}
