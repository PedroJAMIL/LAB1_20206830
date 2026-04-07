package com.example.artemisquiz;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Random;

public class DifficultyActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_difficulty);

        TextView tvWelcome = findViewById(R.id.tvWelcome);
        tvWelcome.setText("Hola, " + GlobalData.playerName);

        Button btnEasy = findViewById(R.id.btnEasy);
        Button btnHard = findViewById(R.id.btnHard);
        Button btnRandom = findViewById(R.id.btnRandom);
        Button btnBackToLogin = findViewById(R.id.btnBackToLogin);
        Button btnProfileTop = findViewById(R.id.btnProfileTop);

        btnEasy.setOnClickListener(v -> startGame("Fácil"));
        btnHard.setOnClickListener(v -> startGame("Difícil"));
        btnRandom.setOnClickListener(v -> {
            String[] diffs = {"Fácil", "Difícil"};
            startGame(diffs[new Random().nextInt(diffs.length)]);
        });

        btnBackToLogin.setOnClickListener(v -> {
            GlobalData.playerName = null; // Resetear nombre para permitir nuevo ingreso
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });

        btnProfileTop.setOnClickListener(v -> {
            startActivity(new Intent(this, ProfileActivity.class));
        });
    }

    private void startGame(String difficulty) {
        Intent intent = new Intent(DifficultyActivity.this, GameActivity.class);
        intent.putExtra("DIFFICULTY", difficulty);
        startActivity(intent);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);
        finish();
    }
}