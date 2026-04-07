package com.example.artemisquiz;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class ResultActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        int score = getIntent().getIntExtra("SCORE", 0);
        String name = getIntent().getStringExtra("PLAYER_NAME");

        TextView tvPlayerNameResult = findViewById(R.id.tvPlayerNameResult);
        TextView tvFinalScore = findViewById(R.id.tvFinalScore);
        Button btnRestart = findViewById(R.id.btnRestart);

        tvPlayerNameResult.setText("Jugador: " + name);
        tvFinalScore.setText("Puntaje Final: " + score);

        if (score >= 0) {
            tvFinalScore.setTextColor(Color.GREEN);
        } else {
            tvFinalScore.setTextColor(Color.RED);
        }

        btnRestart.setOnClickListener(v -> {
            // Regresar a la selección de dificultad directamente, ya que el nombre está en GlobalData
            Intent intent = new Intent(ResultActivity.this, DifficultyActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });
    }
}