package interface_adapter.predict_mvp;

import java.util.ArrayList;
import java.util.List;

public class PredictMvpViewModel {

    public static final String TITLE_LABEL = "Next Matchup MVP";
    public static final String FIND_BUTTON_LABEL = "Find MVP";

    public static final String VIEW_NAME = "predict mvp";

    private final List<PredictMvpViewModelListener> listeners = new ArrayList<>();

    private PredictMvpState state = new PredictMvpState();

    public PredictMvpState getState() {
        return state;
    }

    public void setState(PredictMvpState state) {
        this.state = state;
    }

    public void addListener(PredictMvpViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (PredictMvpViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
