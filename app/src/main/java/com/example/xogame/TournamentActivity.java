package com.example.xogame;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.RadioGroup;
import android.widget.Toast;

public class TournamentActivity extends AppCompatActivity {

    private CardView cardTournament3, cardTournament4;
    private RadioGroup radioGroupPlayers;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tournament);

        cardTournament3 = findViewById(R.id.card_tournament_3);
        cardTournament4 = findViewById(R.id.card_tournament_4);
        radioGroupPlayers = findViewById(R.id.radio_group_players);

        setupClickListeners();
    }

    private void setupClickListeners() {
        cardTournament3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startTournament(3);
            }
        });

        cardTournament4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startTournament(4);
            }
        });
    }

    private void startTournament(int matchCount) {
        int selectedId = radioGroupPlayers.getCheckedRadioButtonId();
        String participants = "";

        if (selectedId == R.id.radio_player_2) {
            participants = "2";
        } else if (selectedId == R.id.radio_player_4) {
            participants = "4";
        } else {
            Toast.makeText(this, "Veuillez sélectionner le nombre de joueurs", Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(this, "Tournoi à " + matchCount + " matchs démarré!", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, GameActivity.class);
        intent.putExtra("TOURNAMENT", true);
        intent.putExtra("MATCH_COUNT", matchCount);
        startActivity(intent);
    }

    public void onBackClick(View view) {
        finish();
    }
}