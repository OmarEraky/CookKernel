package com.example.cookkernel.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.cookkernel.R;
import com.example.cookkernel.data.model.Recipe;
import java.util.List;

 /**
 * @author Omar Mohamed
 */
public class RecipeAdapter extends RecyclerView.Adapter<RecipeAdapter.RecipeViewHolder> {

    private List<Recipe> recipes;
    private Context context;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Recipe recipe);
    }

    public RecipeAdapter(Context context, List<Recipe> recipes, OnItemClickListener listener) {
        this.context = context;
        this.recipes = recipes;
        this.listener = listener;
    }

    public void updateData(List<Recipe> newRecipes) {
        this.recipes = newRecipes;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RecipeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_recipe, parent, false);
        return new RecipeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecipeViewHolder holder, int position) {
        Recipe recipe = recipes.get(position);
        holder.bind(recipe, listener);
    }

    @Override
    public int getItemCount() {
        return recipes.size();
    }

    class RecipeViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        TextView title;
        TextView missingIngredients;

        public RecipeViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.iv_recipe_image);
            title = itemView.findViewById(R.id.tv_recipe_title);
            missingIngredients = itemView.findViewById(R.id.tv_missing_ingredients);
        }

        public void bind(final Recipe recipe, final OnItemClickListener listener) {
            title.setText(recipe.title);
            missingIngredients.setText("Missing: " + recipe.missedIngredientCount + " ingredients");

            Glide.with(context)
                    .load(recipe.image)
                    .placeholder(R.mipmap.ic_launcher) // using launcher as placeholder
                    .into(imageView);

            itemView.setOnClickListener(v -> listener.onItemClick(recipe));
        }
    }
}
