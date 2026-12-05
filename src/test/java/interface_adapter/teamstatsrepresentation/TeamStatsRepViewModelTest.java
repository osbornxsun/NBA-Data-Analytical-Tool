package interface_adapter.teamstatsrepresentation;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for TeamStatsRepViewModel and TeamStatsRepState.
 */
class TeamStatsRepViewModelTest {

    @Test
    void startsWithAnEmptyState() {
        TeamStatsRepState state = new TeamStatsRepViewModel().getState();

        assertNotNull(state);
        assertEquals("", state.getTitle());
        assertTrue(state.getRows().isEmpty());
        assertNull(state.getErrorMessage());
    }

    @Test
    void setStateReplacesTheState() {
        TeamStatsRepViewModel viewModel = new TeamStatsRepViewModel();
        TeamStatsRepState newState = new TeamStatsRepState();

        viewModel.setState(newState);

        assertSame(newState, viewModel.getState());
    }

    @Test
    void notifyStateChangedCallsEveryListenerInOrder() {
        TeamStatsRepViewModel viewModel = new TeamStatsRepViewModel();
        List<String> calls = new ArrayList<>();
        viewModel.addListener(() -> calls.add("first"));
        viewModel.addListener(() -> calls.add("second"));

        viewModel.notifyStateChanged();

        assertEquals(List.of("first", "second"), calls);
    }

    @Test
    void notifyWithNoListenersDoesNothing() {
        new TeamStatsRepViewModel().notifyStateChanged(); // must not throw
    }

    @Test
    void stateStoresWhatItIsGiven() {
        TeamStatsRepState state = new TeamStatsRepState();
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[] {"Points", "9887"});

        state.setTitle("Boston Celtics - 2024 Season");
        state.setRows(rows);
        state.setErrorMessage("oops");

        assertEquals("Boston Celtics - 2024 Season", state.getTitle());
        assertArrayEquals(new String[] {"Points", "9887"}, state.getRows().get(0));
        assertEquals("oops", state.getErrorMessage());
    }

    @Test
    void tableHasStatisticAndValueColumns() {
        assertArrayEquals(new String[] {"Statistic", "Value"}, TeamStatsRepViewModel.TABLE_COLUMNS);
        assertEquals("team stats", TeamStatsRepViewModel.VIEW_NAME);
    }
}