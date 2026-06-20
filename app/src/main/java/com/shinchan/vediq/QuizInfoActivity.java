package com.shinchan.vediq;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class QuizInfoActivity extends AppCompatActivity {

    // Constants for Scoring
    private static final int MARKS_PER_QUESTION = 5;
    private static final int TOTAL_QUESTIONS = 5;
    private TextView txtSubjectTitle;
    private RadioGroup rgDifficulty;
    private Button btnStartQuiz;
    private String selectedSubject;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz_info);

        initViews();

        // Data from MainActivity
        selectedSubject = getIntent().getStringExtra("SUBJECT");
        if (selectedSubject == null) selectedSubject = "General"; // Fallback

        txtSubjectTitle.setText(selectedSubject + " Quiz");

        btnStartQuiz.setOnClickListener(v -> startQuizFlow());
    }

    private void initViews() {
        txtSubjectTitle = findViewById(R.id.txtSubjectTitle);
        rgDifficulty = findViewById(R.id.rgDifficulty);
        btnStartQuiz = findViewById(R.id.btnStartQuiz);
    }

    private void startQuizFlow() {
        int selectedId = rgDifficulty.getCheckedRadioButtonId();
        int timerValue;
        String difficulty;

        // Logic to determine difficulty and timer
        if (selectedId == R.id.rbModerate) {
            timerValue = 30;
            difficulty = "Moderate";
        } else if (selectedId == R.id.rbHard) {
            timerValue = 15;
            difficulty = "Hard";
        } else {
            timerValue = 45;
            difficulty = "Easy";
        }

        // Passing all data to QuizScreenActivity
        Intent intent = new Intent(QuizInfoActivity.this, QuizScreenActivity.class);
        intent.putExtra("SUBJECT", selectedSubject);
        intent.putExtra("TIMER", timerValue);
        intent.putExtra("DIFFICULTY", difficulty);
        intent.putExtra("MARKS_PER_QUES", MARKS_PER_QUESTION);
        intent.putExtra("TOTAL_QUES", TOTAL_QUESTIONS);

        startActivity(intent);
    }
}