package testutil;

import entity.SeasonTeam;
import entity.SeasonTeamStats;

/**
 * Builds SeasonTeamStats without a 26-argument constructor call in every test.
 * Every stat defaults to null (unavailable) except gamesPlayed, which defaults to 10.
 * All counting stats are season TOTALS, matching the real API.
 */
public final class StatsBuilder {

  private Integer games = 10;
  private Integer plusMinus;
  private Double fgPct;
  private Double threePct;
  private Integer rebounds;
  private Integer turnovers;
  private Integer assists;
  private Integer steals;
  private Integer blocks;

  public static StatsBuilder stats() {
    return new StatsBuilder();
  }

  public StatsBuilder games(Integer value) { games = value; return this; }
  public StatsBuilder plusMinus(Integer value) { plusMinus = value; return this; }
  public StatsBuilder fgPct(Double value) { fgPct = value; return this; }
  public StatsBuilder threePct(Double value) { threePct = value; return this; }
  public StatsBuilder rebounds(Integer value) { rebounds = value; return this; }
  public StatsBuilder turnovers(Integer value) { turnovers = value; return this; }
  public StatsBuilder assists(Integer value) { assists = value; return this; }
  public StatsBuilder steals(Integer value) { steals = value; return this; }
  public StatsBuilder blocks(Integer value) { blocks = value; return this; }

  /** Fills every stat any decorator reads, so "all factors" tests have full data. */
  public StatsBuilder complete(int plusMinusTotal, double fg, double three, int reb, int tov,
                               int ast, int stl, int blk) {
    return plusMinus(plusMinusTotal).fgPct(fg).threePct(three).rebounds(reb).turnovers(tov)
        .assists(ast).steals(stl).blocks(blk);
  }

  public SeasonTeamStats build() {
    return new SeasonTeamStats(games, null, null, null, null, null,
        null, null, fgPct, null, null, null, null, null, threePct,
        null, null, rebounds, assists, null, steals, turnovers, blocks, plusMinus, null, null);
  }

  public SeasonTeam team(int id, String name, int season) {
    return new SeasonTeam(id, name, null, season, build());
  }

  /** A strong team over 10 games: +8 margin, 49% FG, 38% 3P, 46 reb, 12 tov, 27 ast, 8 stl, 5 blk. */
  public static SeasonTeamStats strong() {
    return stats().complete(80, 49.0, 38.0, 460, 120, 270, 80, 50).build();
  }

  /** A weak team over 10 games: -4 margin, 45% FG, 34% 3P, 43 reb, 15 tov, 24 ast, 7 stl, 4 blk. */
  public static SeasonTeamStats weak() {
    return stats().complete(-40, 45.0, 34.0, 430, 150, 240, 70, 40).build();
  }
}
