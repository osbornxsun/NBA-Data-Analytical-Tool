package interface_adapter.teamstatsrepresentation;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.teamstatsrepresentation.TeamStatsRepOutputData;

import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for TeamStatsRepPresenter: turning raw output data into display text
 * in the view model's state.
 */
class TeamStatsRepPresenterTest {

    private static final List<String> EXPECTED_LABELS = List.of(
            "Games Played",
            "Points", "Fast Break Points", "Points in Paint", "Points off Turnovers",
            "Second Chance Points",
            "Field Goals Made", "Field Goals Attempted", "Field Goal %",
            "Free Throws Made", "Free Throws Attempted", "Free Throw %",
            "Three-Pointers Made", "Three-Pointers Attempted", "Three-Point %",
            "Offensive Rebounds", "Defensive Rebounds", "Total Rebounds",
            "Assists", "Personal Fouls", "Steals", "Turnovers", "Blocks", "Plus/Minus",
            "Biggest Lead", "Longest Run");

    private static Locale originalLocale;

    private TeamStatsRepViewModel viewModel;
    private TeamStatsRepPresenter presenter;
    private int notifications;

    /** Percentages use String.format, which follows the default locale (47,5% in French). */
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
    void setUp() {
        viewModel = new TeamStatsRepViewModel();
        viewModel.addListener(() -> notifications++);
        presenter = new TeamStatsRepPresenter(viewModel);
        notifications = 0;
    }

    /** Full Boston Celtics 2024 data; percentages and plus/minus are parameters. */
    private static TeamStatsRepOutputData output(Double fgPct, Double ftPct, Double threePct,
                                                 Integer plusMinus) {
        return new TeamStatsRepOutputData("Boston Celtics", 2024,
                82, 9887, 1132, 3880, 1350, 1170,
                3601, 7396, fgPct,
                1240, 1544, ftPct,
                1351, 3653, threePct,
                877, 2903, 3780,
                2207, 1336, 558, 977, 539, plusMinus,
                1802, 681);
    }

    private static TeamStatsRepOutputData fullOutput() {
        return output(48.7, 80.3, 37.0, 738);
    }

    private static TeamStatsRepOutputData allMissing() {
        return new TeamStatsRepOutputData("Boston Celtics", 2024,
                null, null, null, null, null, null, null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null, null, null, null, null, null);
    }

    /** Looks up the value shown for a label. */
    private String valueOf(String label) {
        for (String[] row : viewModel.getState().getRows()) {
            if (row[0].equals(label)) {
                return row[1];
            }
        }
        throw new AssertionError("No row labelled " + label);
    }

    @Test
    void successSetsTitleFromTeamNameAndSeason() {
        presenter.prepareSuccessView(fullOutput());

        assertEquals("Boston Celtics - 2024 Season", viewModel.getState().getTitle());
    }

    @Test
    void successBuildsOneRowPerStatInDisplayOrder() {
        presenter.prepareSuccessView(fullOutput());

        List<String[]> rows = viewModel.getState().getRows();
        assertEquals(EXPECTED_LABELS.size(), rows.size());
        for (int i = 0; i < rows.size(); i++) {
            assertEquals(2, rows.get(i).length, "row " + i + " should be {label, value}");
            assertEquals(EXPECTED_LABELS.get(i), rows.get(i)[0]);
        }
    }

    @Test
    void countingStatsAreShownAsPlainNumbers() {
        presenter.prepareSuccessView(fullOutput());

        assertEquals("82", valueOf("Games Played"));
        assertEquals("9887", valueOf("Points"));
        assertEquals("3780", valueOf("Total Rebounds"));
        assertEquals("681", valueOf("Longest Run"));
    }

    @Test
    void eachCountingStatGoesToItsOwnRow() {
        presenter.prepareSuccessView(fullOutput());

        assertArrayEquals(new String[] {"Games Played", "82"}, viewModel.getState().getRows().get(0));
        assertEquals("1132", valueOf("Fast Break Points"));
        assertEquals("3880", valueOf("Points in Paint"));
        assertEquals("1350", valueOf("Points off Turnovers"));
        assertEquals("1170", valueOf("Second Chance Points"));
        assertEquals("3601", valueOf("Field Goals Made"));
        assertEquals("7396", valueOf("Field Goals Attempted"));
        assertEquals("1240", valueOf("Free Throws Made"));
        assertEquals("1544", valueOf("Free Throws Attempted"));
        assertEquals("1351", valueOf("Three-Pointers Made"));
        assertEquals("3653", valueOf("Three-Pointers Attempted"));
        assertEquals("877", valueOf("Offensive Rebounds"));
        assertEquals("2903", valueOf("Defensive Rebounds"));
        assertEquals("2207", valueOf("Assists"));
        assertEquals("1336", valueOf("Personal Fouls"));
        assertEquals("558", valueOf("Steals"));
        assertEquals("977", valueOf("Turnovers"));
        assertEquals("539", valueOf("Blocks"));
        assertEquals("1802", valueOf("Biggest Lead"));
    }

    @Test
    void percentagesHaveOneDecimalAndPercentSign() {
        presenter.prepareSuccessView(fullOutput());

        assertEquals("48.7%", valueOf("Field Goal %"));
        assertEquals("80.3%", valueOf("Free Throw %"));
        assertEquals("37.0%", valueOf("Three-Point %"));
    }

    @Test
    void percentagesAreRoundedToOneDecimal() {
        presenter.prepareSuccessView(output(47.56, 80.0, 36.04, 738));

        assertEquals("47.6%", valueOf("Field Goal %"));
        assertEquals("80.0%", valueOf("Free Throw %"));
        assertEquals("36.0%", valueOf("Three-Point %"));
    }

    @Test
    void positivePlusMinusGetsAPlusSign() {
        presenter.prepareSuccessView(output(48.7, 80.3, 37.0, 120));

        assertEquals("+120", valueOf("Plus/Minus"));
    }

    @Test
    void negativePlusMinusKeepsItsMinusSign() {
        presenter.prepareSuccessView(output(48.7, 80.3, 37.0, -35));

        assertEquals("-35", valueOf("Plus/Minus"));
    }

    @Test
    void zeroPlusMinusHasNoSign() {
        presenter.prepareSuccessView(output(48.7, 80.3, 37.0, 0));

        assertEquals("0", valueOf("Plus/Minus"));
    }

    @Test
    void missingStatsAreShownAsNotAvailable() {
        presenter.prepareSuccessView(allMissing());

        List<String[]> rows = viewModel.getState().getRows();
        assertEquals(EXPECTED_LABELS.size(), rows.size());
        for (String[] row : rows) {
            assertEquals("N/A", row[1], row[0] + " should be N/A");
        }
    }

    @Test
    void successClearsAPreviousError() {
        presenter.prepareFailView("Team \"X\" not found.");

        presenter.prepareSuccessView(fullOutput());

        assertNull(viewModel.getState().getErrorMessage());
    }

    @Test
    void failSetsErrorAndClearsTitleAndRows() {
        presenter.prepareSuccessView(fullOutput());

        presenter.prepareFailView("Could not load data: API is down");

        TeamStatsRepState state = viewModel.getState();
        assertEquals("Could not load data: API is down", state.getErrorMessage());
        assertEquals("", state.getTitle());
        assertTrue(state.getRows().isEmpty());
    }

    @Test
    void successNotifiesTheViewOnce() {
        presenter.prepareSuccessView(fullOutput());

        assertEquals(1, notifications);
    }

    @Test
    void failNotifiesTheViewOnce() {
        presenter.prepareFailView("Please enter a team name.");

        assertEquals(1, notifications);
    }
}