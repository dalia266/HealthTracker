package com.example.myhealthtracker.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import java.util.Date;

@Entity(tableName = "memory_tests")
public class MemoryTestResult {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private int score;
    private int maxScore;
    private Date date;

    public MemoryTestResult(int score, int maxScore, Date date) {
        this.score = score;
        this.maxScore = maxScore;
        this.date = date;
    }

    public int getId() { return id; }
    public int getScore() { return score; }
    public int getMaxScore() { return maxScore; }
    public Date getDate() { return date; }

    public void setId(int id) { this.id = id; }
    public void setScore(int score) { this.score = score; }
    public void setMaxScore(int maxScore) { this.maxScore = maxScore; }
    public void setDate(Date date) { this.date = date; }
}