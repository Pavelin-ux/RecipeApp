package com.example.recipenook.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import com.example.recipenook.models.Recipe;
import java.util.List;

@Dao
public interface RecipeDao {
    @Insert
    void insert(Recipe recipe);

    @Query("SELECT * FROM recipes")
    List<Recipe> getAll();

    @Query("SELECT * FROM recipes WHERE name LIKE '%' || :query || '%' COLLATE NOCASE")
    List<Recipe> searchByName(String query);

    @Query("SELECT * FROM recipes WHERE ingredients LIKE '%' || :ingredient || '%' COLLATE NOCASE")
    List<Recipe> searchByIngredient(String ingredient);

    @Query("SELECT * FROM recipes WHERE id = :id")
    Recipe getById(int id);
}