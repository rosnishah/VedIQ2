package com.shinchan.vediq;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ScoreScreenActivity extends AppCompatActivity {

    private TextView txtFinalScore, txtFeedback;
    private Button btnPlayAgain, btnExit;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_score_screen);

        initViews();
        dbHelper = new DatabaseHelper(this);

        // Data from QuizScreenActivity
        int score = getIntent().getIntExtra("FINAL_SCORE", 0);
        int totalQuestions = getIntent().getIntExtra("TOTAL_QUES", 5);
        String subjectName = getIntent().getStringExtra("SUBJECT_NAME");

        if (subjectName == null) subjectName = "General Quiz";

        // Total marks calculation (5 per question)
        int totalPossibleMarks = totalQuestions * 5;
        txtFinalScore.setText("Your Score: " + score + " / " + totalPossibleMarks);

        setFeedback(score, totalPossibleMarks);

        // Database entry - REMOVED (Already saved in QuizScreenActivity)
        // saveScoreToDB(score, subjectName);

        // Click Listeners
        btnPlayAgain.setOnClickListener(v -> {
            Intent intent = new Intent(ScoreScreenActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP); // Stack clear karega
            startActivity(intent);
            finish();
        });

        btnExit.setOnClickListener(v -> finishAffinity()); // Pure app ko close karega
    }

    private void initViews() {
        txtFinalScore = findViewById(R.id.txtFinalScore);
        txtFeedback = findViewById(R.id.txtFeedback);
        btnPlayAgain = findViewById(R.id.btnPlayAgain);
        btnExit = findViewById(R.id.btnExit);
    }

    private void setFeedback(int score, int maxMarks) {
        double percentage = ((double) score / maxMarks) * 100;

        if (percentage >= 90) {
            txtFeedback.setText("Excellent! You're a Genius! 🏆");
        } else if (percentage >= 60) {
            txtFeedback.setText("Good Job! Keep Improving. 👍");
        } else {
            txtFeedback.setText("Need more practice! Try again. ✍️");
        }
    }

    private void saveScoreToDB(int finalScore, String subjectName) {
        SharedPreferences sp = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        String email = sp.getString("userEmail", "Guest");

        // Save progress only if logged in
        if (!email.equals("Guest")) {
            dbHelper.saveScore(email, subjectName, finalScore);
        }
    }
}