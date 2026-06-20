package com.shinchan.vediq;

public class QuestionModel {
    private String question;
    private String opt1;
    private String opt2;
    private String opt3;
    private String opt4;
    private int correctAns;

    // Parameterized Constructor
    public QuestionModel(String question, String opt1, String opt2, String opt3, String opt4, int correctAns) {
        this.question = question;
        this.opt1 = opt1;
        this.opt2 = opt2;
        this.opt3 = opt3;
        this.opt4 = opt4;
        this.correctAns = correctAns;
    }

    // Default Constructor (Optional but good practice)
    public QuestionModel() {
    }

    // --- GETTERS ---
    public String getQuestion() {
        return question;
    }

    // --- SETTERS (Agar kabhi data modify karna ho) ---
    public void setQuestion(String question) {
        this.question = question;
    }

    public String getOpt1() {
        return opt1;
    }

    public void setOpt1(String opt1) {
        this.opt1 = opt1;
    }

    public String getOpt2() {
        return opt2;
    }

    public void setOpt2(String opt2) {
        this.opt2 = opt2;
    }

    public String getOpt3() {
        return opt3;
    }

    public void setOpt3(String opt3) {
        this.opt3 = opt3;
    }

    public String getOpt4() {
        return opt4;
    }

    public void setOpt4(String opt4) {
        this.opt4 = opt4;
    }

    public int getCorrectAns() {
        return correctAns;
    }

    public void setCorrectAns(int correctAns) {
        this.correctAns = correctAns;
    }
}