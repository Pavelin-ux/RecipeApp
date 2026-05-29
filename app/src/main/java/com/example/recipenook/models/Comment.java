package com.example.recipenook.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "comments")
public class Comment {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public int recipeId;
    public String userEmail;
    public String text;
    public long timestamp;

    public Comment(int recipeId, String userEmail, String text, long timestamp) {
        this.recipeId = recipeId;
        this.userEmail = userEmail;
        this.text = text;
        this.timestamp = timestamp;
    }
}