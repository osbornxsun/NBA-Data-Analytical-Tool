package interface_adapter.predict_mvp;

/**
 * State for the Predict MVP view: display-ready text only.
 */
public class PredictMvpState {

    private String matchupLine = "";
    private String mvpLine = "";
    private String statsLine = "";
    private String candidatesLine = "";
    private String errorMessage;

    public String getMatchupLine() {
        return matchupLine;
    }

    public void setMatchupLine(String matchupLine) {
        this.matchupLine = matchupLine;
    }

    public String getMvpLine() {
        return mvpLine;
    }

    public void setMvpLine(String mvpLine) {
        this.mvpLine = mvpLine;
    }

    public String getStatsLine() {
        return statsLine;
    }

    public void setStatsLine(String statsLine) {
        this.statsLine = statsLine;
    }

    public String getCandidatesLine() {
        return candidatesLine;
    }

    public void setCandidatesLine(String candidatesLine) {
        this.candidatesLine = candidatesLine;
    }

    /**
     * Returns the error message, or null if the last prediction succeeded.
     */
    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
