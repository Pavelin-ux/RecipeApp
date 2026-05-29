package com.example.recipenook.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import com.example.recipenook.models.Comment;
import java.util.List;

@Dao
public interface CommentDao {
    @Insert
    void insert(Comment comment);

    @Query("SELECT * FROM comments WHERE recipeId = :recipeId ORDER BY timestamp DESC")
    List<Comment> getCommentsForRecipe(int recipeId);
}