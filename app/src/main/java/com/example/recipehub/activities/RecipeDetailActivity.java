package com.example.recipehub.activities;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.bumptech.glide.Glide;
import com.example.recipehub.R;

public class RecipeDetailActivity extends AppCompatActivity {

    private ImageView imgRecipeDetail;
    private TextView txtRecipeTitle, txtRecipeDesc, txtRecipeIngredients, txtRecipeSteps;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_detail);

        imgRecipeDetail = findViewById(R.id.imgRecipeDetail);
        txtRecipeTitle = findViewById(R.id.txtRecipeTitle);
        txtRecipeDesc = findViewById(R.id.txtRecipeDesc);
        txtRecipeIngredients = findViewById(R.id.txtRecipeIngredients);
        txtRecipeSteps = findViewById(R.id.txtRecipeSteps);

        Toolbar toolbar = findViewById(R.id.toolbarDetail);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);  // Enables back arrow
        getSupportActionBar().setHomeAsUpIndicator(R.drawable.ic_arrow_back);  // Custom back icon

        String title = getIntent().getStringExtra("title");
        String desc = getIntent().getStringExtra("description");
        String ingredients = getIntent().getStringExtra("ingredients");
        String steps = getIntent().getStringExtra("steps");
        String imageUrl = getIntent().getStringExtra("imageUrl");

        txtRecipeTitle.setText(title);
        txtRecipeDesc.setText(desc);
        txtRecipeIngredients.setText(ingredients);
        txtRecipeSteps.setText(steps);

        if (imageUrl != null && !imageUrl.isEmpty()) {
            Glide.with(this).load(imageUrl).placeholder(R.drawable.baseline_image_24).into(imgRecipeDetail);
        } else {
            imgRecipeDetail.setImageResource(R.drawable.baseline_image_24);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
