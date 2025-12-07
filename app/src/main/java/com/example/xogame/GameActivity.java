package com.example.xogame;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log; // ← AJOUTEZ CETTE LIGNE
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.OvershootInterpolator;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.example.xogame.database.DatabaseHelper;
import com.example.xogame.models.GameResult;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class GameActivity extends AppCompatActivity {

    // Variables du jeu
    private Button[][] buttons = new Button[3][3];
    private boolean playerXTurn = true;
    private boolean gameActive = true;
    private int roundCount;
    private TextView tvPlayerTurn;
    private CardView cardPlayerTurn;
    private DatabaseHelper dbHelper;
    private long gameStartTime;

    // Variables pour le résultat FULL SCREEN
    private FrameLayout fullscreenResultContainer;
    private TextView tvResultIcon, tvResultTitle, tvResultMessage, tvPlayers, tvDateTime, tvDuration;
    private Button btnReplay, btnViewScores, btnCloseResult, btnMainMenu;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        // Initialiser la base de données
        dbHelper = new DatabaseHelper(this);

        // Tester la base de données
        if (dbHelper == null) {
            Toast.makeText(this, "Erreur d'initialisation de la base de données", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Base de données prête", Toast.LENGTH_SHORT).show();
        }

        gameStartTime = System.currentTimeMillis();

        // Initialiser les éléments du jeu
        tvPlayerTurn = findViewById(R.id.tv_player_turn);
        cardPlayerTurn = findViewById(R.id.card_player_turn);

        // Initialiser la grille de jeu
        initializeGameGrid();

        // Initialiser les boutons de contrôle
        Button btnReset = findViewById(R.id.btn_reset);
        btnReset.setOnClickListener(v -> resetGame());

        Button btnBack = findViewById(R.id.btn_back);
        btnBack.setOnClickListener(v -> finish());

        // Initialiser le résultat FULL SCREEN
        initFullscreenResult();

        // Mettre à jour l'affichage du tour
        updatePlayerTurn();
    }

    private void initializeGameGrid() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                String buttonID = "btn_" + i + j;
                int resID = getResources().getIdentifier(buttonID, "id", getPackageName());
                buttons[i][j] = findViewById(resID);

                if (buttons[i][j] != null) {
                    buttons[i][j].setOnClickListener(this::onCellClick);
                    buttons[i][j].setText("");
                    buttons[i][j].setBackgroundResource(R.drawable.cell_border);
                }
            }
        }
    }

    private void initFullscreenResult() {
        fullscreenResultContainer = findViewById(R.id.fullscreen_result_container);
        tvResultIcon = findViewById(R.id.tv_result_icon);
        tvResultTitle = findViewById(R.id.tv_result_title);
        tvResultMessage = findViewById(R.id.tv_result_message);
        tvPlayers = findViewById(R.id.tv_players);
        tvDateTime = findViewById(R.id.tv_date_time);
        tvDuration = findViewById(R.id.tv_duration);
        btnReplay = findViewById(R.id.btn_replay);
        btnViewScores = findViewById(R.id.btn_view_scores);
        btnCloseResult = findViewById(R.id.btn_close_result);
        btnMainMenu = findViewById(R.id.btn_main_menu);

        // Configurer les listeners
        btnReplay.setOnClickListener(v -> {
            hideFullscreenResult();
            resetGame();
        });

        btnViewScores.setOnClickListener(v -> {
            Intent intent = new Intent(GameActivity.this, ScoreActivity.class);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        btnCloseResult.setOnClickListener(v -> hideFullscreenResult());

        btnMainMenu.setOnClickListener(v -> {
            hideFullscreenResult();
            finish();
        });

        // Cacher au début
        fullscreenResultContainer.setVisibility(View.GONE);
    }

    public void onCellClick(View view) {
        if (!gameActive) return;

        Button button = (Button) view;
        String buttonText = button.getText().toString();

        // Si la cellule est déjà occupée
        if (!buttonText.isEmpty()) {
            // Animation de vibration
            Animation shake = AnimationUtils.loadAnimation(this, R.anim.shake);
            button.startAnimation(shake);
            return;
        }

        // Animation du clic
        button.startAnimation(AnimationUtils.loadAnimation(this, R.anim.button_click));

        // Mettre à jour la cellule
        if (playerXTurn) {
            button.setText("X");
            button.setTextColor(Color.parseColor("#FF4081")); // Rose
        } else {
            button.setText("O");
            button.setTextColor(Color.parseColor("#03A9F4")); // Bleu
        }

        roundCount++;

        // Vérifier le gagnant
        if (checkWinner()) {
            // Le gagnant est déterminé dans checkWinner()
            return;
        } else if (roundCount == 9) {
            // Match nul
            gameActive = false;
            new Handler().postDelayed(() -> showFullscreenResult("draw"), 500);
        } else {
            // Changer de joueur
            playerXTurn = !playerXTurn;
            updatePlayerTurn();

            // Animation du changement de tour
            cardPlayerTurn.startAnimation(AnimationUtils.loadAnimation(this, R.anim.fade_in_out));
        }
    }

    private boolean checkWinner() {
        String[][] field = new String[3][3];

        // Remplir la grille
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                field[i][j] = buttons[i][j].getText().toString();
            }
        }

        // Vérifier les lignes
        for (int i = 0; i < 3; i++) {
            if (!field[i][0].isEmpty() &&
                    field[i][0].equals(field[i][1]) &&
                    field[i][0].equals(field[i][2])) {
                highlightWinnerCells(i, 0, i, 1, i, 2);
                announceWinner(field[i][0]);
                return true;
            }
        }

        // Vérifier les colonnes
        for (int i = 0; i < 3; i++) {
            if (!field[0][i].isEmpty() &&
                    field[0][i].equals(field[1][i]) &&
                    field[0][i].equals(field[2][i])) {
                highlightWinnerCells(0, i, 1, i, 2, i);
                announceWinner(field[0][i]);
                return true;
            }
        }

        // Diagonale principale
        if (!field[0][0].isEmpty() &&
                field[0][0].equals(field[1][1]) &&
                field[0][0].equals(field[2][2])) {
            highlightWinnerCells(0, 0, 1, 1, 2, 2);
            announceWinner(field[0][0]);
            return true;
        }

        // Diagonale secondaire
        if (!field[0][2].isEmpty() &&
                field[0][2].equals(field[1][1]) &&
                field[0][2].equals(field[2][0])) {
            highlightWinnerCells(0, 2, 1, 1, 2, 0);
            announceWinner(field[0][2]);
            return true;
        }

        return false;
    }

    private void highlightWinnerCells(int x1, int y1, int x2, int y2, int x3, int y3) {
        // Animer les cellules gagnantes
        buttons[x1][y1].setBackgroundColor(Color.parseColor("#4CAF50"));
        buttons[x2][y2].setBackgroundColor(Color.parseColor("#4CAF50"));
        buttons[x3][y3].setBackgroundColor(Color.parseColor("#4CAF50"));

        // Animation de pulsation
        Animation pulse = AnimationUtils.loadAnimation(this, R.anim.pulse);
        buttons[x1][y1].startAnimation(pulse);
        buttons[x2][y2].startAnimation(pulse);
        buttons[x3][y3].startAnimation(pulse);
    }

    private void announceWinner(String winner) {
        gameActive = false;

        // Désactiver tous les boutons
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                buttons[i][j].setEnabled(false);
            }
        }

        new Handler().postDelayed(() -> {
            showFullscreenResult(winner);
        }, 1000);
    }

    private void showFullscreenResult(String winner) {
        SharedPreferences prefs = getSharedPreferences("XOGamePrefs", MODE_PRIVATE);
        String playerXName = prefs.getString("player1", "Joueur X");
        String playerOName = prefs.getString("player2", "Joueur O");

        // Afficher les joueurs
        tvPlayers.setText(String.format("❌ %s   vs   ⭕ %s", playerXName, playerOName));

        // Date et heure
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy - HH:mm", Locale.getDefault());
        String currentDateTime = sdf.format(new Date());
        tvDateTime.setText("📅 " + currentDateTime);

        // Durée
        long gameEndTime = System.currentTimeMillis();
        int durationSeconds = (int) ((gameEndTime - gameStartTime) / 1000);
        int minutes = durationSeconds / 60;
        int seconds = durationSeconds % 60;
        tvDuration.setText(String.format("⏱️ %02d:%02d", minutes, seconds));

        // Configurer selon le résultat
        if (winner.equals("draw")) {
            tvResultIcon.setText("⚖️");
            tvResultTitle.setText("MATCH NUL !");
            tvResultTitle.setTextColor(Color.parseColor("#FFD700"));
            tvResultMessage.setText("Aucun gagnant cette fois !");
        } else if (winner.equals("X")) {
            tvResultIcon.setText("🏆");
            tvResultTitle.setText("VICTOIRE !");
            tvResultTitle.setTextColor(Color.parseColor("#FF4081"));
            tvResultMessage.setText(playerXName + " remporte la partie !");
        } else {
            tvResultIcon.setText("🏆");
            tvResultTitle.setText("VICTOIRE !");
            tvResultTitle.setTextColor(Color.parseColor("#03A9F4"));
            tvResultMessage.setText(playerOName + " remporte la partie !");
        }

        // Sauvegarder le résultat
        saveGameResult(winner, playerXName, playerOName, currentDateTime, durationSeconds);

        // Afficher avec animation
        fullscreenResultContainer.setVisibility(View.VISIBLE);
        fullscreenResultContainer.setAlpha(0f);
        fullscreenResultContainer.animate()
                .alpha(1f)
                .setDuration(500)
                .start();

        animateResultElements();
    }

    private void saveGameResult(String winner, String playerXName, String playerOName,
                                String dateTime, int duration) {
        try {
            GameResult gameResult = new GameResult();
            gameResult.setPlayerXName(playerXName);
            gameResult.setPlayerOName(playerOName);

            String[] dateTimeParts = dateTime.split(" - ");
            gameResult.setGameDate(dateTimeParts[0]);
            gameResult.setGameTime(dateTimeParts[1]);

            gameResult.setDuration(duration);
            gameResult.setGameType("normal");

            if (winner.equals("draw")) {
                gameResult.setDraw(true);
                gameResult.setWinner("draw");
                gameResult.setWinnerName("Match nul");
            } else {
                gameResult.setDraw(false);
                gameResult.setWinner(winner);
                gameResult.setWinnerName(winner.equals("X") ? playerXName : playerOName);
            }

            long result = dbHelper.addGameResult(gameResult);

            if (result != -1) {
                Log.d("GameActivity", "Partie sauvegardée avec ID: " + result);
            } else {
                Log.e("GameActivity", "Erreur lors de la sauvegarde");
            }
        } catch (Exception e) {
            Log.e("GameActivity", "Erreur saveGameResult: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void hideFullscreenResult() {
        fullscreenResultContainer.animate()
                .alpha(0f)
                .setDuration(300)
                .withEndAction(() -> fullscreenResultContainer.setVisibility(View.GONE))
                .start();
    }

    private void animateResultElements() {
        // Animation de l'icône
        tvResultIcon.setScaleX(0f);
        tvResultIcon.setScaleY(0f);
        tvResultIcon.setRotation(-180f);
        tvResultIcon.animate()
                .scaleX(1f)
                .scaleY(1f)
                .rotation(0f)
                .setDuration(1000)
                .setInterpolator(new OvershootInterpolator())
                .start();

        // Animation des autres éléments
        Animation fadeInUp = AnimationUtils.loadAnimation(this, R.anim.fade_in_up);
        tvResultTitle.startAnimation(fadeInUp);
        tvResultMessage.startAnimation(fadeInUp);
        tvPlayers.startAnimation(fadeInUp);
        tvDateTime.startAnimation(fadeInUp);
        tvDuration.startAnimation(fadeInUp);

        // Animation des boutons avec délai
        new Handler().postDelayed(() -> {
            btnReplay.startAnimation(fadeInUp);
            btnViewScores.startAnimation(fadeInUp);
            btnCloseResult.startAnimation(fadeInUp);
            btnMainMenu.startAnimation(fadeInUp);
        }, 200);
    }

    private void resetGame() {
        gameActive = true;
        playerXTurn = true;
        roundCount = 0;
        gameStartTime = System.currentTimeMillis();

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (buttons[i][j] != null) {
                    buttons[i][j].setText("");
                    buttons[i][j].setBackgroundResource(R.drawable.cell_border);
                    buttons[i][j].setEnabled(true);

                    // Animation de réinitialisation
                    buttons[i][j].startAnimation(
                            AnimationUtils.loadAnimation(this, R.anim.fade_in));
                }
            }
        }

        updatePlayerTurn();

        // Animation du texte du tour
        tvPlayerTurn.startAnimation(
                AnimationUtils.loadAnimation(this, R.anim.fade_in_out));
    }

    private void updatePlayerTurn() {
        SharedPreferences prefs = getSharedPreferences("XOGamePrefs", MODE_PRIVATE);
        String playerXName = prefs.getString("player1", "Joueur X");
        String playerOName = prefs.getString("player2", "Joueur O");

        if (playerXTurn) {
            tvPlayerTurn.setText(String.format("Tour: %s (❌)", playerXName));
            cardPlayerTurn.setCardBackgroundColor(Color.parseColor("#30FF4081"));
        } else {
            tvPlayerTurn.setText(String.format("Tour: %s (⭕)", playerOName));
            cardPlayerTurn.setCardBackgroundColor(Color.parseColor("#3003A9F4"));
        }
    }

    // Navigation
    public void onSettingsClick(View view) {
        Intent intent = new Intent(this, SettingsActivity.class);
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    public void onScoresClick(View view) {
        Intent intent = new Intent(this, ScoreActivity.class);
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    public void onMainMenuClick(View view) {
        finish();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    @Override
    protected void onResume() {
        super.onResume();
        updatePlayerTurn();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}