package com.example.xogame.models;

public class GameResult {
    private long gameId;
    private String playerXName;
    private String playerOName;
    private String winner;
    private String winnerName;
    private String gameDate;
    private String gameTime;
    private String gameType;
    private int duration;
    private boolean isDraw;

    // Getters et Setters
    public long getGameId() { return gameId; }
    public void setGameId(long gameId) { this.gameId = gameId; }

    public String getPlayerXName() { return playerXName; }
    public void setPlayerXName(String playerXName) { this.playerXName = playerXName; }

    public String getPlayerOName() { return playerOName; }
    public void setPlayerOName(String playerOName) { this.playerOName = playerOName; }

    public String getWinner() { return winner; }
    public void setWinner(String winner) { this.winner = winner; }

    public String getWinnerName() { return winnerName; }
    public void setWinnerName(String winnerName) { this.winnerName = winnerName; }

    public String getGameDate() { return gameDate; }
    public void setGameDate(String gameDate) { this.gameDate = gameDate; }

    public String getGameTime() { return gameTime; }
    public void setGameTime(String gameTime) { this.gameTime = gameTime; }

    public String getGameType() { return gameType; }
    public void setGameType(String gameType) { this.gameType = gameType; }

    public int getDuration() { return duration; }
    public void setDuration(int duration) { this.duration = duration; }

    public boolean isDraw() { return isDraw; }
    public void setDraw(boolean draw) { isDraw = draw; }
}