package com.example.recipenook.activities;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.example.recipenook.R;
import com.example.recipenook.adapters.RecipeAdapter;
import com.example.recipenook.database.AppDatabase;
import com.example.recipenook.models.Recipe;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private RecipeAdapter adapter;
    private List<Recipe> recipeList = new ArrayList<>();
    private AppDatabase db;
    private EditText searchInput;
    private MaterialButton searchNameBtn, searchIngredientBtn, clearBtn;
    private FloatingActionButton fabAdd;
    private ImageButton btnProfile;
    public static String currentUserEmail = null;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = AppDatabase.getInstance(this);
        sharedPreferences = getSharedPreferences("user_session", Context.MODE_PRIVATE);

        // Проверяем сохранённую сессию
        currentUserEmail = sharedPreferences.getString("current_user", null);

        recyclerView = findViewById(R.id.recyclerView);
        searchInput = findViewById(R.id.searchInput);
        searchNameBtn = findViewById(R.id.searchNameBtn);
        searchIngredientBtn = findViewById(R.id.searchIngredientBtn);
        clearBtn = findViewById(R.id.clearBtn);
        fabAdd = findViewById(R.id.fabAdd);
        btnProfile = findViewById(R.id.btnProfile);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RecipeAdapter(recipeList, recipe -> {
            Intent intent = new Intent(MainActivity.this, RecipeDetailActivity.class);
            intent.putExtra("recipe_id", recipe.id);
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);

        if (db.recipeDao().getAll().isEmpty()) {
            insertInitialRecipes();
        }
        loadAllRecipes();

        searchNameBtn.setOnClickListener(v -> {
            String query = searchInput.getText().toString().trim();
            if (query.isEmpty()) {
                loadAllRecipes();
            } else {
                List<Recipe> result = db.recipeDao().searchByName(query);
                recipeList.clear();
                recipeList.addAll(result);
                adapter.notifyDataSetChanged();
            }
        });

        searchIngredientBtn.setOnClickListener(v -> {
            String ingredient = searchInput.getText().toString().trim();
            if (ingredient.isEmpty()) {
                loadAllRecipes();
            } else {
                List<Recipe> result = db.recipeDao().searchByIngredient(ingredient);
                recipeList.clear();
                recipeList.addAll(result);
                adapter.notifyDataSetChanged();
                if (result.isEmpty()) Toast.makeText(this, "Нет рецептов с таким ингредиентом", Toast.LENGTH_SHORT).show();
            }
        });

        clearBtn.setOnClickListener(v -> {
            searchInput.setText("");
            loadAllRecipes();
        });

        fabAdd.setOnClickListener(v -> {
            if (currentUserEmail == null) {
                Toast.makeText(this, "Сначала войдите в аккаунт", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, LoginActivity.class));
            } else {
                startActivity(new Intent(this, AddRecipeActivity.class));
            }
        });

        btnProfile.setOnClickListener(v -> {
            if (currentUserEmail == null) {
                startActivity(new Intent(this, LoginActivity.class));
            } else {
                AlertDialog.Builder builder = new AlertDialog.Builder(this);
                builder.setTitle("Аккаунт")
                        .setItems(new String[]{"👤 " + currentUserEmail, "🚪 Выйти"}, (dialog, which) -> {
                            if (which == 1) {
                                logout();
                            }
                        })
                        .show();
            }
        });
    }

    private void loadAllRecipes() {
        recipeList.clear();
        recipeList.addAll(db.recipeDao().getAll());
        adapter.notifyDataSetChanged();
    }

    private void logout() {
        currentUserEmail = null;
        sharedPreferences.edit().remove("current_user").apply();
        Toast.makeText(this, "Вы вышли из аккаунта", Toast.LENGTH_SHORT).show();
        recreate();
    }

    private void insertInitialRecipes() {
        // 40 полноценных рецептов
        String[][] recipes = {
                // Первые 20 рецептов
                {"Борщ", "свекла, капуста, картофель, морковь, лук, томатная паста", "1. Сварить бульон\n2. Добавить нарезанную свеклу\n3. Добавить капусту и картофель\n4. Пассировать морковь с луком и томатной пастой\n5. Добавить в суп\n6. Варить до готовности", "150"},
                {"Оливье", "колбаса, яйца, картофель, морковь, огурцы соленые, майонез", "1. Отварить овощи и яйца\n2. Нарезать все кубиками\n3. Добавить нарезанную колбасу\n4. Заправить майонезом\n5. Перемешать", "300"},
                {"Пицца Маргарита", "тесто дрожжевое, томатный соус, моцарелла, базилик", "1. Раскатать тесто\n2. Смазать томатным соусом\n3. Выложить моцареллу\n4. Посыпать базиликом\n5. Выпекать 15 минут при 200°C", "250"},
                {"Салат Цезарь", "курица, салат айсберг, пармезан, сухарики, соус цезарь", "1. Обжарить курицу\n2. Нарезать салат\n3. Добавить сухарики и сыр\n4. Полить соусом\n5. Перемешать", "350"},
                {"Паста Карбонара", "спагетти, бекон, яйца, пармезан, черный перец", "1. Сварить спагетти\n2. Обжарить бекон\n3. Смешать яйца с сыром\n4. Добавить яичную смесь к пасте\n5. Посыпать перцем", "400"},
                {"Греческий салат", "огурцы, помидоры, фета, маслины, лук, оливковое масло", "1. Нарезать огурцы и помидоры\n2. Добавить маслины и лук\n3. Покрошить фету\n4. Полить маслом\n5. Перемешать", "200"},
                {"Куриный суп", "курица, лапша, морковь, лук, картофель, соль", "1. Сварить куриный бульон\n2. Добавить нарезанные овощи\n3. Варить 15 минут\n4. Добавить лапшу\n5. Варить до готовности", "120"},
                {"Сырники", "творог, яйца, мука, сахар, соль, масло", "1. Смешать творог с яйцами и сахаром\n2. Добавить муку\n3. Сформировать сырники\n4. Обжарить на сковороде до золотистой корочки", "280"},
                {"Блины", "мука, молоко, яйца, сахар, масло, соль", "1. Взбить яйца с сахаром и солью\n2. Добавить молоко и муку\n3. Жарить на разогретой сковороде\n4. Переворачивать при появлении пузырьков", "180"},
                {"Шашлык", "свинина, лук, уксус, специи", "1. Нарезать мясо кусками\n2. Добавить лук, уксус, специи\n3. Мариновать 4 часа\n4. Жарить на углях до готовности", "450"},
                {"Омлет", "яйца, молоко, масло, соль", "1. Взбить яйца с молоком и солью\n2. Вылить на разогретую сковороду\n3. Жарить под крышкой 5 минут", "200"},
                {"Плов", "рис, баранина, морковь, лук, чеснок, зира", "1. Обжарить мясо до корочки\n2. Добавить лук и морковь\n3. Залить водой и тушить\n4. Добавить рис\n5. Готовить до выпаривания воды", "500"},
                {"Вареники с картошкой", "мука, вода, картофель, лук, соль, перец", "1. Замесить тесто\n2. Сварить пюре с жареным луком\n3. Слепить вареники\n4. Отварить 5 минут", "220"},
                {"Суп харчо", "говядина, рис, грецкие орехи, ткемали, хмели-сунели", "1. Сварить мясной бульон\n2. Добавить рис\n3. Добавить орехи и ткемали\n4. Добавить специи", "180"},
                {"Жаркое по-домашнему", "свинина, картофель, лук, морковь, томатная паста", "1. Обжарить мясо\n2. Добавить лук и морковь\n3. Добавить картофель\n4. Залить водой и тушить 40 минут", "350"},
                {"Запеченная курица", "курица, чеснок, розмарин, лимон, масло", "1. Натереть курицу специями\n2. Запекать 1 час при 200°C\n3. Периодически поливать соком", "280"},
                {"Рыба в духовке", "рыба, лимон, укроп, сметана", "1. Выложить рыбу на противень\n2. Полить сметаной\n3. Запекать 25 минут при 180°C", "200"},
                {"Картофельное пюре", "картофель, молоко, масло, соль", "1. Отварить картофель\n2. Размять\n3. Добавить горячее молоко и масло\n4. Взбить", "150"},
                {"Макароны по-флотски", "макароны, фарш, лук, томатная паста", "1. Обжарить фарш с луком\n2. Добавить томатную пасту\n3. Отварить макароны\n4. Смешать", "400"},
                {"Салат Мимоза", "рыбные консервы, яйца, лук, майонез, сыр", "1. Выложить слоями: рыбу, лук, яйца, сыр\n2. Каждый слой смазать майонезом\n3. Дать настояться", "250"},

                // Рецепты 21-40 (полноценные)
                {"Щи", "капуста, картофель, морковь, лук, томатная паста, сметана", "1. Сварить мясной бульон\n2. Добавить нарезанную капусту\n3. Добавить картофель\n4. Пассировать морковь с луком\n5. Добавить в суп\n6. Варить до готовности\n7. Подавать со сметаной", "120"},
                {"Рассольник", "огурцы соленые, перловая крупа, картофель, морковь, лук, сметана", "1. Отварить перловку отдельно\n2. Сварить мясной бульон\n3. Добавить картофель и крупу\n4. Пассировать морковь с луком и огурцами\n5. Добавить в суп\n6. Варить до готовности", "140"},
                {"Голубцы", "капуста, фарш, рис, морковь, лук, томатная паста, сметана", "1. Отварить капустные листья\n2. Смешать фарш с рисом и луком\n3. Завернуть начинку в листья\n4. Обжарить голубцы\n5. Тушить в томатном соусе 40 минут", "320"},
                {"Бефстроганов", "говядина, сметана, лук, мука, томатная паста", "1. Нарезать мясо соломкой\n2. Обжарить с луком\n3. Добавить муку, томатную пасту\n4. Залить сметаной\n5. Тушить 20 минут", "380"},
                {"Котлеты по-киевски", "куриное филе, масло сливочное, яйцо, панировочные сухари", "1. Отбить куриное филе\n2. Завернуть внутрь сливочное масло\n3. Обвалять в яйце и сухарях\n4. Обжарить во фритюре до золотистой корочки", "450"},
                {"Лазанья", "листы лазаньи, фарш, томатный соус, сыр моцарелла, соус бешамель", "1. Обжарить фарш с томатным соусом\n2. Сварить соус бешамель\n3. Выложить слои: лист, фарш, соус, сыр\n4. Запекать 30 минут при 180°C", "420"},
                {"Ризотто", "рис арборио, куриный бульон, пармезан, лук, белое вино", "1. Обжарить лук\n2. Добавить рис, обжарить\n3. Добавить вино\n4. Постепенно добавлять бульон, помешивая\n5. Добавить пармезан в конце", "350"},
                {"Том Ям", "креветки, грибы, кокосовое молоко, лемонграсс, имбирь, чили", "1. Сварить бульон с лемонграссом и имбирем\n2. Добавить грибы и креветки\n3. Добавить кокосовое молоко\n4. Добавить чили и лаймовый сок\n5. Варить 5 минут", "180"},
                {"Хинкали", "мука, вода, фарш говяжий, лук, зелень, специи", "1. Замесить тесто\n2. Приготовить сочный фарш с луком и зеленью\n3. Слепить хинкали с хвостиками\n4. Варить в кипящей воде 15 минут", "350"},
                {"Чебуреки", "мука, вода, фарш бараний, лук, соль, перец, масло для жарки", "1. Замесить крутое тесто\n2. Приготовить фарш с луком\n3. Раскатать тесто, вырезать круги\n4. Выложить фарш, защипнуть края\n5. Обжарить во фритюре до золотистого цвета", "480"},
                {"Самса", "слоеное тесто, баранина, курдючный жир, лук, зира", "1. Нарезать мясо и лук мелкими кубиками\n2. Добавить специи и жир\n3. Раскатать тесто, нарезать квадраты\n4. Выложить начинку, слепить треугольники\n5. Выпекать 30 минут при 200°C", "380"},
                {"Плов с курицей", "рис, курица, морковь, лук, чеснок, зира, барбарис", "1. Обжарить курицу до корочки\n2. Добавить лук и морковь\n3. Залить водой, добавить специи\n4. Добавить рис\n5. Готовить до выпаривания воды\n6. Воткнуть головки чеснока, настоять", "380"},
                {"Лагман", "говядина, лапша, болгарский перец, морковь, лук, томатная паста", "1. Обжарить мясо\n2. Добавить овощи и тушить\n3. Добавить воду и томатную пасту\n4. Варить соус 40 минут\n5. Отдельно сварить лапшу\n6. Подавать соус поверх лапши", "340"},
                {"Манты", "мука, вода, фарш бараний, курдючный жир, лук, зира", "1. Замесить тесто\n2. Нарезать мясо и лук мелкими кубиками\n3. Добавить жир и специи\n4. Раскатать тесто, нарезать квадраты\n5. Выложить начинку, защипнуть\n6. Готовить на пару 40 минут", "360"},
                {"Долма", "виноградные листья, фарш, рис, лук, зелень, специи", "1. Ошпарить виноградные листья\n2. Смешать фарш с рисом, луком и зеленью\n3. Завернуть начинку в листья\n4. Выложить в кастрюлю, залить водой\n5. Тушить 50 минут", "280"},
                {"Чахохбили", "курица, помидоры, лук, чеснок, кинза, хмели-сунели", "1. Обжарить курицу до корочки\n2. Добавить лук и помидоры\n3. Тушить 30 минут\n4. Добавить чеснок и кинзу\n5. Прогреть 5 минут", "220"},
                {"Хачапури", "мука, мацони, сыр имеретинский, яйцо, масло", "1. Замесить тесто на мацони\n2. Натереть сыр\n3. Сформировать лепешки с сыром внутри\n4. Выпекать до золотистого цвета\n5. Смазать маслом", "380"},
                {"Пельмени", "мука, вода, фарш свинина+говядина, лук, соль, перец", "1. Замесить тесто\n2. Приготовить фарш с луком\n3. Раскатать тесто, вырезать круги\n4. Выложить фарш, слепить пельмени\n5. Варить в кипящей воде 7-10 минут", "350"},
                {"Буузы", "мука, вода, фарш говяжий, лук, чеснок, бульон", "1. Замесить тесто\n2. Приготовить сочный фарш с луком и бульоном\n3. Слепить буузы в форме мешочков\n4. Готовить на пару 25 минут", "340"},
                {"Шурпа", "баранина, картофель, морковь, лук, болгарский перец, помидоры", "1. Обжарить мясо\n2. Добавить овощи\n3. Залить водой\n4. Варить 1.5 часа\n5. Добавить специи и зелень", "210"}
        };

        for (int i = 0; i < recipes.length; i++) {
            String name = recipes[i][0];
            String ing = recipes[i][1];
            String instr = recipes[i][2];
            int cal = Integer.parseInt(recipes[i][3]);
            db.recipeDao().insert(new Recipe(name, ing, instr, cal, "default", "system"));
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAllRecipes();
    }
}