package com.example.myhealthtracker;

import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.myhealthtracker.data.AppDatabase;
import com.example.myhealthtracker.data.MemoryTestResult;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private TextView tvNumbers, tvResult;
    private EditText etAnswer;
    private Button btnCheck, btnNewTest;
    private ListView lvHistory;

    private int[] currentNumbers = new int[5];
    private AppDatabase db;
    private ArrayAdapter<String> historyAdapter;
    private List<String> historyStrings = new ArrayList<>();

    private Handler handler = new Handler();
    private Runnable hideNumbersRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvNumbers = findViewById(R.id.tvNumbers);
        tvResult = findViewById(R.id.tvResult);
        etAnswer = findViewById(R.id.etAnswer);
        btnCheck = findViewById(R.id.btnCheck);
        btnNewTest = findViewById(R.id.btnNewTest);
        lvHistory = findViewById(R.id.lvHistory);

        db = AppDatabase.getInstance(this);
        historyAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, historyStrings);
        lvHistory.setAdapter(historyAdapter);

        loadHistory();

        hideNumbersRunnable = new Runnable() {
            @Override
            public void run() {
                tvNumbers.setText("??? (числа скрыты)");
            }
        };

        generateNewTest();

        btnCheck.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkAnswer();
            }
        });

        btnNewTest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                generateNewTest();
                etAnswer.setText("");
                tvResult.setText("");
            }
        });
    }

    private void generateNewTest() {
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5; i++) {
            currentNumbers[i] = random.nextInt(90) + 10;
            sb.append(currentNumbers[i]);
            if (i < 4) sb.append(", ");
        }
        tvNumbers.setText(sb.toString());

        handler.removeCallbacks(hideNumbersRunnable);
        handler.postDelayed(hideNumbersRunnable, 5000);
    }

    private void checkAnswer() {
        String answer = etAnswer.getText().toString().trim();
        if (answer.isEmpty()) {
            Toast.makeText(this, "Введите числа", Toast.LENGTH_SHORT).show();
            return;
        }
        String[] parts = answer.split("[,\\s]+");
        if (parts.length != 5) {
            Toast.makeText(this, "Введите 5 чисел через запятую или пробел", Toast.LENGTH_SHORT).show();
            return;
        }
        int correct = 0;
        for (int i = 0; i < 5; i++) {
            try {
                int userNum = Integer.parseInt(parts[i].trim());
                if (userNum == currentNumbers[i]) correct++;
            } catch (NumberFormatException ignored) {}
        }
        tvResult.setText("Правильных ответов: " + correct + " из 5");
        final int finalCorrect = correct;
        new Thread(new Runnable() {
            @Override
            public void run() {
                MemoryTestResult result = new MemoryTestResult(finalCorrect, 5, new Date());
                db.memoryTestDao().insert(result);
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        loadHistory();
                        Toast.makeText(MainActivity.this, "Результат сохранён", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        }).start();
    }

    private void loadHistory() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                List<MemoryTestResult> results = db.memoryTestDao().getAllResults();
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        historyStrings.clear();
                        for (MemoryTestResult r : results) {
                            // Используем геттеры, а не прямые поля
                            String dateStr = r.getDate().toString();
                            historyStrings.add(dateStr + " – " + r.getScore() + "/" + r.getMaxScore());
                        }
                        historyAdapter.notifyDataSetChanged();
                    }
                });
            }
        }).start();
    }
}