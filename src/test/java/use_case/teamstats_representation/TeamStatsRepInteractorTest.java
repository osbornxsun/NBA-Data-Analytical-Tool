package use_case.teamstatsrepresentation;

import entity.SeasonTeam;
import entity.SeasonTeamStats;
import org.junit.jupiter.api.Test;
import use_case.DataAccessException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * Unit tests for TeamStatsRepInteractor. The DAO and presenter are hand-written fakes,
 * so no network or UI is involved.
 */
class TeamStatsRepInteractorTest {

    /** DAO fake: returns a preset team, or throws, and records what it was asked for. */
    private static class FakeDao implements TeamStatsRepDataAccessInterface {
        SeasonTeam teamToReturn;
        DataAccessException errorToThrow;
        int calls;
        String requestedName;
        int requestedSeason;

        @Override
        public SeasonTeam getSeasonTeam(String teamName, int season) throws DataAccessException {
            calls++;
            requestedName = teamName;
            requestedSeason = season;
            if (errorToThrow != null) {
                throw errorToThrow;
            }
            return teamToReturn;
        }
    }

    /** Presenter fake: records which view was prepared and with what. */
    private static class RecordingPresenter implements TeamStatsRepOutputBoundary {
        TeamStatsRepOutputData success;
        String failMessage;
        int successCalls;
        int failCalls;

        @Override
        public void prepareSuccessView(TeamStatsRepOutputData outputData) {
            successCalls++;
            success = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            failCalls++;
            failMessage = errorMessage;
        }
    }

    private final FakeDao dao = new FakeDao();
    private final RecordingPresenter presenter = new RecordingPresenter();
    private final TeamStatsRepInteractor interactor = new TeamStatsRepInteractor(dao, presenter);

    /** Every stat has a distinct value, so a swapped field in the mapping is caught. */
    private static SeasonTeamStats fullStats() {
        return new SeasonTeamStats(
                82,      // gamesPlayed
                9887,    // points
                1132,    // fastBreakPoints
                3880,    // pointsInPaint
                1350,    // pointsOffTurnovers
                1170,    // secondChancePoints
                3601,    // fieldGoalsMade
                7396,    // fieldGoalsAttempted
                48.7,    // fieldGoalPercent
                1240,    // freeThrowsMade
                1544,    // freeThrowsAttempted
                80.3,    // freeThrowPercent
                1351,    // threePointersMade
                3653,    // threePointersAttempted
                37.0,    // threePointPercent
                877,     // offensiveRebounds
                2903,    // defensiveRebounds
                3780,    // totalRebounds
                2207,    // assists
                1336,    // personalFouls
                558,     // steals
                977,     // turnovers
                539,     // blocks
                738,     // plusMinus
                1802,    // biggestLead
                681);    // longestRun
    }

    private static SeasonTeamStats emptyStats() {
        return new SeasonTeamStats(null, null, null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null, null, null, null, null, null, null, null,
                null, null);
    }

    @Test
    void nullTeamNameFailsWithoutCallingTheDao() {
        interactor.execute(new TeamStatsRepInputData(null, 2024));

        assertEquals("Please enter a team name.", presenter.failMessage);
        assertEquals(0, dao.calls);
        assertEquals(0, presenter.successCalls);
    }

    @Test
    void blankTeamNameFailsWithoutCallingTheDao() {
        interactor.execute(new TeamStatsRepInputData("   ", 2024));

        assertEquals("Please enter a team name.", presenter.failMessage);
        assertEquals(0, dao.calls);
        assertEquals(0, presenter.successCalls);
    }

    @Test
    void passesTeamNameAndSeasonToTheDao() {
        dao.teamToReturn = new SeasonTeam(2, "Boston Celtics", "Boston", 2024, fullStats());

        interactor.execute(new TeamStatsRepInputData("Boston Celtics", 2024));

        assertEquals(1, dao.calls);
        assertEquals("Boston Celtics", dao.requestedName);
        assertEquals(2024, dao.requestedSeason);
    }

