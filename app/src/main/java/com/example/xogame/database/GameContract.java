package com.example.xogame.database;

public class GameContract {

    private GameContract() {}

    public static class PlayerEntry {
        public static final String TABLE_NAME = "players";
        public static final String COLUMN_ID = "id";
        public static final String COLUMN_NAME = "name";
        public static final String COLUMN_WINS = "wins";
        public static final String COLUMN_LOSSES = "losses";
        public static final String COLUMN_DRAWS = "draws";
    }

    public static class GameEntry {
        public static final String TABLE_NAME = "games";
        public static final String COLUMN_GAME_ID = "game_id";
        public static final String COLUMN_PLAYER_X = "player_x";
        public static final String COLUMN_PLAYER_O = "player_o";
        public static final String COLUMN_WINNER = "winner";
        public static final String COLUMN_DATE = "date";
    }
}