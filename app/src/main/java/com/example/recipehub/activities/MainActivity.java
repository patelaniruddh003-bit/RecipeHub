package com.example.recipehub.activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.recipehub.R;
import com.example.recipehub.adapters.RecipeAdapter;
import com.example.recipehub.models.Recipe;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private RecipeAdapter adapter;
    private final List<Recipe> recipeList = new ArrayList<>();
    private DatabaseReference recipeRef;
    private FloatingActionButton fabAdd;
    private SearchView searchView;
    private MaterialSwitch toggleSwitch;

    private String currentUserId;
    private boolean showMyRecipes = false;
    private String selectedCategory = "All";

    private TextView btnAll, btnBreakfast, btnLunch, btnDessert, btnSnacks;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerView);
        fabAdd = findViewById(R.id.fabAdd);
        searchView = findViewById(R.id.searchView);
        toggleSwitch = findViewById(R.id.toggleSwitch);

        btnAll = findViewById(R.id.btnAll);
        btnBreakfast = findViewById(R.id.btnBreakfast);
        btnLunch = findViewById(R.id.btnLunch);
        btnDessert = findViewById(R.id.btnDessert);
        btnSnacks = findViewById(R.id.btnSnacks);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        currentUserId = (currentUser != null) ? currentUser.getUid() : "";

        adapter = new RecipeAdapter(this, recipeList, currentUserId);
        recyclerView.setAdapter(adapter);

        recipeRef = FirebaseDatabase.getInstance().getReference("recipes");

        fabAdd.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, AddRecipeActivity.class)));

        toggleSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            showMyRecipes = isChecked;
            loadRecipes();
        });

        setupCategoryButtons();
        setupSearchView();
        loadRecipes();
    }

    private void setupCategoryButtons() {
        View.OnClickListener listener = v -> {
            if (v == btnAll) selectedCategory = "All";
            else if (v == btnBreakfast) selectedCategory = "Breakfast";
            else if (v == btnLunch) selectedCategory = "Lunch";
            else if (v == btnDessert) selectedCategory = "Dessert";
            else if (v == btnSnacks) selectedCategory = "Snacks";
            loadRecipes();
        };

        btnAll.setOnClickListener(listener);
        btnBreakfast.setOnClickListener(listener);
        btnLunch.setOnClickListener(listener);
        btnDessert.setOnClickListener(listener);
        btnSnacks.setOnClickListener(listener);

    }

    private void loadRecipes() {
        Query query = recipeRef;
        if (!selectedCategory.equals("All")) {
            query = recipeRef.orderByChild("category").equalTo(selectedCategory);
        }

        query.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                recipeList.clear();
                for (DataSnapshot item : snapshot.getChildren()) {
                    Recipe recipe = item.getValue(Recipe.class);
                    if (recipe != null) {
                        boolean matchesOwner = !showMyRecipes ||
                                (recipe.getOwnerId() != null && recipe.getOwnerId().equals(currentUserId));
                        if (matchesOwner) {
                            recipeList.add(recipe);
                        }
                    }
                }
                adapter.updateList(recipeList);
                Log.d("DEBUG", "Loaded " + recipeList.size() + " recipes for category " + selectedCategory);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(MainActivity.this, "Failed to load recipes", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupSearchView() {
        searchView.clearFocus();
        searchView.setQueryHint("Search recipes...");
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                adapter.getFilter().filter(query);
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                adapter.getFilter().filter(newText);
                return false;
            }
        });
    }
}
