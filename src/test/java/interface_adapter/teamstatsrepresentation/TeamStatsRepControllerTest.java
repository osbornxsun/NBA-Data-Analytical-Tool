package interface_adapter.teamstatsrepresentation;

import entity.SeasonTeam;
import org.junit.jupiter.api.Test;
import use_case.teamstatsrepresentation.TeamStatsRepDataAccessInterface;
import use_case.teamstatsrepresentation.TeamStatsRepInputBoundary;
import use_case.teamstatsrepresentation.TeamStatsRepInputData;
import use_case.teamstatsrepresentation.TeamStatsRepInteractor;
import use_case.teamstatsrepresentation.TeamStatsRepOutputBoundary;
import use_case.teamstatsrepresentation.TeamStatsRepOutputData;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Unit tests for TeamStatsRepController.
 * <p>
 * TeamStatsRepInputData's getters are package-private (use_case package), so this test
 * cannot read them directly. Instead it checks what reaches the DAO through a real
 * interactor, which proves the controller built the input data correctly.
 */
class TeamStatsRepControllerTest {

    /** Records every lookup; returns null, so the interactor reports "not found". */
    private static class RecordingDao implements TeamStatsRepDataAccessInterface {
        final List<String> names = new ArrayList<>();
        final List<Integer> seasons = new ArrayList<>();

        @Override
        public SeasonTeam getSeasonTeam(String teamName, int season) {
            names.add(teamName);
            seasons.add(season);
            return null;
        }
    }

    private static class SilentPresenter implements TeamStatsRepOutputBoundary {
        @Override public void prepareSuccessView(TeamStatsRepOutputData outputData) { }
        @Override public void prepareFailView(String errorMessage) { }
    }

    @Test
    void passesTeamNameAndSeasonThroughUnchanged() {
        RecordingDao dao = new RecordingDao();
        TeamStatsRepController controller =
                new TeamStatsRepController(new TeamStatsRepInteractor(dao, new SilentPresenter()));

        controller.execute("Boston Celtics", 2024);

        assertEquals(List.of("Boston Celtics"), dao.names);
        assertEquals(List.of(2024), dao.seasons);
    }

    @Test
    void callsTheInteractorExactlyOncePerExecute() {
        List<TeamStatsRepInputData> received = new ArrayList<>();
        TeamStatsRepInputBoundary interactor = received::add;
        TeamStatsRepController controller = new TeamStatsRepController(interactor);

        controller.execute("Boston Celtics", 2024);
        controller.execute("Washington Wizards", 2023);

        assertEquals(2, received.size());
        assertNotNull(received.get(0));
    }
}