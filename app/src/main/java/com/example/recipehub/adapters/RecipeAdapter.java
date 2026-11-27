package com.example.recipehub.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.MenuInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.recipehub.R;
import com.example.recipehub.activities.RecipeDetailActivity;
import com.example.recipehub.activities.RecipeEditActivity;
import com.example.recipehub.models.Recipe;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class RecipeAdapter extends RecyclerView.Adapter<RecipeAdapter.ViewHolder> implements Filterable {

    private final Context context;
    private List<Recipe> recipeList;
    private List<Recipe> recipeListFull;
    private final String currentUserId;

    private final DatabaseReference favoritesRef;

    public RecipeAdapter(Context context, List<Recipe> recipeList, String currentUserId) {
        this.context = context;
        this.recipeList = recipeList;
        this.recipeListFull = new ArrayList<>(recipeList);
        this.currentUserId = currentUserId;

        favoritesRef = FirebaseDatabase.getInstance()
                .getReference("favorites")
                .child(currentUserId);
    }

    public void updateList(List<Recipe> newList) {
        this.recipeList = newList;
        this.recipeListFull = new ArrayList<>(newList);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RecipeAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_recipe, parent, false);
        return new RecipeAdapter.ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecipeAdapter.ViewHolder holder, int position) {
        Recipe recipe = recipeList.get(position);

        holder.txtTitle.setText(recipe.getTitle());
        holder.txtDesc.setText(recipe.getDescription());

        Glide.with(context)
                .load(recipe.getImageUrl())
                .placeholder(R.drawable.baseline_image_24)
                .into(holder.imgRecipe);

        favoritesRef.child(recipe.getId()).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                boolean isFavorite = snapshot.exists();

                holder.imgFavorite.setImageResource(
                        isFavorite ? R.drawable.ic_favorite_filled : R.drawable.ic_favorite_border
                );

                holder.imgFavorite.setTag(isFavorite); // Save state in tag
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) { }
        });

        holder.imgFavorite.setOnClickListener(v -> {
            boolean currentlyFavorite = (boolean) holder.imgFavorite.getTag();

            if (currentlyFavorite) {
                favoritesRef.child(recipe.getId()).removeValue();
                holder.imgFavorite.setImageResource(R.drawable.ic_favorite_border);
                holder.imgFavorite.setTag(false);
                Toast.makeText(context, "Removed from Favorites", Toast.LENGTH_SHORT).show();
            } else {
                favoritesRef.child(recipe.getId()).setValue(true);
                holder.imgFavorite.setImageResource(R.drawable.ic_favorite_filled);
                holder.imgFavorite.setTag(true);
                Toast.makeText(context, "Added to Favorites", Toast.LENGTH_SHORT).show();
            }
        });

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, RecipeDetailActivity.class);
            intent.putExtra("recipeId", recipe.getId());
            intent.putExtra("title", recipe.getTitle());
            intent.putExtra("description", recipe.getDescription());
            intent.putExtra("ingredients", recipe.getIngredients());
            intent.putExtra("steps", recipe.getSteps());
            intent.putExtra("imageUrl", recipe.getImageUrl());
            context.startActivity(intent);
        });

        if (recipe.getOwnerId() != null && recipe.getOwnerId().equals(currentUserId)) {
            holder.imgMore.setVisibility(View.VISIBLE);
            holder.imgMore.setOnClickListener(v -> showPopupMenu(v, recipe));
        } else {
            holder.imgMore.setVisibility(View.GONE);
        }
    }

    private void showPopupMenu(View view, Recipe recipe) {
        PopupMenu popupMenu = new PopupMenu(context, view);
        MenuInflater inflater = popupMenu.getMenuInflater();
        inflater.inflate(R.menu.recipe_item_menu, popupMenu.getMenu());

        popupMenu.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.action_edit) {
                Intent editIntent = new Intent(context, RecipeEditActivity.class);
                editIntent.putExtra("recipeId", recipe.getId());
                editIntent.putExtra("title", recipe.getTitle());
                editIntent.putExtra("description", recipe.getDescription());
                editIntent.putExtra("ingredients", recipe.getIngredients());
                editIntent.putExtra("steps", recipe.getSteps());
                editIntent.putExtra("imageUrl", recipe.getImageUrl());
                context.startActivity(editIntent);
                return true;

            } else if (itemId == R.id.action_delete) {
                deleteRecipe(recipe);
                return true;
            }
            return false;
        });

        popupMenu.show();
    }

    private void deleteRecipe(Recipe recipe) {
        DatabaseReference recipeRef = FirebaseDatabase.getInstance()
                .getReference("recipes")
                .child(recipe.getId());

        recipeRef.removeValue()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(context, "Recipe deleted", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(context, "Delete failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    public int getItemCount() {
        return recipeList.size();
    }

    @Override
    public Filter getFilter() {
        return recipeFilter;
    }

    private final Filter recipeFilter = new Filter() {
        @Override
        protected FilterResults performFiltering(CharSequence constraint) {
            List<Recipe> filteredList = new ArrayList<>();
            if (constraint == null || constraint.length() == 0) {
                filteredList.addAll(recipeListFull);
            } else {
                String filterPattern = constraint.toString().toLowerCase().trim();
                for (Recipe recipe : recipeListFull) {
                    if (recipe.getTitle().toLowerCase().contains(filterPattern)
                            || recipe.getDescription().toLowerCase().contains(filterPattern)) {
                        filteredList.add(recipe);
                    }
                }
            }
            FilterResults results = new FilterResults();
            results.values = filteredList;
            return results;
        }

        @Override
        protected void publishResults(CharSequence constraint, FilterResults results) {
            recipeList.clear();
            recipeList.addAll((List<Recipe>) results.values);
            notifyDataSetChanged();
        }
    };

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgRecipe, imgMore, imgFavorite;
        TextView txtTitle, txtDesc;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgRecipe = itemView.findViewById(R.id.imgRecipe);
            txtTitle = itemView.findViewById(R.id.txtTitle);
            txtDesc = itemView.findViewById(R.id.txtDesc);
            imgMore = itemView.findViewById(R.id.imgMore);
            imgFavorite = itemView.findViewById(R.id.imgFavorite); // ❤️ new
        }
    }
}
