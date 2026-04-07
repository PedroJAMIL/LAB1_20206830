package com.example.artemisquiz;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class GameActivity extends AppCompatActivity {

    private String difficulty;
    private int totalScore = 0;
    private int streak = 0;
    private int maxStreak = 0;
    private int correctCount = 0;
    private int totalHintsUsed = 0;
    private int currentQuestionIndex = 0;
    private long startTime;
    private String startDate;

    private TextView tvGameInfo, tvScore, tvQuestionNumber, tvQuestionText, tvQuestionScore;
    private RadioGroup rgOptions;
    private RadioButton[] rbOptions = new RadioButton[4];
    private Button btnPrev, btnNext, btnHint, btnBackToDiff, btnProfileInGame;

    private String[] questions = {
            "¿Cuál es el objetivo principal del programa Artemis de la NASA?",
            "¿Qué cohete es el pilar central de las misiones Artemis?",
            "¿Cómo se llama la nave espacial diseñada para tripulación?",
            "¿En qué año se lanzó con éxito la misión Artemis I?",
            "¿Cómo se llama la futura estación en órbita lunar del programa?"
    };

    private String[][] options = {
            {"Colonizar Marte", "Regresar a la Luna", "Extraer oro de asteroides", "Llegar a Júpiter"},
            {"Falcon Heavy", "Saturn V", "SLS (Space Launch System)", "Starship"},
            {"Starliner", "Orion", "Dragon 2", "Vostok"},
            {"2020", "2021", "2022", "2023"},
            {"ISS", "Gateway", "Lunar Base Alpha", "Skylab 2"}
    };

    private int[] correctAnswers = {1, 2, 1, 2, 1};

    private List<Integer> questionOrder = new ArrayList<>();
    private int[] userSelections = {-1, -1, -1, -1, -1};
    private int[] questionScores = {0, 0, 0, 0, 0};
    private boolean[] hintUsedAt = {false, false, false, false, false};
    private boolean[][] optionHidden = new boolean[5][4];

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        difficulty = getIntent().getStringExtra("DIFFICULTY");
        startTime = System.currentTimeMillis();
        startDate = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());

        GlobalData.activeSession = new GameSession(startDate, difficulty, "En curso", 0, 0, 0, 0, false, false);

        initUI();
        setupQuestionOrder();
        updateUI();

        btnNext.setOnClickListener(v -> {
            if (currentQuestionIndex < 4) {
                currentQuestionIndex++;
                updateUI();
            } else {
                finishGame(true);
            }
        });

        btnPrev.setOnClickListener(v -> {
            if (currentQuestionIndex > 0) {
                currentQuestionIndex--;
                updateUI();
            }
        });

        btnHint.setOnClickListener(v -> useHint());
        btnBackToDiff.setOnClickListener(v -> onBackPressed());
        btnProfileInGame.setOnClickListener(v -> {
            updateActiveSession();
            startActivity(new Intent(this, ProfileActivity.class));
        });
    }

    private void initUI() {
        tvGameInfo = findViewById(R.id.tvGameInfo);
        tvScore = findViewById(R.id.tvScore);
        tvQuestionNumber = findViewById(R.id.tvQuestionNumber);
        tvQuestionText = findViewById(R.id.tvQuestionText);
        tvQuestionScore = findViewById(R.id.tvQuestionScore);
        rgOptions = findViewById(R.id.rgOptions);
        rbOptions[0] = findViewById(R.id.rbOption1);
        rbOptions[1] = findViewById(R.id.rbOption2);
        rbOptions[2] = findViewById(R.id.rbOption3);
        rbOptions[3] = findViewById(R.id.rbOption4);
        btnPrev = findViewById(R.id.btnPrev);
        btnNext = findViewById(R.id.btnNext);
        btnHint = findViewById(R.id.btnHint);
        btnBackToDiff = findViewById(R.id.btnBackToDiff);
        btnProfileInGame = findViewById(R.id.btnProfileInGame);
        tvGameInfo.setText("Dificultad: " + difficulty);
    }

    private void setupQuestionOrder() {
        for (int i = 0; i < 5; i++) questionOrder.add(i);
        Collections.shuffle(questionOrder);
    }

    private void updateUI() {
        int qIdx = questionOrder.get(currentQuestionIndex);
        tvQuestionNumber.setText("Pregunta " + (currentQuestionIndex + 1) + "/5");
        tvQuestionText.setText(questions[qIdx]);
        tvScore.setText("Puntaje Total: " + totalScore);
        btnHint.setText("Pista (" + (3 - totalHintsUsed) + " disp.)");

        if (userSelections[currentQuestionIndex] != -1) {
            tvQuestionScore.setVisibility(View.VISIBLE);
            tvQuestionScore.setText("Puntos en esta pregunta: " + questionScores[currentQuestionIndex]);
            tvQuestionScore.setTextColor(questionScores[currentQuestionIndex] > 0 ? Color.GREEN : Color.RED);
        } else {
            tvQuestionScore.setVisibility(View.GONE);
        }

        // RESET COMPLETO DE RADIOGROUP
        rgOptions.setOnCheckedChangeListener(null);
        rgOptions.clearCheck();

        for (int i = 0; i < 4; i++) {
            rbOptions[i].setText(options[qIdx][i]);
            rbOptions[i].setVisibility(optionHidden[currentQuestionIndex][i] ? View.INVISIBLE : View.VISIBLE);
            rbOptions[i].setChecked(false); // Limpieza manual obligatoria
            
            if (userSelections[currentQuestionIndex] != -1) {
                rbOptions[i].setEnabled(false);
                if (i == correctAnswers[qIdx]) {
                    rbOptions[i].setTextColor(Color.GREEN);
                } else if (i == userSelections[currentQuestionIndex]) {
                    rbOptions[i].setTextColor(Color.RED);
                } else {
                    rbOptions[i].setTextColor(Color.BLACK);
                }
                // Restaurar selección si existe
                if (i == userSelections[currentQuestionIndex]) {
                    rbOptions[i].setChecked(true);
                }
            } else {
                rbOptions[i].setEnabled(true);
                rbOptions[i].setTextColor(Color.BLACK);
            }
        }

        rgOptions.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId != -1 && userSelections[currentQuestionIndex] == -1) {
                int selectedIdx = -1;
                if (checkedId == R.id.rbOption1) selectedIdx = 0;
                else if (checkedId == R.id.rbOption2) selectedIdx = 1;
                else if (checkedId == R.id.rbOption3) selectedIdx = 2;
                else if (checkedId == R.id.rbOption4) selectedIdx = 3;
                processAnswer(selectedIdx);
            }
        });

        btnPrev.setEnabled(currentQuestionIndex > 0);
        btnNext.setEnabled(userSelections[currentQuestionIndex] != -1);
        btnNext.setText(currentQuestionIndex == 4 ? "Finalizar" : "Siguiente");
        btnHint.setEnabled(userSelections[currentQuestionIndex] == -1 && totalHintsUsed < 3 && !hintUsedAt[currentQuestionIndex]);
    }

    private void processAnswer(int selectedIdx) {
        int qIdx = questionOrder.get(currentQuestionIndex);
        userSelections[currentQuestionIndex] = selectedIdx;

        boolean isCorrect = (selectedIdx == correctAnswers[qIdx]);
        int basePoints = difficulty.equals("Fácil") ? 2 : 4;
        int penalty = difficulty.equals("Fácil") ? 3 : 6;
        int qScore = 0;

        if (isCorrect) {
            streak = (streak < 0) ? 1 : streak + 1;
            if (streak > maxStreak) maxStreak = streak;
            correctCount++;
            int bonus = Math.max(0, streak - 1);
            qScore = basePoints + bonus;
        } else {
            streak = (streak > 0) ? -1 : streak - 1;
            int penaltyAccumulated = Math.abs(streak) - 1;
            qScore = -(penalty + penaltyAccumulated);
        }
        
        questionScores[currentQuestionIndex] = qScore;
        totalScore += qScore;
        updateActiveSession();
        updateUI();
    }

    private void useHint() {
        int qIdx = questionOrder.get(currentQuestionIndex);
        int correctIdx = correctAnswers[qIdx];
        List<Integer> incorrectIndices = new ArrayList<>();
        for (int i = 0; i < 4; i++) if (i != correctIdx) incorrectIndices.add(i);
        Collections.shuffle(incorrectIndices);

        optionHidden[currentQuestionIndex][incorrectIndices.get(0)] = true;
        optionHidden[currentQuestionIndex][incorrectIndices.get(1)] = true;
        hintUsedAt[currentQuestionIndex] = true;
        totalHintsUsed++;
        totalScore -= 2;
        updateActiveSession();
        updateUI();
    }

    private void updateActiveSession() {
        if (GlobalData.activeSession != null) {
            GlobalData.activeSession.score = totalScore;
            GlobalData.activeSession.correctCount = correctCount;
            GlobalData.activeSession.maxStreak = maxStreak;
            GlobalData.activeSession.hintsUsed = totalHintsUsed;
            long durationMillis = System.currentTimeMillis() - startTime;
            GlobalData.activeSession.duration = (durationMillis / 1000) + "s (En curso)";
        }
    }

    private void finishGame(boolean completed) {
        long durationMillis = System.currentTimeMillis() - startTime;
        String duration = (durationMillis / 1000) + "s";
        
        GameSession session = new GameSession(startDate, difficulty, duration, totalHintsUsed, totalScore, correctCount, maxStreak, completed, !completed);
        GlobalData.history.add(session);
        GlobalData.activeSession = null;

        if (completed) {
            Intent intent = new Intent(this, ResultActivity.class);
            intent.putExtra("SCORE", totalScore);
            intent.putExtra("PLAYER_NAME", GlobalData.playerName);
            startActivity(intent);
        } else {
            startActivity(new Intent(this, DifficultyActivity.class));
        }
        finish();
    }

    @Override
    public void onBackPressed() {
        finishGame(false);
    }
}