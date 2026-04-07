package com.example.artemisquiz;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Si ya hay un nombre, ir directo a dificultad
        if (GlobalData.playerName != null && !GlobalData.playerName.isEmpty()) {
            startActivity(new Intent(this, DifficultyActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);

        EditText etName = findViewById(R.id.etName);
        Button btnStart = findViewById(R.id.btnStart);

        btnStart.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            if (name.isEmpty()) {
                Toast.makeText(this, "Por favor, ingresa tu nombre", Toast.LENGTH_SHORT).show();
            } else {
                GlobalData.playerName = name;
                Intent intent = new Intent(MainActivity.this, DifficultyActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }
}

// Estructuras de datos globales en el mismo archivo para cumplir restricciones
class GlobalData {
    public static String playerName = null;
    public static List<GameSession> history = new ArrayList<>();
    public static GameSession activeSession = null;
}

class GameSession {
    String date;
    String difficulty;
    String duration;
    int hintsUsed;
    int score;
    int correctCount;
    int maxStreak;
    boolean isCompleted;
    boolean isCancelled;

    public GameSession(String date, String difficulty, String duration, int hintsUsed, int score, int correctCount, int maxStreak, boolean isCompleted, boolean isCancelled) {
        this.date = date;
        this.difficulty = difficulty;
        this.duration = duration;
        this.hintsUsed = hintsUsed;
        this.score = score;
        this.correctCount = correctCount;
        this.maxStreak = maxStreak;
        this.isCompleted = isCompleted;
        this.isCancelled = isCancelled;
    }
}