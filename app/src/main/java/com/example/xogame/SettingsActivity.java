package com.example.xogame;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.example.xogame.database.DatabaseHelper;

public class SettingsActivity extends AppCompatActivity {

    private EditText etPlayer1, etPlayer2;
    private Button btnSaveNames, btnResetScores, btnClearHistory;
    private DatabaseHelper dbHelper;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        dbHelper = new DatabaseHelper(this);
        prefs = getSharedPreferences("XOGamePrefs", MODE_PRIVATE);

        etPlayer1 = findViewById(R.id.et_player1);
        etPlayer2 = findViewById(R.id.et_player2);
        btnSaveNames = findViewById(R.id.btn_save_names);
        btnResetScores = findViewById(R.id.btn_reset_scores);
        btnClearHistory = findViewById(R.id.btn_clear_history);

        loadPlayerNames();
        setupClickListeners();
    }

    private void loadPlayerNames() {
        etPlayer1.setText(prefs.getString("player1", "Joueur X"));
        etPlayer2.setText(prefs.getString("player2", "Joueur O"));
    }

    private void setupClickListeners() {
        btnSaveNames.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                savePlayerNames();
            }
        });

        btnResetScores.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showResetConfirmationDialog();
            }
        });

        btnClearHistory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showClearHistoryDialog();
            }
        });
    }

    private void savePlayerNames() {
        String player1 = etPlayer1.getText().toString().trim();
        String player2 = etPlayer2.getText().toString().trim();

        if (!player1.isEmpty() && !player2.isEmpty()) {
            SharedPreferences.Editor editor = prefs.edit();
            editor.putString("player1", player1);
            editor.putString("player2", player2);
            editor.apply();

            Toast.makeText(this, "✅ Noms enregistrés avec succès!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "⚠️ Veuillez entrer les deux noms", Toast.LENGTH_SHORT).show();
        }
    }

    private void showResetConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Confirmation")
                .setMessage("Êtes-vous sûr de vouloir réinitialiser tous les scores?\nCette action effacera toutes les statistiques.")
                .setIcon(android.R.drawable.ic_dialog_alert)
                .setPositiveButton("OUI", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        resetAllScores();
                        Toast.makeText(SettingsActivity.this, "✅ Scores réinitialisés!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("NON", null)
                .show();
    }

    private void showClearHistoryDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Effacer l'historique")
                .setMessage("Êtes-vous sûr de vouloir effacer tout l'historique des parties?\nCette action est irréversible.")
                .setIcon(android.R.drawable.ic_delete)
                .setPositiveButton("EFFACER", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        clearAllHistory();
                        Toast.makeText(SettingsActivity.this, "✅ Historique effacé!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("ANNULER", null)
                .show();
    }

    private void resetAllScores() {
        dbHelper.clearAllData();
    }

    private void clearAllHistory() {
        dbHelper.clearAllData();
        // Réinitialiser aussi les préférences
        SharedPreferences.Editor editor = prefs.edit();
        editor.clear();
        editor.apply();

        etPlayer1.setText("Joueur X");
        etPlayer2.setText("Joueur O");
    }

    public void onBackClick(View view) {
        finish();
    }
}