package com.example.xogame.models;

import java.util.Date;

public class Tournament {
    private int tournamentId;
    private int type; // 3 ou 4 matchs
    private String participants;
    private String results;
    private String status; // "en cours", "terminé"
    private Date date;

    public Tournament() {}

    public Tournament(int type, String participants) {
        this.type = type;
        this.participants = participants;
        this.status = "en cours";
        this.date = new Date();
    }

    public int getTournamentId() { return tournamentId; }
    public int getType() { return type; }
    public String getParticipants() { return participants; }
    public String getResults() { return results; }
    public String getStatus() { return status; }
    public Date getDate() { return date; }

    public void setTournamentId(int tournamentId) { this.tournamentId = tournamentId; }
    public void setType(int type) { this.type = type; }
    public void setParticipants(String participants) { this.participants = participants; }
    public void setResults(String results) { this.results = results; }
    public void setStatus(String status) { this.status = status; }
    public void setDate(Date date) { this.date = date; }

    public void completeTournament() {
        this.status = "terminé";
    }

    public boolean isCompleted() {
        return "terminé".equals(status);
    }

    public int getRequiredWins() {
        if (type == 3) return 2;
        if (type == 4) return 3;
        return 0;
    }
}