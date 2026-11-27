package com.example.recipehub.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.ToggleButton;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.recipehub.R;
import com.example.recipehub.adapters.RecipeAdapter;
import com.example.recipehub.models.Recipe;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends AppCompatActivity {

    private RecyclerView recipeRecyclerView;
    private FloatingActionButton fabAdd;
    private EditText searchEditText;
    private ImageView profileIcon;

    private ToggleButton toggleAllRecipes, toggleMyRecipes, toggleFavorites;

    private TextView btnAll, btnBreakfast, btnLunch, btnDessert, btnSnacks;
    private TextView[] categoryButtons;

    private final List<Recipe> recipeList = new ArrayList<>();
    private RecipeAdapter recipeAdapter;

    private DatabaseReference dbRef, favoritesRef;
    private FirebaseAuth auth;
    private String currentUserId;

    private boolean showMyRecipes = false;
    private boolean showFavorites = false;
    private String selectedCategory = "All";

    private ValueEventListener recipeListener;
    private ValueEventListener favoritesListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // UI
        recipeRecyclerView = findViewById(R.id.recyclerView);
        fabAdd = findViewById(R.id.fabAdd);
        searchEditText = findViewById(R.id.searchEditText);
        profileIcon = findViewById(R.id.profileIcon);

        toggleAllRecipes = findViewById(R.id.toggleAllRecipes);
        toggleMyRecipes = findViewById(R.id.toggleMyRecipes);
        toggleFavorites = findViewById(R.id.toggleFavorites);

        btnAll = findViewById(R.id.btnAll);
        btnBreakfast = findViewById(R.id.btnBreakfast);
        btnLunch = findViewById(R.id.btnLunch);
        btnDessert = findViewById(R.id.btnDessert);
        btnSnacks = findViewById(R.id.btnSnacks);

        categoryButtons = new TextView[]{btnAll, btnBreakfast, btnLunch, btnDessert, btnSnacks};

        // Firebase
        auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() == null) {
            startActivity(new Intent(HomeActivity.this, AuthActivity.class));
            finish();
            return;
        }

        currentUserId = auth.getCurrentUser().getUid();
        dbRef = FirebaseDatabase.getInstance().getReference("recipes");
        favoritesRef = FirebaseDatabase.getInstance().getReference("favorites").child(currentUserId);

        // RecyclerView setup
        recipeRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        recipeAdapter = new RecipeAdapter(this, recipeList, currentUserId);
        recipeRecyclerView.setAdapter(recipeAdapter);

        fabAdd.setOnClickListener(v -> startActivity(new Intent(HomeActivity.this, AddRecipeActivity.class)));

        profileIcon.setOnClickListener(v -> startActivity(new Intent(HomeActivity.this, ProfileActivity.class)));

        toggleAllRecipes.setOnClickListener(v -> {
            showMyRecipes = false;
            showFavorites = false;

            toggleAllRecipes.setChecked(true);
            toggleMyRecipes.setChecked(false);
            toggleFavorites.setChecked(false);

            loadRecipes();
        });

        toggleMyRecipes.setOnClickListener(v -> {
            showMyRecipes = true;
            showFavorites = false;

            toggleMyRecipes.setChecked(true);
            toggleAllRecipes.setChecked(false);
            toggleFavorites.setChecked(false);

            loadRecipes();
        });

        toggleFavorites.setOnClickListener(v -> {
            showFavorites = true;
            showMyRecipes = false;

            toggleFavorites.setChecked(true);
            toggleAllRecipes.setChecked(false);
            toggleMyRecipes.setChecked(false);

            loadFavoriteRecipes();
        });

        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                recipeAdapter.getFilter().filter(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        setCategoryButton(btnAll, "All");
        setCategoryButton(btnBreakfast, "Breakfast");
        setCategoryButton(btnLunch, "Lunch");
        setCategoryButton(btnDessert, "Dessert");
        setCategoryButton(btnSnacks, "Snacks");

        highlightSelectedCategory(btnAll); // Default selected category

        loadRecipes();
    }

    private void setCategoryButton(TextView button, String categoryName) {
        button.setOnClickListener(v -> {
            selectedCategory = categoryName;
            highlightSelectedCategory(button);

            if (showFavorites) {
                loadFavoriteRecipes();
            } else {
                loadRecipes();
            }
        });
    }

    private void highlightSelectedCategory(TextView selectedBtn) {
        for (TextView b : categoryButtons) {
            b.setSelected(false);
            b.setEnabled(true);
        }

        selectedBtn.setSelected(true);
        selectedBtn.setEnabled(false);
    }

    private void loadRecipes() {
        if (favoritesListener != null) favoritesRef.removeEventListener(favoritesListener);
        if (recipeListener != null) dbRef.removeEventListener(recipeListener);

        recipeListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                recipeList.clear();

                for (DataSnapshot data : snapshot.getChildren()) {
                    Recipe recipe = data.getValue(Recipe.class);
                    if (recipe == null) continue;

                    boolean isMine = !showMyRecipes ||
                            (recipe.getOwnerId() != null &&
                                    recipe.getOwnerId().equals(currentUserId));

                    boolean matchesCategory = selectedCategory.equals("All") ||
                            (recipe.getCategory() != null &&
                                    recipe.getCategory().equalsIgnoreCase(selectedCategory));

                    if (isMine && matchesCategory) {
                        recipeList.add(recipe);
                    }
                }

                recipeAdapter.updateList(recipeList);
            }

            @Override public void onCancelled(@NonNull DatabaseError error) {}
        };

        dbRef.addValueEventListener(recipeListener);
    }

    private void loadFavoriteRecipes() {
        if (recipeListener != null) dbRef.removeEventListener(recipeListener);

        favoritesListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot favSnapshot) {
                recipeList.clear();

                if (!favSnapshot.exists()) {
                    recipeAdapter.updateList(recipeList);
                    return;
                }

                for (DataSnapshot snap : favSnapshot.getChildren()) {
                    String favId = snap.getKey();
                    if (favId == null) continue;

                    dbRef.child(favId).addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot recipeSnap) {
                            Recipe recipe = recipeSnap.getValue(Recipe.class);

                            if (recipe != null) {
                                boolean matchesCategory = selectedCategory.equals("All") ||
                                        (recipe.getCategory() != null &&
                                                recipe.getCategory().equalsIgnoreCase(selectedCategory));

                                if (matchesCategory) {
                                    recipeList.add(recipe);
                                }
                            }

                            recipeAdapter.updateList(recipeList);
                        }

                        @Override public void onCancelled(@NonNull DatabaseError error) {}
                    });
                }
            }

            @Override public void onCancelled(@NonNull DatabaseError error) {}
        };

        favoritesRef.addListenerForSingleValueEvent(favoritesListener);
    }
}
