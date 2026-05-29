package com.example.recipenook.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "recipes")
public class Recipe {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String name;
    public String ingredients;
    public String instructions;
    public int calories;
    public String imageUrl;
    public String ownerId;

    public Recipe(String name, String ingredients, String instructions, int calories, String imageUrl, String ownerId) {
        this.name = name;
        this.ingredients = ingredients;
        this.instructions = instructions;
        this.calories = calories;
        this.imageUrl = imageUrl;
        this.ownerId = ownerId;
    }
}