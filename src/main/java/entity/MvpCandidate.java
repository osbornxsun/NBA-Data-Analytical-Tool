package entity;

public class MvpCandidate {

    private final int playerId;
    private final String playerName;
    private final String teamName;
    private final double pointsPerGame;
    private final int gamesPlayed;

    public MvpCandidate(int playerId, String playerName, String teamName,
                        double pointsPerGame, int gamesPlayed) {
        if (playerName == null || playerName.isBlank()) {
            throw new IllegalArgumentException("Player name cannot be empty");
        }
        if (gamesPlayed < 1) {
            throw new IllegalArgumentException("A candidate must have played at least one game");
        }
        if (pointsPerGame < 0) {
            throw new IllegalArgumentException("Points per game cannot be negative");
        }
        this.playerId = playerId;
        this.playerName = playerName;
        this.teamName = teamName;
        this.pointsPerGame = pointsPerGame;
        this.gamesPlayed = gamesPlayed;
    }

    public int getPlayerId() {
        return playerId;
    }

    public String getPlayerName() {
        return playerName;
    }

    public String getTeamName() {
        return teamName;
    }

    public double getPointsPerGame() {
        return pointsPerGame;
    }

    public int getGamesPlayed() {
        return gamesPlayed;
    }

}
