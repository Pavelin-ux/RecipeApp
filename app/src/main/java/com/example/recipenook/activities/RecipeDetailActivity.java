package com.example.recipenook.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.example.recipenook.R;
import com.example.recipenook.adapters.CommentAdapter;
import com.example.recipenook.database.AppDatabase;
import com.example.recipenook.models.Comment;
import com.example.recipenook.models.Recipe;
import java.util.ArrayList;
import java.util.List;

public class RecipeDetailActivity extends AppCompatActivity {
    private Recipe recipe;
    private AppDatabase db;
    private TextView tvName, tvCalories, tvIngredients, tvInstructions;
    private EditText etComment;
    private MaterialButton btnShare, btnAddComment;
    private RecyclerView commentsRecyclerView;
    private CommentAdapter commentAdapter;
    private List<Comment> commentList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_detail);

        db = AppDatabase.getInstance(this);
        int recipeId = getIntent().getIntExtra("recipe_id", -1);
        recipe = db.recipeDao().getById(recipeId);

        if (recipe == null) {
            Toast.makeText(this, "Рецепт не найден", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvName = findViewById(R.id.tvRecipeName);
        tvCalories = findViewById(R.id.tvCalories);
        tvIngredients = findViewById(R.id.tvIngredients);
        tvInstructions = findViewById(R.id.tvInstructions);
        etComment = findViewById(R.id.etComment);
        btnShare = findViewById(R.id.btnShare);
        btnAddComment = findViewById(R.id.btnAddComment);
        commentsRecyclerView = findViewById(R.id.commentsRecyclerView);

        tvName.setText(recipe.name);
        tvCalories.setText(recipe.calories + " ккал");
        tvIngredients.setText(recipe.ingredients);
        tvInstructions.setText(recipe.instructions);

        commentsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        commentAdapter = new CommentAdapter(commentList);
        commentsRecyclerView.setAdapter(commentAdapter);
        loadComments();

        btnShare.setOnClickListener(v -> {
            String deepLink = "reciperefer://recipe?id=" + recipe.id;
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, "Попробуйте рецепт: " + recipe.name + "\n" + deepLink);
            startActivity(Intent.createChooser(shareIntent, "Поделиться рецептом"));
        });

        btnAddComment.setOnClickListener(v -> {
            if (MainActivity.currentUserEmail == null) {
                Toast.makeText(this, "Войдите, чтобы комментировать", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, LoginActivity.class));
                return;
            }
            String commentText = etComment.getText().toString().trim();
            if (commentText.isEmpty()) {
                Toast.makeText(this, "Введите комментарий", Toast.LENGTH_SHORT).show();
                return;
            }
            Comment comment = new Comment(recipe.id, MainActivity.currentUserEmail, commentText, System.currentTimeMillis());
            db.commentDao().insert(comment);
            etComment.setText("");
            loadComments();
            Toast.makeText(this, "Комментарий добавлен", Toast.LENGTH_SHORT).show();
        });
    }

    private void loadComments() {
        commentList.clear();
        commentList.addAll(db.commentDao().getCommentsForRecipe(recipe.id));
        commentAdapter.notifyDataSetChanged();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        handleDeepLink(intent);
    }

    private void handleDeepLink(Intent intent) {
        Uri data = intent.getData();
        if (data != null && "reciperefer".equals(data.getScheme())) {
            int id = Integer.parseInt(data.getQueryParameter("id"));
            recipe = db.recipeDao().getById(id);
            if (recipe != null) {
                tvName.setText(recipe.name);
                tvCalories.setText(recipe.calories + " ккал");
                tvIngredients.setText(recipe.ingredients);
                tvInstructions.setText(recipe.instructions);
                loadComments();
            }
        }
    }
}