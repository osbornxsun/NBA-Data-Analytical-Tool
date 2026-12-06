package use_case.predict_mvp;

public class PredictMvpInputData {

    private final String teamName1;
    private final String teamName2;

    public PredictMvpInputData(String teamName1, String teamName2) {
        this.teamName1 = teamName1;
        this.teamName2 = teamName2;
    }

    String getTeamName1() {
        return teamName1;
    }

    String getTeamName2() {
        return teamName2;
    }
}
