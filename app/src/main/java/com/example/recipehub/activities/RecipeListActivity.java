package com.example.recipehub.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.recipehub.R;
import com.example.recipehub.adapters.RecipeAdapter;
import com.example.recipehub.models.Recipe;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class RecipeListActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private FloatingActionButton fabAdd;
    private RecipeAdapter adapter;
    private List<Recipe> recipeList;
    private List<Recipe> filteredList;

    private DatabaseReference recipesRef;
    private DatabaseReference favoritesRef;

    private String currentUserId;
    private String selectedCategory = "All";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_list);

        recyclerView = findViewById(R.id.recyclerView);
        fabAdd = findViewById(R.id.fabAdd);
        MaterialToolbar topAppBar = findViewById(R.id.topAppBar);
        setSupportActionBar(topAppBar);

        recipeList = new ArrayList<>();
        filteredList = new ArrayList<>();

        // Firebase
        currentUserId = FirebaseAuth.getInstance().getUid();
        recipesRef = FirebaseDatabase.getInstance().getReference("recipes");
        favoritesRef = FirebaseDatabase.getInstance().getReference("favorites").child(currentUserId);

        // Adapter
        adapter = new RecipeAdapter(this, filteredList, currentUserId);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        loadRecipes();

        fabAdd.setOnClickListener(v ->
                startActivity(new Intent(RecipeListActivity.this, AddRecipeActivity.class))
        );

        // ⭐ Open Favorites Page
        Button btnFavorites = findViewById(R.id.btnFavorites);
        btnFavorites.setOnClickListener(v ->
                startActivity(new Intent(RecipeListActivity.this, FavoriteRecipeActivity.class))
        );

        // Category Buttons
        findViewById(R.id.btnAll).setOnClickListener(v -> filterByCategory("All"));
        findViewById(R.id.btnBreakfast).setOnClickListener(v -> filterByCategory("Breakfast"));
        findViewById(R.id.btnLunch).setOnClickListener(v -> filterByCategory("Lunch"));
        findViewById(R.id.btnDessert).setOnClickListener(v -> filterByCategory("Dessert"));
        findViewById(R.id.btnSnacks).setOnClickListener(v -> filterByCategory("Snacks"));

        // Search filter
        SearchView searchView = findViewById(R.id.searchView);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override public boolean onQueryTextSubmit(String query) { filter(query); return true; }
            @Override public boolean onQueryTextChange(String newText) { filter(newText); return true; }
        });
    }

    private void loadRecipes() {
        recipesRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                recipeList.clear();

                for (DataSnapshot data : snapshot.getChildren()) {
                    Recipe recipe = data.getValue(Recipe.class);
                    if (recipe != null) {
                        recipeList.add(recipe);
                    }
                }

                applyFilters();
            }

            @Override public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void filterByCategory(String category) {
        selectedCategory = category;
        applyFilters();
    }

    private void applyFilters() {
        filteredList.clear();

        for (Recipe recipe : recipeList) {
            if (selectedCategory.equals("All") ||
                    (recipe.getCategory() != null && recipe.getCategory().equalsIgnoreCase(selectedCategory))) {
                filteredList.add(recipe);
            }
        }

        adapter.notifyDataSetChanged();
    }

    private void filter(String text) {
        List<Recipe> temp = new ArrayList<>();
        String search = text.toLowerCase();

        for (Recipe recipe : recipeList) {
            boolean matchTitle = recipe.getTitle().toLowerCase().contains(search);
            boolean matchDesc = recipe.getDescription().toLowerCase().contains(search);

            if (matchTitle || matchDesc) temp.add(recipe);
        }

        filteredList.clear();
        filteredList.addAll(temp);
        adapter.notifyDataSetChanged();
    }
}