    @Test
    void unknownTeamFailsWithNotFoundMessage() {
        dao.teamToReturn = null;

        interactor.execute(new TeamStatsRepInputData("Seattle SuperSonics", 2024));

        assertEquals("Team \"Seattle SuperSonics\" not found.", presenter.failMessage);
        assertEquals(1, presenter.failCalls);
        assertEquals(0, presenter.successCalls);
    }

    @Test
    void dataAccessErrorFailsWithItsMessage() {
        dao.errorToThrow = new DataAccessException("API is down");

        interactor.execute(new TeamStatsRepInputData("Boston Celtics", 2024));

        assertEquals("Could not load data: API is down", presenter.failMessage);
        assertEquals(1, presenter.failCalls);
        assertEquals(0, presenter.successCalls);
    }

    @Test
    void successCopiesNameSeasonAndEveryStatIntoOutputData() {
        dao.teamToReturn = new SeasonTeam(2, "Boston Celtics", "Boston", 2024, fullStats());

        interactor.execute(new TeamStatsRepInputData("Boston Celtics", 2024));

        assertEquals(1, presenter.successCalls);
        assertEquals(0, presenter.failCalls);
        TeamStatsRepOutputData out = presenter.success;

        assertEquals("Boston Celtics", out.getTeamName());
        assertEquals(2024, out.getSeason());
        assertEquals(82, out.getGamesPlayed());
        assertEquals(9887, out.getPoints());
        assertEquals(1132, out.getFastBreakPoints());
        assertEquals(3880, out.getPointsInPaint());
        assertEquals(1350, out.getPointsOffTurnovers());
        assertEquals(1170, out.getSecondChancePoints());
        assertEquals(3601, out.getFieldGoalsMade());
        assertEquals(7396, out.getFieldGoalsAttempted());
        assertEquals(48.7, out.getFieldGoalPercent());
        assertEquals(1240, out.getFreeThrowsMade());
        assertEquals(1544, out.getFreeThrowsAttempted());
        assertEquals(80.3, out.getFreeThrowPercent());
        assertEquals(1351, out.getThreePointersMade());
        assertEquals(3653, out.getThreePointersAttempted());
        assertEquals(37.0, out.getThreePointPercent());
        assertEquals(877, out.getOffensiveRebounds());
        assertEquals(2903, out.getDefensiveRebounds());
        assertEquals(3780, out.getTotalRebounds());
        assertEquals(2207, out.getAssists());
        assertEquals(1336, out.getPersonalFouls());
        assertEquals(558, out.getSteals());
        assertEquals(977, out.getTurnovers());
        assertEquals(539, out.getBlocks());
        assertEquals(738, out.getPlusMinus());
        assertEquals(1802, out.getBiggestLead());
        assertEquals(681, out.getLongestRun());
    }

    @Test
    void usesTheTeamNameFromTheDaoNotTheTypedOne() {
        dao.teamToReturn = new SeasonTeam(2, "Boston Celtics", "Boston", 2024, fullStats());

        interactor.execute(new TeamStatsRepInputData("boston celtics", 2024));

        assertEquals("Boston Celtics", presenter.success.getTeamName());
    }

    @Test
    void missingStatsStayNullInsteadOfBecomingZero() {
        dao.teamToReturn = new SeasonTeam(2, "Boston Celtics", "Boston", 2024, emptyStats());

        interactor.execute(new TeamStatsRepInputData("Boston Celtics", 2024));

        TeamStatsRepOutputData out = presenter.success;
        assertNull(out.getGamesPlayed());
        assertNull(out.getPoints());
        assertNull(out.getFieldGoalPercent());
        assertNull(out.getPlusMinus());
        assertNull(out.getLongestRun());
    }

    @Test
    void inputDataKeepsWhatItWasGiven() {
        TeamStatsRepInputData input = new TeamStatsRepInputData("Boston Celtics", 2024);

        assertSame("Boston Celtics", input.getTeamName());
        assertEquals(2024, input.getSeason());
    }
}