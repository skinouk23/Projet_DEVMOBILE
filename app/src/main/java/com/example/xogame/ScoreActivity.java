package com.example.xogame;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.OvershootInterpolator;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.example.xogame.database.DatabaseHelper;
import com.example.xogame.models.GameResult;
import com.example.xogame.models.PlayerStats;

import java.util.ArrayList;
import java.util.List;

public class ScoreActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private RecyclerView recyclerViewGames;
    private TextView tvEmptyGames, tvTotalGames, tvBestPlayer;
    private Button btnBack, btnRefresh, btnClear;
    private CardView cardStats;
    private TextView tvStatsWins, tvStatsLosses, tvStatsDraws;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_score);

        // Initialiser la base de données
        dbHelper = new DatabaseHelper(this);

        // Initialiser TOUTES les vues avec les IDs CORRECTS
        initializeViews();

        // Configurer les boutons
        setupButtons();

        // Charger les données
        loadScoreData();

        // Animation d'entrée
        animateEntrance();
    }

    private void initializeViews() {
        // RecyclerView
        recyclerViewGames = findViewById(R.id.recycler_view_games);

        // TextViews
        tvEmptyGames = findViewById(R.id.tv_empty_games);
        tvTotalGames = findViewById(R.id.tv_total_games);
        tvBestPlayer = findViewById(R.id.tv_best_player);

        // Boutons
        btnBack = findViewById(R.id.btn_back);
        btnRefresh = findViewById(R.id.btn_refresh);
        btnClear = findViewById(R.id.btn_clear);

        // Card et statistiques
        cardStats = findViewById(R.id.card_stats);
        tvStatsWins = findViewById(R.id.tv_stats_wins);
        tvStatsLosses = findViewById(R.id.tv_stats_losses);
        tvStatsDraws = findViewById(R.id.tv_stats_draws);

        // Configurer le RecyclerView
        if (recyclerViewGames != null) {
            recyclerViewGames.setLayoutManager(new LinearLayoutManager(this));
        }
    }

    private void setupButtons() {
        btnBack.setOnClickListener(v -> {
            Animation animation = AnimationUtils.loadAnimation(this, R.anim.button_click);
            v.startAnimation(animation);
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        btnRefresh.setOnClickListener(v -> {
            v.animate()
                    .rotationBy(360f)
                    .setDuration(500)
                    .withEndAction(() -> {
                        loadScoreData();
                        Toast.makeText(this, "Scores actualisés", Toast.LENGTH_SHORT).show();
                    })
                    .start();
        });

        btnClear.setOnClickListener(v -> {
            Animation animation = AnimationUtils.loadAnimation(this, R.anim.button_click);
            v.startAnimation(animation);
            clearAllScores();
        });
    }

    private void loadScoreData() {
        try {
            // Récupérer les données
            List<GameResult> games = dbHelper.getAllGames();
            List<PlayerStats> stats = dbHelper.getAllPlayerStats();

            // Afficher les statistiques
            displayStatistics(games, stats);

            // Afficher l'historique des parties
            displayGameHistory(games);

        } catch (Exception e) {
            Toast.makeText(this, "Erreur de chargement", Toast.LENGTH_SHORT).show();
        }
    }

    private void displayStatistics(List<GameResult> games, List<PlayerStats> stats) {
        // Nombre total de parties
        int totalGames = games != null ? games.size() : 0;
        tvTotalGames.setText(String.valueOf(totalGames));

        // Calculer les statistiques globales
        int totalWins = 0, totalLosses = 0, totalDraws = 0;

        if (stats != null && !stats.isEmpty()) {
            for (PlayerStats stat : stats) {
                totalWins += stat.getWins();
                totalLosses += stat.getLosses();
                totalDraws += stat.getDraws();
            }

            // Afficher les statistiques
            tvStatsWins.setText(String.valueOf(totalWins));
            tvStatsLosses.setText(String.valueOf(totalLosses));
            tvStatsDraws.setText(String.valueOf(totalDraws));

            // Trouver le meilleur joueur
            PlayerStats bestPlayer = stats.get(0);
            for (PlayerStats stat : stats) {
                if (stat.getWinPercentage() > bestPlayer.getWinPercentage()) {
                    bestPlayer = stat;
                }
            }

            String bestText = bestPlayer.getName() + " (" +
                    String.format("%.1f", bestPlayer.getWinPercentage()) + "%)";
            tvBestPlayer.setText(bestText);

            // Animer le meilleur joueur
            animateBestPlayer();
        } else {
            tvStatsWins.setText("0");
            tvStatsLosses.setText("0");
            tvStatsDraws.setText("0");
            tvBestPlayer.setText("Aucun joueur");
        }

        // Animer les statistiques
        animateStatsCard();
    }

    private void displayGameHistory(List<GameResult> games) {
        if (games == null || games.isEmpty()) {
            tvEmptyGames.setVisibility(View.VISIBLE);
            if (recyclerViewGames != null) {
                recyclerViewGames.setVisibility(View.GONE);
            }
        } else {
            tvEmptyGames.setVisibility(View.GONE);
            if (recyclerViewGames != null) {
                recyclerViewGames.setVisibility(View.VISIBLE);

                // Utiliser un adaptateur simple
                GameHistoryAdapter adapter = new GameHistoryAdapter(games);
                recyclerViewGames.setAdapter(adapter);

                // Animer l'apparition
                animateRecyclerView();
            }
        }
    }

    private void clearAllScores() {
        try {
            dbHelper.clearAllData();
            loadScoreData();
            Toast.makeText(this, "Tous les scores ont été effacés", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Erreur lors de l'effacement", Toast.LENGTH_SHORT).show();
        }
    }

    // ==================== ANIMATIONS ====================

    private void animateEntrance() {
        View rootView = findViewById(android.R.id.content);
        AlphaAnimation fadeIn = new AlphaAnimation(0.0f, 1.0f);
        fadeIn.setDuration(600);
        fadeIn.setFillAfter(true);
        rootView.startAnimation(fadeIn);
    }

    private void animateStatsCard() {
        cardStats.setAlpha(0f);
        cardStats.setScaleX(0.9f);
        cardStats.setScaleY(0.9f);

        cardStats.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(800)
                .setInterpolator(new OvershootInterpolator())
                .start();
    }

    private void animateBestPlayer() {
        tvBestPlayer.setAlpha(0f);
        tvBestPlayer.setTranslationX(-30f);

        tvBestPlayer.animate()
                .alpha(1f)
                .translationX(0f)
                .setDuration(700)
                .setStartDelay(300)
                .start();
    }

    private void animateRecyclerView() {
        if (recyclerViewGames != null) {
            recyclerViewGames.setAlpha(0f);
            recyclerViewGames.setTranslationY(50f);

            recyclerViewGames.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(800)
                    .setStartDelay(400)
                    .start();
        }
    }

    // ==================== ADAPTER ====================

    private class GameHistoryAdapter extends RecyclerView.Adapter<GameHistoryAdapter.ViewHolder> {

        private List<GameResult> games;

        public GameHistoryAdapter(List<GameResult> games) {
            this.games = games != null ? games : new ArrayList<>();
        }

        @Override
        public ViewHolder onCreateViewHolder(android.view.ViewGroup parent, int viewType) {
            // Créer une vue simple pour chaque élément
            TextView textView = new TextView(parent.getContext());
            textView.setPadding(20, 20, 20, 20);
            textView.setTextSize(16);
            textView.setBackgroundColor(Color.parseColor("#2A2A3E"));

            return new ViewHolder(textView);
        }

        @Override
        public void onBindViewHolder(ViewHolder holder, int position) {
            if (position < games.size()) {
                GameResult game = games.get(position);

                String resultText;
                int textColor;

                if (game.isDraw()) {
                    resultText = "⚖️ Match nul: " + game.getPlayerXName() + " vs " + game.getPlayerOName();
                    textColor = Color.parseColor("#F39C12");
                } else {
                    resultText = "🏆 " + game.getWinnerName() + " gagne: " +
                            game.getPlayerXName() + " vs " + game.getPlayerOName();
                    textColor = Color.parseColor("#27AE60");
                }

                holder.textView.setText(resultText);
                holder.textView.setTextColor(textColor);

                // Animation d'entrée
                holder.itemView.setAlpha(0f);
                holder.itemView.setTranslationY(20f);
                holder.itemView.animate()
                        .alpha(1f)
                        .translationY(0f)
                        .setDuration(300)
                        .setStartDelay(position * 100)
                        .start();
            }
        }

        @Override
        public int getItemCount() {
            return games.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView textView;

            ViewHolder(View itemView) {
                super(itemView);
                this.textView = (TextView) itemView;
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}