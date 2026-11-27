package com.example.recipehub.activities;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.recipehub.R;
import com.example.recipehub.models.Recipe;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class AddRecipeActivity extends AppCompatActivity {

    private EditText etTitle, etDescription, etIngredients, etSteps, etImageUrl;
    private Spinner spinnerCategory;
    private Button btnAddRecipe;

    private DatabaseReference recipeRef;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_recipe);

        // UI elements
        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        etIngredients = findViewById(R.id.etIngredients);
        etSteps = findViewById(R.id.etSteps);
        etImageUrl = findViewById(R.id.etImageUrl);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        btnAddRecipe = findViewById(R.id.btnAddRecipe);

        // Firebase
        auth = FirebaseAuth.getInstance();
        recipeRef = FirebaseDatabase.getInstance().getReference("recipes");

        // Spinner setup (uses cleaned category list)
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.recipe_categories,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);

        // Toolbar with back button
        Toolbar toolbar = findViewById(R.id.toolbarAddRecipe);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        // Add recipe
        btnAddRecipe.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            String description = etDescription.getText().toString().trim();
            String ingredients = etIngredients.getText().toString().trim();
            String steps = etSteps.getText().toString().trim();
            String imageUrl = etImageUrl.getText().toString().trim();
            String category = spinnerCategory.getSelectedItem().toString();

            if (title.isEmpty() || description.isEmpty() || ingredients.isEmpty() || steps.isEmpty()) {
                Toast.makeText(this, "⚠ Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            FirebaseUser currentUser = auth.getCurrentUser();
            if (currentUser == null) {
                Toast.makeText(this, "User not logged in!", Toast.LENGTH_SHORT).show();
                return;
            }

            String userEmail = currentUser.getEmail();
            String userId = currentUser.getUid();
            String id = recipeRef.push().getKey();

            if (id == null) {
                Toast.makeText(this, "Error generating recipe ID", Toast.LENGTH_SHORT).show();
                return;
            }

            Recipe recipe = new Recipe(
                    id,
                    title,
                    description,
                    ingredients,
                    steps,
                    imageUrl,
                    userEmail,
                    userId,
                    category // stored cleanly
            );

            recipeRef.child(id).setValue(recipe)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "✅ Recipe added successfully!", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "❌ Failed: " + e.getMessage(), Toast.LENGTH_LONG).show()
                    );
        });
    }
}
