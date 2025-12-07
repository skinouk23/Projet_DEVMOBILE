package com.example.xogame.models;

public class Player {
    private int id;
    private String name;
    private int wins;
    private int losses;
    private int draws;

    public Player() {}

    public Player(String name) {
        this.name = name;
        this.wins = 0;
        this.losses = 0;
        this.draws = 0;
    }

    public Player(int id, String name, int wins, int losses, int draws) {
        this.id = id;
        this.name = name;
        this.wins = wins;
        this.losses = losses;
        this.draws = draws;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getWins() { return wins; }
    public int getLosses() { return losses; }
    public int getDraws() { return draws; }

    public void setId(int id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setWins(int wins) { this.wins = wins; }
    public void setLosses(int losses) { this.losses = losses; }
    public void setDraws(int draws) { this.draws = draws; }

    public int getTotalGames() {
        return wins + losses + draws;
    }

    public double getWinPercentage() {
        if (getTotalGames() == 0) return 0;
        return (wins * 100.0) / getTotalGames();
    }
}