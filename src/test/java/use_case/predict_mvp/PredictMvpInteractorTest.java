package use_case.predict_mvp;

import entity.MvpCandidate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.DataAccessException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PredictMvpInteractorTest {

    /** Fake data access: returns whatever each test sets up. No API calls. */
    private static class FakeDataAccess implements PredictMvpDataAccessInterface {
        final Map<String, Integer> teamIds = new HashMap<>();
        final Map<Integer, List<MvpCandidate>> players = new HashMap<>();
        NextGame nextGame;
        boolean fail = false;

        @Override
        public Integer findTeamId(String teamName) throws DataAccessException {
            if (fail) {
                throw new DataAccessException("API down");
            }
            return teamIds.get(teamName);
        }

        @Override
        public NextGame findNextGame(int teamId1, int teamId2) {
            return nextGame;
        }

        @Override
        public List<MvpCandidate> getPlayerAverages(int teamId, String teamName) {
            return players.getOrDefault(teamId, new ArrayList<>());
        }
    }

    /** Fake presenter: remembers what the interactor sent. */
    private static class RecordingPresenter implements PredictMvpOutputBoundary {
        PredictMvpOutputData success;
        String error;

        @Override
        public void prepareSuccessView(PredictMvpOutputData outputData) {
            success = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }

    /** A "random" number generator that always returns the index we choose. */
    private static class FixedRandom extends Random {
        private final int index;

        FixedRandom(int index) {
            this.index = index;
        }

        @Override
        public int nextInt(int bound) {
            return index;
        }
    }

    private FakeDataAccess data;
    private RecordingPresenter presenter;
    private PredictMvpInteractor interactor;

    @BeforeEach
    void setUp() {
        data = new FakeDataAccess();
        presenter = new RecordingPresenter();
        // Candidates are ordered: Raptors top 2, then Celtics top 2.
        // Index 2 is the Celtics' best scorer.
        interactor = new PredictMvpInteractor(data, presenter, new FixedRandom(2));

        data.teamIds.put("Raptors", 38);
        data.teamIds.put("Celtics", 2);
        data.nextGame = new NextGame("Raptors", "Celtics", LocalDate.of(2026, 12, 3));
        data.players.put(38, List.of(
                new MvpCandidate(1, "Scottie Barnes", "Raptors", 21.5, 15),
                new MvpCandidate(2, "RJ Barrett", "Raptors", 19.0, 15),
                new MvpCandidate(5, "Bench Player", "Raptors", 3.0, 10)));
        data.players.put(2, List.of(
                new MvpCandidate(3, "Jayson Tatum", "Celtics", 27.2, 14),
                new MvpCandidate(4, "Jaylen Brown", "Celtics", 23.1, 14)));
    }

    @Test
    void candidatesAreTopTwoScorersFromEachTeam() {
        interactor.execute(new PredictMvpInputData("Raptors", "Celtics"));

        assertNull(presenter.error);
        assertEquals(List.of("Scottie Barnes", "RJ Barrett", "Jayson Tatum", "Jaylen Brown"),
                presenter.success.getCandidateNames());
    }

    @Test
    void randomPickIsAlwaysOneOfTheCandidates() {
        for (int i = 0; i < 50; i++) {
            interactor = new PredictMvpInteractor(data, presenter, new Random(i));
            interactor.execute(new PredictMvpInputData("Raptors", "Celtics"));
            assertTrue(presenter.success.getCandidateNames().contains(presenter.success.getMvpName()));
            assertTrue(!presenter.success.getMvpName().equals("Bench Player"));
        }
    }

    @Test
    void showsChosenPlayersDetails() {
        interactor.execute(new PredictMvpInputData("Raptors", "Celtics"));

        assertNull(presenter.error);
        assertEquals("Jayson Tatum", presenter.success.getMvpName());
        assertEquals("Celtics", presenter.success.getMvpTeam());
        assertEquals(27.2, presenter.success.getPointsPerGame(), 1e-9);
        assertEquals(LocalDate.of(2026, 12, 3), presenter.success.getGameDate());
        assertEquals("Raptors", presenter.success.getHomeTeam());
    }

    @Test
    void worksWhenOnlyOneTeamHasPlayerData() {
        data.players.remove(2);
        interactor = new PredictMvpInteractor(data, presenter, new FixedRandom(0));

        interactor.execute(new PredictMvpInputData("Raptors", "Celtics"));

        assertEquals(List.of("Scottie Barnes", "RJ Barrett"), presenter.success.getCandidateNames());
        assertEquals("Scottie Barnes", presenter.success.getMvpName());
    }

    @Test
    void emptyTeamNameFails() {
        interactor.execute(new PredictMvpInputData("", "Celtics"));

        assertNull(presenter.success);
        assertEquals("Please enter both team names.", presenter.error);
    }

    @Test
    void sameTeamTwiceFails() {
        interactor.execute(new PredictMvpInputData("Raptors", "raptors"));

        assertNull(presenter.success);
        assertEquals("Please enter two different teams.", presenter.error);
    }

    @Test
    void unknownTeamFails() {
        interactor.execute(new PredictMvpInputData("Raptors", "Toronto Maple Leafs"));

        assertNull(presenter.success);
        assertEquals("Team \"Toronto Maple Leafs\" not found.", presenter.error);
    }

    @Test
    void noUpcomingGameFails() {
        data.nextGame = null;

        interactor.execute(new PredictMvpInputData("Raptors", "Celtics"));

        assertNull(presenter.success);
        assertEquals("No upcoming game found between Raptors and Celtics.", presenter.error);
    }

    @Test
    void noPlayerDataFails() {
        data.players.clear();

        interactor.execute(new PredictMvpInputData("Raptors", "Celtics"));

        assertNull(presenter.success);
        assertEquals("Not enough player data to predict an MVP.", presenter.error);
    }

    @Test
    void apiFailureShowsError() {
        data.fail = true;

        interactor.execute(new PredictMvpInputData("Raptors", "Celtics"));

        assertNull(presenter.success);
        assertEquals("Could not load data: API down", presenter.error);
    }
}