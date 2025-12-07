package com.example.xogame.models;

import java.util.Date;

public class Game {
    private int gameId;
    private String playerX;
    private String playerO;
    private String winner;
    private Date date;
    private String moves;

    public Game() {}

    public Game(String playerX, String playerO) {
        this.playerX = playerX;
        this.playerO = playerO;
        this.date = new Date();
    }

    public int getGameId() { return gameId; }
    public String getPlayerX() { return playerX; }
    public String getPlayerO() { return playerO; }
    public String getWinner() { return winner; }
    public Date getDate() { return date; }
    public String getMoves() { return moves; }

    public void setGameId(int gameId) { this.gameId = gameId; }
    public void setPlayerX(String playerX) { this.playerX = playerX; }
    public void setPlayerO(String playerO) { this.playerO = playerO; }
    public void setWinner(String winner) { this.winner = winner; }
    public void setDate(Date date) { this.date = date; }
    public void setMoves(String moves) { this.moves = moves; }

    public boolean isDraw() {
        return "DRAW".equals(winner);
    }
}