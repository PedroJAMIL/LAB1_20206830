package com.example.artemisquiz;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;

public class ProfileActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        TextView tvStats = findViewById(R.id.tvStats);
        ListView lvHistory = findViewById(R.id.lvHistory);
        findViewById(R.id.btnBackFromProfile).setOnClickListener(v -> finish());

        // Combinar historial con partida activa si existe
        List<GameSession> allSessions = new ArrayList<>(GlobalData.history);
        if (GlobalData.activeSession != null) {
            allSessions.add(0, GlobalData.activeSession); // Mostrar partida en curso arriba
        }

        // Cálculos
        int totalGames = GlobalData.history.size();
        int globalMaxStreak = 0;
        int totalCorrect = 0;
        int sumScore = 0;

        for (GameSession s : GlobalData.history) {
            if (s.maxStreak > globalMaxStreak) globalMaxStreak = s.maxStreak;
            totalCorrect += s.correctCount;
            sumScore += s.score;
        }

        double avgScore = totalGames > 0 ? (double) sumScore / totalGames : 0;
        double pct = (totalGames > 0) ? (double) totalCorrect / (totalGames * 5) * 100 : 0;

        tvStats.setText("Jugador: " + GlobalData.playerName + "\n" +
                        "Fecha Inicio: " + (allSessions.isEmpty() ? "-" : allSessions.get(allSessions.size()-1).date) + "\n" +
                        "Partidas: " + totalGames + "\n" +
                        "Mejor Racha: " + globalMaxStreak + "\n" +
                        "Aciertos: " + String.format("%.1f", pct) + "%\n" +
                        "Promedio: " + String.format("%.2f", avgScore));

        ArrayAdapter<GameSession> adapter = new ArrayAdapter<GameSession>(this, android.R.layout.simple_list_item_1, allSessions) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                TextView text = (TextView) super.getView(position, convertView, parent);
                GameSession s = getItem(position);
                
                String info;
                if (s == GlobalData.activeSession) {
                    info = "[EN CURSO] " + s.date + " | " + s.difficulty + " | " + s.duration + " | Puntos: " + s.score;
                    text.setTextColor(Color.BLUE);
                } else {
                    String status = s.isCancelled ? "Canceló" : "Puntos: " + s.score;
                    info = s.date + " | " + s.difficulty + " | " + s.duration + " | Pistas: " + s.hintsUsed + " | " + status;
                    text.setTextColor(s.score >= 0 ? Color.GREEN : Color.RED);
                }
                
                text.setText(info);
                return text;
            }
        };

        lvHistory.setAdapter(adapter);
    }
}