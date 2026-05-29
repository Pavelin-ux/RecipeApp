package com.example.recipenook.activities;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.example.recipenook.R;
import com.example.recipenook.database.AppDatabase;
import com.example.recipenook.models.Recipe;

public class AddRecipeActivity extends AppCompatActivity {
    private AppDatabase db;
    private EditText etName, etIngredients, etCalories, etInstructions;
    private MaterialButton btnSave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_recipe);

        db = AppDatabase.getInstance(this);
        etName = findViewById(R.id.etName);
        etIngredients = findViewById(R.id.etIngredients);
        etCalories = findViewById(R.id.etCalories);
        etInstructions = findViewById(R.id.etInstructions);
        btnSave = findViewById(R.id.btnSaveRecipe);

        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String ingredients = etIngredients.getText().toString().trim();
            String caloriesStr = etCalories.getText().toString().trim();
            String instructions = etInstructions.getText().toString().trim();

            if (name.isEmpty() || ingredients.isEmpty() || caloriesStr.isEmpty() || instructions.isEmpty()) {
                Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show();
                return;
            }

            int calories;
            try {
                calories = Integer.parseInt(caloriesStr);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Введите корректное число калорий", Toast.LENGTH_SHORT).show();
                return;
            }

            Recipe recipe = new Recipe(name, ingredients, instructions, calories, "default", MainActivity.currentUserEmail);
            db.recipeDao().insert(recipe);
            Toast.makeText(this, "Рецепт добавлен!", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}