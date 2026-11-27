package com.example.recipehub.activities;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.bumptech.glide.Glide;
import com.example.recipehub.R;
import com.example.recipehub.models.Recipe;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class RecipeEditActivity extends AppCompatActivity {

    private EditText edtTitle, edtDesc, edtIngredients, edtSteps;
    private Spinner spinnerCategory;
    private ImageView imgRecipe;
    private Button btnUpdate;
    private DatabaseReference recipeRef;
    private String recipeId, imageUrl;

    private final String[] categories = {"Breakfast", "Lunch", "Dessert", "Snacks"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_edit);

        Toolbar toolbar = findViewById(R.id.toolbarEditRecipe);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("Edit Recipe");

        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        edtTitle = findViewById(R.id.edtTitle);
        edtDesc = findViewById(R.id.edtDesc);
        edtIngredients = findViewById(R.id.edtIngredients);
        edtSteps = findViewById(R.id.edtSteps);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        imgRecipe = findViewById(R.id.imgRecipe);
        btnUpdate = findViewById(R.id.btnUpdate);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, categories);
        spinnerCategory.setAdapter(adapter);

        recipeId = getIntent().getStringExtra("recipeId");
        recipeRef = FirebaseDatabase.getInstance().getReference("recipes").child(recipeId);

        // 🔹 Load recipe details
        recipeRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Recipe recipe = snapshot.getValue(Recipe.class);
                if (recipe != null) {
                    edtTitle.setText(recipe.getTitle());
                    edtDesc.setText(recipe.getDescription());
                    edtIngredients.setText(recipe.getIngredients());
                    edtSteps.setText(recipe.getSteps());
                    imageUrl = recipe.getImageUrl();

                    if (recipe.getCategory() != null) {
                        for (int i = 0; i < categories.length; i++) {
                            if (categories[i].equalsIgnoreCase(recipe.getCategory())) {
                                spinnerCategory.setSelection(i);
                                break;
                            }
                        }
                    }

                    Glide.with(RecipeEditActivity.this)
                            .load(imageUrl)
                            .placeholder(R.drawable.baseline_image_24)
                            .into(imgRecipe);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(RecipeEditActivity.this, "Failed to load recipe", Toast.LENGTH_SHORT).show();
            }
        });

        btnUpdate.setOnClickListener(v -> updateRecipe());
    }

    private void updateRecipe() {
        String newTitle = edtTitle.getText().toString().trim();
        String newDesc = edtDesc.getText().toString().trim();
        String newIng = edtIngredients.getText().toString().trim();
        String newSteps = edtSteps.getText().toString().trim();
        String newCategory = spinnerCategory.getSelectedItem().toString();

        if (newTitle.isEmpty() || newDesc.isEmpty() || newCategory.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        recipeRef.child("title").setValue(newTitle);
        recipeRef.child("description").setValue(newDesc);
        recipeRef.child("ingredients").setValue(newIng);
        recipeRef.child("steps").setValue(newSteps);
        recipeRef.child("category").setValue(newCategory);

        Toast.makeText(this, "✅ Recipe updated successfully!", Toast.LENGTH_SHORT).show();
        finish();
    }
}
