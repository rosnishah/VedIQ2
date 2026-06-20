package com.shinchan.vediq;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String TABLE_USERS = "Users";
    public static final String TABLE_QUESTIONS = "QuestionsBank";
    public static final String TABLE_SCORES = "UserScores";
    private static final String DATABASE_NAME = "VedIQ_Final.db";
    private static final int DATABASE_VERSION = 3;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_USERS + " (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, email TEXT, password TEXT)");
        db.execSQL("CREATE TABLE " + TABLE_QUESTIONS + " (id INTEGER PRIMARY KEY AUTOINCREMENT, subject TEXT, difficulty TEXT, question_text TEXT, option1 TEXT, option2 TEXT, option3 TEXT, option4 TEXT, correct_option INTEGER)");
        db.execSQL("CREATE TABLE " + TABLE_SCORES + " (id INTEGER PRIMARY KEY AUTOINCREMENT, user_email TEXT, subject TEXT, score INTEGER, quiz_date DATETIME DEFAULT CURRENT_TIMESTAMP)");

        insertAllQuestions(db);
    }

    // --- Missing Methods added for your Activities ---

    // 1. ProfileActivity ke liye: User ka name fetch karna
    public String getUserName(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT name FROM " + TABLE_USERS + " WHERE email=?", new String[]{email});
        if (cursor != null && cursor.moveToFirst()) {
            String name = cursor.getString(0);
            cursor.close();
            return name;
        }
        return "Guest";
    }

    // 2. ProgressActivity ke liye: User ki puri history
    public Cursor getUserProgress(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        // Indexing match karne ke liye query (s_subject, s_score, s_date)
        return db.rawQuery("SELECT id, user_email, subject as s_subject, score as s_score, quiz_date as s_date FROM " + TABLE_SCORES + " WHERE user_email=? ORDER BY id DESC", new String[]{email});
    }

    // --- Existing Methods (Logic Verified) ---

    public Cursor getQuizQuestions(String sub, String lvl) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_QUESTIONS + " WHERE subject=? AND difficulty=? ORDER BY RANDOM() LIMIT 5", new String[]{sub, lvl});
    }

    public void saveScore(String email, String sub, int score) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("user_email", email);
        v.put("subject", sub);
        v.put("score", score);
        db.insert(TABLE_SCORES, null, v);
    }

    public Cursor getUserStats(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT COUNT(*), SUM(score) FROM " + TABLE_SCORES + " WHERE user_email=?", new String[]{email});
    }

    public Cursor getLeaderboard() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT user_email, SUM(score) as total FROM " + TABLE_SCORES + " GROUP BY user_email ORDER BY total DESC LIMIT 10", null);
    }

    public boolean registerUser(String n, String e, String p) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("name", n);
        v.put("email", e);
        v.put("password", p);
        return db.insert(TABLE_USERS, null, v) != -1;
    }

    public boolean checkUserLogin(String e, String p) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE_USERS + " WHERE email=? AND password=?", new String[]{e, p});
        boolean exists = c.getCount() > 0;
        c.close();
        return exists;
    }

    // --- Data Insertion Logic ---
    private void insertAllQuestions(SQLiteDatabase db) {
        db.beginTransaction();
        try {
            // --- Logical Reasoning ---
            // Easy
            addQ(db, "Logical Reasoning", "Easy", "2, 4, 6, 8, ___", "9", "10", "12", "11", 2);
            addQ(db, "Logical Reasoning", "Easy", "Find the odd one out: Apple, Orange, Potato, Banana", "Apple", "Orange", "Potato", "Banana", 3);
            addQ(db, "Logical Reasoning", "Easy", "If CAT is 3120, what is DOG?", "4157", "4151", "5167", "4157", 1);
            addQ(db, "Logical Reasoning", "Easy", "What comes next in the sequence: A, C, E, G, ___", "H", "I", "J", "K", 2);
            addQ(db, "Logical Reasoning", "Easy", "Which number is missing: 5, 10, 15, __, 25", "18", "20", "22", "30", 2);

            // Moderate
            addQ(db, "Logical Reasoning", "Moderate", "If BOXER is coded as AQWGQ, what is the code for VISIT?", "UKRKU", "UKRKS", "WJKRU", "UKRKV", 1);
            addQ(db, "Logical Reasoning", "Moderate", "Point A is 10m North of B. C is 10m East of B. Direction of A from C?", "North-West", "North-East", "South-West", "South-East", 1);
            addQ(db, "Logical Reasoning", "Moderate", "Complete the series: 1, 4, 9, 16, 25, ___", "30", "36", "40", "49", 2);
            addQ(db, "Logical Reasoning", "Moderate", "If 'Red' means 'Green', 'Green' means 'Blue', what is the color of grass?", "Red", "Green", "Blue", "Yellow", 3);
            addQ(db, "Logical Reasoning", "Moderate", "Clock shows 3:00. If minute hand points North, where does hour hand point?", "East", "West", "South", "North", 1);

            // Hard
            addQ(db, "Logical Reasoning", "Hard", "A is the mother of B. B is the sister of C. C is the father of D. How is A related to D?", "Mother", "Grandmother", "Aunt", "Daughter", 2);
            addQ(db, "Logical Reasoning", "Hard", "Seven people are in a circle. If everyone shakes hands once, total handshakes?", "21", "42", "49", "14", 1);
            addQ(db, "Logical Reasoning", "Hard", "Find missing: 2, 6, 12, 20, 30, ___", "40", "42", "44", "46", 2);
            addQ(db, "Logical Reasoning", "Hard", "If 5+3=28, 9+1=810, 8+6=214, then 7+3=?", "410", "104", "541", "413", 1);
            addQ(db, "Logical Reasoning", "Hard", "A cube is painted red on all sides and cut into 27 small cubes. How many have no side painted?", "1", "8", "4", "0", 1);

            // --- General Knowledge ---
            // Easy
            addQ(db, "General Knowledge", "Easy", "Who is the Prime Minister of India (2024)?", "Rahul Gandhi", "Narendra Modi", "Amit Shah", "Arvind Kejriwal", 2);
            addQ(db, "General Knowledge", "Easy", "Which is the largest ocean on Earth?", "Atlantic", "Indian", "Pacific", "Arctic", 3);
            addQ(db, "General Knowledge", "Easy", "What is the capital of India?", "Mumbai", "Delhi", "Kolkata", "Chennai", 2);
            addQ(db, "General Knowledge", "Easy", "How many colors are in a rainbow?", "5", "6", "7", "8", 3);
            addQ(db, "General Knowledge", "Easy", "Which animal is known as the 'Ship of the Desert'?", "Elephant", "Camel", "Horse", "Lion", 2);

            // Moderate
            addQ(db, "General Knowledge", "Moderate", "Which planet is known as the Red Planet?", "Venus", "Mars", "Jupiter", "Saturn", 2);
            addQ(db, "General Knowledge", "Moderate", "Who wrote the Indian National Anthem?", "Tagore", "Gandhi", "Nehru", "Azad", 1);
            addQ(db, "General Knowledge", "Moderate", "Which is the longest river in the world?", "Amazon", "Nile", "Ganga", "Mississippi", 2);
            addQ(db, "General Knowledge", "Moderate", "Smallest country in the world?", "Monaco", "Vatican City", "Maldives", "Malta", 2);
            addQ(db, "General Knowledge", "Moderate", "Which metal is liquid at room temperature?", "Gold", "Mercury", "Silver", "Iron", 2);

            // Hard
            addQ(db, "General Knowledge", "Hard", "In which year did India win its first Cricket World Cup?", "1975", "1983", "2011", "2007", 2);
            addQ(db, "General Knowledge", "Hard", "Who was the first woman Prime Minister of India?", "Pratibha Patil", "Indira Gandhi", "Sonia Gandhi", "Sarojini Naidu", 2);
            addQ(db, "General Knowledge", "Hard", "Largest continent by land area?", "Africa", "Asia", "Europe", "North America", 2);
            addQ(db, "General Knowledge", "Hard", "Currency of Japan?", "Yuan", "Yen", "Dollar", "Euro", 2);
            addQ(db, "General Knowledge", "Hard", "First man to step on the Moon?", "Yuri Gagarin", "Neil Armstrong", "Buzz Aldrin", "Elon Musk", 2);

            // --- Science ---
            // Easy
            addQ(db, "Science", "Easy", "What is the chemical symbol for Water?", "H2O", "O2", "CO2", "HO", 1);
            addQ(db, "Science", "Easy", "Which part of the plant conducts photosynthesis?", "Root", "Stem", "Leaf", "Flower", 3);
            addQ(db, "Science", "Easy", "How many bones are in the adult human body?", "206", "210", "195", "200", 1);
            addQ(db, "Science", "Easy", "Which gas do we breathe out?", "Oxygen", "Nitrogen", "Carbon Dioxide", "Hydrogen", 3);
            addQ(db, "Science", "Easy", "What is the boilng point of water?", "90°C", "100°C", "110°C", "80°C", 2);

            // Moderate
            addQ(db, "Science", "Moderate", "Which gas do plants absorb from the atmosphere?", "Oxygen", "Nitrogen", "Carbon Dioxide", "Hydrogen", 3);
            addQ(db, "Science", "Moderate", "What is the powerhouse of the cell?", "Nucleus", "Ribosome", "Mitochondria", "Golgi Body", 3);
            addQ(db, "Science", "Moderate", "Which vitamin is obtained from Sunlight?", "Vitamin A", "Vitamin B", "Vitamin D", "Vitamin C", 3);
            addQ(db, "Science", "Moderate", "Speed of light is approximately?", "3 lakh km/s", "1 lakh km/s", "5 lakh km/s", "10 lakh km/s", 1);
            addQ(db, "Science", "Moderate", "What is the PH of pure water?", "5", "7", "9", "11", 2);

            // Hard
            addQ(db, "Science", "Hard", "Which mirror is used in car headlights?", "Plane", "Convex", "Concave", "Cylindrical", 3);
            addQ(db, "Science", "Hard", "Study of Fungi is known as?", "Biology", "Mycology", "Zoology", "Botany", 2);
            addQ(db, "Science", "Hard", "Which element has atomic number 1?", "Helium", "Hydrogen", "Lithium", "Carbon", 2);
            addQ(db, "Science", "Hard", "Unit of electric current?", "Volt", "Ampere", "Watt", "Ohm", 2);
            addQ(db, "Science", "Hard", "Human heart has how many chambers?", "2", "3", "4", "5", 3);

            // --- Mathematics ---
            // Easy
            addQ(db, "Mathematics", "Easy", "What is 15 + 27?", "42", "32", "45", "38", 1);
            addQ(db, "Mathematics", "Easy", "What is 12 x 5?", "50", "60", "70", "80", 2);
            addQ(db, "Mathematics", "Easy", "How many sides does a hexagon have?", "5", "6", "7", "8", 2);
            addQ(db, "Mathematics", "Easy", "Value of 100 / 4?", "20", "25", "30", "35", 2);
            addQ(db, "Mathematics", "Easy", "What is 10 squared?", "10", "100", "1000", "20", 2);

            // Moderate
            addQ(db, "Mathematics", "Moderate", "What is the square root of 144?", "10", "12", "14", "16", 2);
            addQ(db, "Mathematics", "Moderate", "If 2x + 5 = 15, then x = ?", "10", "5", "7.5", "2.5", 2);
            addQ(db, "Mathematics", "Moderate", "Area of circle with radius 7 (π=22/7)?", "154", "44", "49", "100", 1);
            addQ(db, "Mathematics", "Moderate", "Sum of angles in a triangle?", "90°", "180°", "360°", "270°", 2);
            addQ(db, "Mathematics", "Moderate", "Smallest prime number?", "1", "2", "3", "0", 2);

            // Hard
            addQ(db, "Mathematics", "Hard", "Value of sin(90°)?", "0", "0.5", "1", "-1", 3);
            addQ(db, "Mathematics", "Hard", "If log10(x) = 2, then x = ?", "10", "20", "100", "1000", 3);
            addQ(db, "Mathematics", "Hard", "Number of diagonals in a decagon?", "35", "20", "45", "10", 1);
            addQ(db, "Mathematics", "Hard", "Volume of sphere (radius r)?", "πr²", "4/3 πr³", "2/3 πr³", "4πr²", 2);
            addQ(db, "Mathematics", "Hard", "Median of 2, 4, 6, 8, 10?", "4", "6", "8", "5", 2);

            // --- Computer Science ---
            // Easy
            addQ(db, "Computer Science", "Easy", "What does CPU stand for?", "Central Process Unit", "Central Processing Unit", "Computer Personal Unit", "Central Processor Unit", 2);
            addQ(db, "Computer Science", "Easy", "Brain of the computer?", "RAM", "CPU", "Hard Disk", "Monitor", 2);
            addQ(db, "Computer Science", "Easy", "Full form of WWW?", "World Wide Web", "World Word Web", "World Web Wide", "Work Wide Web", 1);
            addQ(db, "Computer Science", "Easy", "Which one is an Input device?", "Monitor", "Printer", "Keyboard", "Speaker", 3);
            addQ(db, "Computer Science", "Easy", "1 Kilobyte equals how many bytes?", "1000", "1024", "100", "512", 2);

            // Moderate
            addQ(db, "Computer Science", "Moderate", "Which of these is not an operating system?", "Windows", "Linux", "Oracle", "macOS", 3);
            addQ(db, "Computer Science", "Moderate", "Full form of HTTP?", "HyperText Transfer Protocol", "HighText Transfer Protocol", "HyperText Total Protocol", "Hyper Transfer Protocol", 1);
            addQ(db, "Computer Science", "Moderate", "Which language is used for Android development?", "Java", "Swift", "C#", "Objective-C", 1);
            addQ(db, "Computer Science", "Moderate", "What is the shortcut for Copy?", "Ctrl+X", "Ctrl+V", "Ctrl+C", "Ctrl+A", 3);
            addQ(db, "Computer Science", "Moderate", "IP stands for?", "Internet Protocol", "Internal Process", "Information Point", "Instant Page", 1);

            // Hard
            addQ(db, "Computer Science", "Hard", "Who is known as the father of Computers?", "Charles Babbage", "Alan Turing", "Bill Gates", "Steve Jobs", 1);
            addQ(db, "Computer Science", "Hard", "Which protocol is used to send emails?", "FTP", "SMTP", "HTTP", "POP3", 2);
            addQ(db, "Computer Science", "Hard", "Founder of Microsoft?", "Steve Jobs", "Bill Gates", "Mark Zuckerberg", "Larry Page", 2);
            addQ(db, "Computer Science", "Hard", "What type of language is Python?", "Machine", "Assembly", "High-level", "Low-level", 3);
            addQ(db, "Computer Science", "Hard", "Which data structure follows LIFO?", "Queue", "Stack", "List", "Array", 2);

            // --- English ---
            // Easy
            addQ(db, "English", "Easy", "What is the plural of 'Child'?", "Childs", "Children", "Childrens", "Childes", 2);
            addQ(db, "English", "Easy", "Antonym of 'Big'?", "Large", "Huge", "Small", "Tall", 3);
            addQ(db, "English", "Easy", "Which of these is a vowel?", "B", "E", "D", "G", 2);
            addQ(db, "English", "Easy", "Past tense of 'Go'?", "Gone", "Went", "Goes", "Going", 2);
            addQ(db, "English", "Easy", "A person who teaches is a?", "Doctor", "Teacher", "Pilot", "Chef", 2);

            // Moderate
            addQ(db, "English", "Moderate", "Select the synonym of 'Happy'?", "Sad", "Joyful", "Angry", "Brave", 2);
            addQ(db, "English", "Moderate", "Which is a conjunction?", "And", "But", "Or", "All of these", 4);
            addQ(db, "English", "Moderate", "Identify the verb: 'He runs fast'", "He", "Runs", "Fast", "Is", 2);
            addQ(db, "English", "Moderate", "Correct spelling?", "Received", "Recieved", "Receved", "Recievd", 1);
            addQ(db, "English", "Moderate", "The sun ___ in the east.", "Rise", "Rises", "Rising", "Rose", 2);

            // Hard
            addQ(db, "English", "Hard", "Which of these is a noun?", "Quickly", "Beautiful", "Happiness", "Running", 3);
            addQ(db, "English", "Hard", "Meaning of 'Benevolent'?", "Cruel", "Kind", "Rich", "Strong", 2);
            addQ(db, "English", "Hard", "Identify the figure of speech: 'Life is a dream'", "Simile", "Metaphor", "Personification", "Oxymoron", 2);
            addQ(db, "English", "Hard", "One who knows many languages?", "Polyglot", "Linguist", "Bilingual", "Scholar", 1);
            addQ(db, "English", "Hard", "Antonym of 'Profound'?", "Deep", "Shallow", "Wise", "Great", 2);

            // --- Technology & AI ---
            // Easy
            addQ(db, "Technology & AI", "Easy", "What does AI stand for?", "Android Intelligence", "Artificial Intelligence", "Apple Interface", "Automatic Input", 2);
            addQ(db, "Technology & AI", "Easy", "Who made the iPhone?", "Google", "Apple", "Microsoft", "Samsung", 2);
            addQ(db, "Technology & AI", "Easy", "Full form of RAM?", "Read Access Memory", "Random Access Memory", "Ready Access Memory", "Real Access Memory", 2);
            addQ(db, "Technology & AI", "Easy", "Social media platform by Meta?", "Twitter", "Instagram", "Snapchat", "LinkedIn", 2);
            addQ(db, "Technology & AI", "Easy", "Which of these is a search engine?", "Chrome", "Google", "Windows", "Android", 2);

            // Moderate
            addQ(db, "Technology & AI", "Moderate", "Who is the CEO of Tesla?", "Jeff Bezos", "Elon Musk", "Mark Zuckerberg", "Tim Cook", 2);
            addQ(db, "Technology & AI", "Moderate", "First commercial AI bot?", "Siri", "Alexa", "ChatGPT", "ELIZA", 4);
            addQ(db, "Technology & AI", "Moderate", "Which company owns YouTube?", "Facebook", "Microsoft", "Google", "Amazon", 3);
            addQ(db, "Technology & AI", "Moderate", "What is a 'Bug' in programming?", "Insect", "Error", "Hardware", "Virus", 2);
            addQ(db, "Technology & AI", "Moderate", "Founder of Facebook?", "Elon Musk", "Mark Zuckerberg", "Jeff Bezos", "Bill Gates", 2);

            // Hard
            addQ(db, "Technology & AI", "Hard", "Which company developed the ChatGPT?", "Google", "Microsoft", "OpenAI", "Meta", 3);
            addQ(db, "Technology & AI", "Hard", "Father of AI?", "Alan Turing", "John McCarthy", "Elon Musk", "Bill Gates", 2);
            addQ(db, "Technology & AI", "Hard", "What does 'ML' stand for in AI?", "Machine Learning", "Mobile Link", "Main Logic", "Multi Level", 1);
            addQ(db, "Technology & AI", "Hard", "First humanoid robot to get citizenship?", "Sophia", "Atlas", "Asimo", "Pepper", 1);
            addQ(db, "Technology & AI", "Hard", "Bitcoin is based on which technology?", "Cloud", "AI", "Blockchain", "IOT", 3);

            // --- Current Affairs ---
            // Easy
            addQ(db, "Current Affairs", "Easy", "Which country hosted the 2024 Olympic Games?", "Japan", "France", "USA", "China", 2);
            addQ(db, "Current Affairs", "Easy", "Who is the current President of India?", "Droupadi Murmu", "Ram Nath Kovind", "Narendra Modi", "Pratibha Patil", 1);
            addQ(db, "Current Affairs", "Easy", "Currency of India?", "Dollar", "Rupee", "Yuan", "Euro", 2);
            addQ(db, "Current Affairs", "Easy", "Which city is the financial capital of India?", "Delhi", "Mumbai", "Bangalore", "Pune", 2);
            addQ(db, "Current Affairs", "Easy", "Largest state in India by area?", "UP", "Rajasthan", "MP", "Maharashtra", 2);

            // Moderate
            addQ(db, "Current Affairs", "Moderate", "Who is the current President of the USA (2024)?", "Donald Trump", "Joe Biden", "Barack Obama", "Kamala Harris", 2);
            addQ(db, "Current Affairs", "Moderate", "Winner of T20 World Cup 2024?", "Australia", "South Africa", "India", "England", 3);
            addQ(db, "Current Affairs", "Moderate", "Capital of Ukraine?", "Kyiv", "Moscow", "Warsaw", "Berlin", 1);
            addQ(db, "Current Affairs", "Moderate", "G20 Summit 2023 was held in?", "India", "Brazil", "Indonesia", "USA", 1);
            addQ(db, "Current Affairs", "Moderate", "Richest person in the world (2024)?", "Jeff Bezos", "Elon Musk", "Bernard Arnault", "Bill Gates", 2);

            // Hard
            addQ(db, "Current Affairs", "Hard", "Which space agency launched the Chandrayaan-3 mission?", "NASA", "ESA", "ISRO", "Roscosmos", 3);
            addQ(db, "Current Affairs", "Hard", "Current CEO of Google?", "Satya Nadella", "Sundar Pichai", "Tim Cook", "Shantanu Narayen", 2);
            addQ(db, "Current Affairs", "Hard", "Nobel Peace Prize 2023 winner?", "Narges Mohammadi", "Malala", "Abiy Ahmed", "UNICEF", 1);
            addQ(db, "Current Affairs", "Hard", "New Parliament building of India name?", "Sansad Bhavan", "Bharat Bhavan", "Central Vista", "Lok Sabha", 1);
            addQ(db, "Current Affairs", "Hard", "Deepest point in the world ocean?", "Mariana Trench", "Tonga Trench", "Java Trench", "Puerto Rico", 1);

            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    private void addQ(SQLiteDatabase db, String sub, String lvl, String q, String o1, String o2, String o3, String o4, int ans) {
        ContentValues v = new ContentValues();
        v.put("subject", sub);
        v.put("difficulty", lvl);
        v.put("question_text", q);
        v.put("option1", o1);
        v.put("option2", o2);
        v.put("option3", o3);
        v.put("option4", o4);
        v.put("correct_option", ans);
        db.insert(TABLE_QUESTIONS, null, v);
    }

    public boolean updateUserName(String email, String newName) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("name", newName);
        return db.update(TABLE_USERS, v, "email=?", new String[]{email}) > 0;
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_QUESTIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SCORES);
        onCreate(db);
    }
}