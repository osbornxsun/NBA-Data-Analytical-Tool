package integration;

import data_access.ApiTeamDataAccessObject;
import interface_adapter.teamstatsrepresentation.TeamStatsRepController;
import interface_adapter.teamstatsrepresentation.TeamStatsRepPresenter;
import interface_adapter.teamstatsrepresentation.TeamStatsRepState;
import interface_adapter.teamstatsrepresentation.TeamStatsRepViewModel;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import testutil.FixtureApiGateway;
import use_case.teamstatsrepresentation.TeamStatsRepInteractor;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Controller -> Interactor -> real ApiTeamDataAccessObject -> recorded API responses
 * (src/test/resources/api), and back through the Presenter into the ViewModel.
 * Only the network is replaced.
 */
@Tag("integration")
class TeamStatsRepIntegrationTest {

    private static Locale originalLocale;

    private FixtureApiGateway api;
    private TeamStatsRepViewModel viewModel;
    private TeamStatsRepController controller;

    @BeforeAll
    static void useUsLocale() {
        originalLocale = Locale.getDefault();
        Locale.setDefault(Locale.US);
    }

    @AfterAll
    static void restoreLocale() {
        Locale.setDefault(originalLocale);
    }

    @BeforeEach
    void wire() {
        api = new FixtureApiGateway();
        viewModel = new TeamStatsRepViewModel();
        controller = new TeamStatsRepController(new TeamStatsRepInteractor(
                new ApiTeamDataAccessObject(api),
                new TeamStatsRepPresenter(viewModel)));
    }

    private String valueOf(String label) {
        for (String[] row : viewModel.getState().getRows()) {
            if (row[0].equals(label)) {
                return row[1];
            }
        }
        throw new AssertionError("No row labelled " + label);
    }

    @Test
    void knownTeamFillsTheTableFromTheApi() {
        controller.execute("Boston Celtics", 2024);

        TeamStatsRepState state = viewModel.getState();
        assertNull(state.getErrorMessage());
        assertEquals("Boston Celtics - 2024 Season", state.getTitle());
        assertEquals(26, state.getRows().size());
        assertEquals("82", valueOf("Games Played"));
        assertEquals("9887", valueOf("Points"));
        assertEquals("48.7%", valueOf("Field Goal %"));
        assertEquals("37.0%", valueOf("Three-Point %"));
        assertEquals("+738", valueOf("Plus/Minus"));
    }

    @Test
    void unknownTeamShowsNotFound() {
        controller.execute("Seattle SuperSonics", 2024);

        TeamStatsRepState state = viewModel.getState();
        assertEquals("Team \"Seattle SuperSonics\" not found.", state.getErrorMessage());
        assertEquals("", state.getTitle());
        assertTrue(state.getRows().isEmpty());
    }

    @Test
    void apiFailureShowsCouldNotLoad() {
        api.goOffline();

        controller.execute("Boston Celtics", 2024);

        assertEquals("Could not load data: Could not load data from the API.",
                viewModel.getState().getErrorMessage());
    }

    @Test
    void blankNameNeverCallsTheApi() {
        controller.execute("", 2024);

        assertEquals("Please enter a team name.", viewModel.getState().getErrorMessage());
        assertTrue(api.getRequests().isEmpty());
    }
}