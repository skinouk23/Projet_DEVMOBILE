package com.example.xogame;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {

    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        prefs = getSharedPreferences("XOGamePrefs", MODE_PRIVATE);

        // Initialiser les boutons
        Button btnPlay = findViewById(R.id.btn_play);
        Button btnScores = findViewById(R.id.btn_scores);
        Button btnTournament = findViewById(R.id.btn_tournament);
        Button btnSettings = findViewById(R.id.btn_settings);

        // Animation d'entrée
        animateButtons();

        // Configurer les listeners
        btnPlay.setOnClickListener(v -> {
            animateButtonClick(v);
            startActivityWithAnimation(GameActivity.class);
        });

        btnScores.setOnClickListener(v -> {
            animateButtonClick(v);
            startActivityWithAnimation(ScoreActivity.class);
        });

        btnTournament.setOnClickListener(v -> {
            animateButtonClick(v);
            startActivityWithAnimation(TournamentActivity.class);
        });

        btnSettings.setOnClickListener(v -> {
            animateButtonClick(v);
            startActivityWithAnimation(SettingsActivity.class);
        });

        // Charger et afficher le meilleur score
        loadBestScore();
    }

    private void animateButtons() {
        Button[] buttons = {
                findViewById(R.id.btn_play),
                findViewById(R.id.btn_scores),
                findViewById(R.id.btn_tournament),
                findViewById(R.id.btn_settings)
        };

        for (int i = 0; i < buttons.length; i++) {
            Button btn = buttons[i];
            btn.setAlpha(0f);
            btn.setTranslationY(50f);
            btn.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(500)
                    .setStartDelay(i * 150)
                    .start();
        }
    }

    private void animateButtonClick(View view) {
        Animation shrink = AnimationUtils.loadAnimation(this, R.anim.button_click);
        view.startAnimation(shrink);
    }

    private void startActivityWithAnimation(Class<?> activityClass) {
        try {
            Intent intent = new Intent(MainActivity.this, activityClass);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        } catch (Exception e) {
            Toast.makeText(this, "Erreur: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    private void loadBestScore() {
        // Récupérer le meilleur score depuis les préférences
        String bestPlayer = prefs.getString("best_player", "");
        int bestScore = prefs.getInt("best_score", 0);

        if (!bestPlayer.isEmpty()) {
            TextView tvBestScore = findViewById(R.id.tv_best_score);
            if (tvBestScore != null) {
                tvBestScore.setText("Meilleur: " + bestPlayer + " - " + bestScore + " pts");
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBestScore();
    }
}