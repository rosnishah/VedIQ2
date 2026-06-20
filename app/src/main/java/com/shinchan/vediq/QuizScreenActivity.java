package com.shinchan.vediq;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class QuizScreenActivity extends AppCompatActivity {

    private TextView txtTimer, txtQuestion, txtSubjectName, txtQuestionCount;
    private Button btn1, btn2, btn3, btn4;

    private DatabaseHelper dbHelper;
    private ArrayList<QuestionModel> questionList;
    private CountDownTimer countDownTimer;

    private int currentQuestionIndex = 0;
    private int score = 0;
    private int timerValuePerQuestion;
    private String subject, difficulty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz_screen);

        initViews();

        // Data from Intent
        subject = getIntent().getStringExtra("SUBJECT");
        difficulty = getIntent().getStringExtra("DIFFICULTY");
        timerValuePerQuestion = getIntent().getIntExtra("TIMER", 45);

        txtSubjectName.setText(subject + " - " + difficulty);

        dbHelper = new DatabaseHelper(this);
        loadQuestionsFromDB();

        if (questionList != null && !questionList.isEmpty()) {
            displayQuestion();
        } else {
            Toast.makeText(this, "Questions coming soon!", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initViews() {
        txtTimer = findViewById(R.id.txtTimer);
        txtQuestion = findViewById(R.id.txtQuestion);
        txtSubjectName = findViewById(R.id.txtSubjectName);
        txtQuestionCount = findViewById(R.id.txtQuestionCount);
        btn1 = findViewById(R.id.btnOpt1);
        btn2 = findViewById(R.id.btnOpt2);
        btn3 = findViewById(R.id.btnOpt3);
        btn4 = findViewById(R.id.btnOpt4);
    }

    private void loadQuestionsFromDB() {
        questionList = new ArrayList<>();
        Cursor cursor = dbHelper.getQuizQuestions(subject, difficulty);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                // Adjust indices based on your DatabaseHelper column order
                QuestionModel q = new QuestionModel(
                        cursor.getString(cursor.getColumnIndexOrThrow("question_text")),
                        cursor.getString(cursor.getColumnIndexOrThrow("option1")),
                        cursor.getString(cursor.getColumnIndexOrThrow("option2")),
                        cursor.getString(cursor.getColumnIndexOrThrow("option3")),
                        cursor.getString(cursor.getColumnIndexOrThrow("option4")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("correct_option"))
                );
                questionList.add(q);
            } while (cursor.moveToNext());
            cursor.close();
        }
    }

    private void displayQuestion() {
        if (currentQuestionIndex < questionList.size()) {
            QuestionModel currentQ = questionList.get(currentQuestionIndex);

            txtQuestion.setText(currentQ.getQuestion());
            btn1.setText(currentQ.getOpt1());
            btn2.setText(currentQ.getOpt2());
            btn3.setText(currentQ.getOpt3());
            btn4.setText(currentQ.getOpt4());

            txtQuestionCount.setText("Question: " + (currentQuestionIndex + 1) + "/" + questionList.size());

            startTimer();
        } else {
            goToScoreScreen();
        }
    }

    private void startTimer() {
        if (countDownTimer != null) countDownTimer.cancel();

        countDownTimer = new CountDownTimer(timerValuePerQuestion * 1000L, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                txtTimer.setText((millisUntilFinished / 1000) + "s");
            }

            @Override
            public void onFinish() {
                handleNextQuestion();
            }
        }.start();
    }

    public void onOptionClick(View v) {
        if (countDownTimer != null) countDownTimer.cancel();

        int selectedOption = 0;
        int id = v.getId();

        if (id == R.id.btnOpt1) selectedOption = 1;
        else if (id == R.id.btnOpt2) selectedOption = 2;
        else if (id == R.id.btnOpt3) selectedOption = 3;
        else if (id == R.id.btnOpt4) selectedOption = 4;

        // Scoring: 5 marks per question
        if (selectedOption == questionList.get(currentQuestionIndex).getCorrectAns()) {
            score += 5;
            Toast.makeText(this, "Right! +5", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Incorrect", Toast.LENGTH_SHORT).show();
        }

        handleNextQuestion();
    }

    private void handleNextQuestion() {
        currentQuestionIndex++;
        displayQuestion();
    }

    private void goToScoreScreen() {
        // Save score before moving
        saveQuizScore();

        Intent intent = new Intent(this, ScoreScreenActivity.class);
        intent.putExtra("FINAL_SCORE", score);
        intent.putExtra("TOTAL_QUES", questionList.size());
        intent.putExtra("SUBJECT", subject);
        startActivity(intent);
        finish();
    }

    private void saveQuizScore() {
        android.content.SharedPreferences sp = getSharedPreferences("UserSession", MODE_PRIVATE);
        String email = sp.getString("userEmail", "");
        if (!email.isEmpty()) {
            dbHelper.saveScore(email, subject, score);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) countDownTimer.cancel();
    }
}