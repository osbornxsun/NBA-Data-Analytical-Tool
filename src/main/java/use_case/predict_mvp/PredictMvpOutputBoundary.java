package use_case.predict_mvp;

public interface PredictMvpOutputBoundary {

    void prepareSuccessView(PredictMvpOutputData outputData);

    void prepareFailView(String errorMessage);
}
