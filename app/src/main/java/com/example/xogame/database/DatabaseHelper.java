package com.example.xogame.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.xogame.models.GameResult;
import com.example.xogame.models.PlayerStats;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "xogame.db";
    private static final int DATABASE_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Table des parties
        String CREATE_GAMES_TABLE = "CREATE TABLE games (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "player_x TEXT," +
                "player_o TEXT," +
                "winner TEXT," +
                "winner_name TEXT," +
                "game_date TEXT," +
                "game_time TEXT," +
                "duration INTEGER," +
                "is_draw INTEGER)";
        db.execSQL(CREATE_GAMES_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS games");
        onCreate(db);
    }

    public long addGameResult(GameResult gameResult) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put("player_x", gameResult.getPlayerXName());
        values.put("player_o", gameResult.getPlayerOName());
        values.put("winner", gameResult.getWinner());
        values.put("winner_name", gameResult.getWinnerName());
        values.put("game_date", gameResult.getGameDate());
        values.put("game_time", gameResult.getGameTime());
        values.put("duration", gameResult.getDuration());
        values.put("is_draw", gameResult.isDraw() ? 1 : 0);

        return db.insert("games", null, values);
    }

    public List<GameResult> getAllGames() {
        List<GameResult> games = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM games ORDER BY id DESC", null);

        if (cursor.moveToFirst()) {
            do {
                GameResult game = new GameResult();
                game.setGameId(cursor.getLong(0));
                game.setPlayerXName(cursor.getString(1));
                game.setPlayerOName(cursor.getString(2));
                game.setWinner(cursor.getString(3));
                game.setWinnerName(cursor.getString(4));
                game.setGameDate(cursor.getString(5));
                game.setGameTime(cursor.getString(6));
                game.setDuration(cursor.getInt(7));
                game.setDraw(cursor.getInt(8) == 1);

                games.add(game);
            } while (cursor.moveToNext());
        }

        cursor.close();
        return games;
    }

    public List<PlayerStats> getAllPlayerStats() {
        List<PlayerStats> stats = new ArrayList<>();
        // Implémentation basique
        return stats;
    }

    public void clearAllData() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("games", null, null);
    }
}