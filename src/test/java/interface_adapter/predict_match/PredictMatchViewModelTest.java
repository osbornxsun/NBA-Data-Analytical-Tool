package interface_adapter.predict_match;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PredictMatchViewModelTest {

  @Test
  void factorOptionsKeepTheirOrderAndCannotBeChanged() {
    Map<String, String> options = new LinkedHashMap<>();
    options.put("B_KEY", "Second label");
    options.put("A_KEY", "First label");
    PredictMatchViewModel viewModel = new PredictMatchViewModel(options);
    options.put("C_KEY", "added later");

    assertEquals(List.of("B_KEY", "A_KEY"), new ArrayList<>(viewModel.getFactorOptions().keySet()));
    assertThrows(UnsupportedOperationException.class, () -> viewModel.getFactorOptions().put("X", "y"));
  }

  @Test
  void stateReturnedByGetterIsACopy() {
    PredictMatchViewModel viewModel = new PredictMatchViewModel(Map.of());
    viewModel.getState().setError("changed outside");
    viewModel.getState().getHistory().add("added outside");
    assertEquals(null, viewModel.getState().getError());
    assertEquals(List.of(), viewModel.getState().getHistory());
  }

  @Test
  void setStateStoresACopy() {
    PredictMatchViewModel viewModel = new PredictMatchViewModel(Map.of());
    PredictMatchState state = new PredictMatchState();
    state.setHomeTeam("Boston Celtics");
    viewModel.setState(state);
    state.setHomeTeam("changed after set");
    assertEquals("Boston Celtics", viewModel.getState().getHomeTeam());
  }

  @Test
  void notifiesEveryListener() {
    PredictMatchViewModel viewModel = new PredictMatchViewModel(Map.of());
    int[] calls = new int[2];
    viewModel.addListener(() -> calls[0]++);
    viewModel.addListener(() -> calls[1]++);
    viewModel.notifyListeners();
    assertEquals(1, calls[0]);
    assertEquals(1, calls[1]);
  }

  @Test
  void stateCopyConstructorCopiesHistoryDeeply() {
    PredictMatchState original = new PredictMatchState();
    original.setHistory(List.of("a"));
    PredictMatchState copy = new PredictMatchState(original);
    copy.getHistory().add("b");
    assertEquals(List.of("a"), original.getHistory());
  }
}
