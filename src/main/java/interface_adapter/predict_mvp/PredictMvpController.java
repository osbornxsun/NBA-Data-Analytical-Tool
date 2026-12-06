package interface_adapter.predict_mvp;

import use_case.predict_mvp.PredictMvpInputBoundary;
import use_case.predict_mvp.PredictMvpInputData;

public class PredictMvpController {

    private final PredictMvpInputBoundary interactor;

    public PredictMvpController(PredictMvpInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(String teamName1, String teamName2) {
        final PredictMvpInputData inputData = new PredictMvpInputData(teamName1, teamName2);

        interactor.execute(inputData);
    }
}
