package com.example.cookkernel.ui;

import android.os.Bundle;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.room.Room;
import com.bumptech.glide.Glide;
import com.example.cookkernel.R;
import com.example.cookkernel.data.AppDatabase;
import com.example.cookkernel.data.RecipeEntity;
import com.example.cookkernel.data.model.RecipeDetail;
import com.example.cookkernel.network.ApiClient;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

 /**
 * @author Omar Mohamed
 */
public class RecipeDetailFragment extends Fragment {

    private int recipeId;
    private AppDatabase db;
    private RecipeDetail currentRecipe;
    private ExecutorService executor = Executors.newSingleThreadExecutor();
    private Gson gson = new Gson();

    private ImageView ivImage;
    private TextView tvTitle, tvTime, tvIngredients, tvInstructions;
    private ImageButton btnFavorite;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_recipe_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        NavController navController = Navigation.findNavController(view);
        if (getArguments() != null) {
            recipeId = getArguments().getInt("recipeId");
        }

        db = Room.databaseBuilder(requireContext(), AppDatabase.class, "cookkernel-db")
                .fallbackToDestructiveMigration()
                .build();

        ivImage = view.findViewById(R.id.iv_recipe_detail_image);
        tvTitle = view.findViewById(R.id.tv_detail_title);
        tvTime = view.findViewById(R.id.tv_detail_time);
        tvIngredients = view.findViewById(R.id.tv_ingredients_list);
        tvInstructions = view.findViewById(R.id.tv_instructions);
        btnFavorite = view.findViewById(R.id.btn_favorite);

        view.findViewById(R.id.btn_back).setOnClickListener(v -> navController.navigateUp());

        btnFavorite.setOnClickListener(v -> toggleFavorite());

        fetchRecipeDetails();

    }

    private void fetchRecipeDetails() {
        executor.execute(() -> {
            RecipeEntity existing = db.recipeDao().getById(recipeId);
            if (existing != null && existing.ingredientsJson != null) {
                // Load from DB
                RecipeDetail recipe = new RecipeDetail();
                recipe.id = existing.id;
                recipe.title = existing.title;
                recipe.image = existing.image;
                recipe.readyInMinutes = existing.readyInMinutes;

                // Deserialize
                try {
                    Type ingredientType = new TypeToken<List<RecipeDetail.Ingredient>>() {
                    }.getType();
                    recipe.extendedIngredients = gson.fromJson(existing.ingredientsJson, ingredientType);

                    Type instructionType = new TypeToken<List<RecipeDetail.AnalyzedInstruction>>() {
                    }.getType();
                    recipe.analyzedInstructions = gson.fromJson(existing.instructionsJson, instructionType);

                    Type nutritionType = new TypeToken<RecipeDetail.Nutrition>() {
                    }.getType();
                    recipe.nutrition = gson.fromJson(existing.nutritionJson, nutritionType);
                } catch (Exception e) {
                    e.printStackTrace();
                }

                requireActivity().runOnUiThread(() -> {
                    currentRecipe = recipe;
                    displayData(currentRecipe);
                    // Update favorite icon state since we know it's in DB
                    btnFavorite.setImageResource(android.R.drawable.star_on);
                });
            } else {
                // Fetch from Network
                requireActivity().runOnUiThread(this::fetchFromNetwork);
            }
        });
    }

    private void fetchFromNetwork() {
        ApiClient.getService().getRecipeInformation(recipeId, true, ApiClient.API_KEY)
                .enqueue(new Callback<RecipeDetail>() {
                    @Override
                    public void onResponse(Call<RecipeDetail> call, Response<RecipeDetail> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            currentRecipe = response.body();
                            displayData(currentRecipe);
                            // After network fetch, update favorite icon state check
                            checkIfFavorite();
                        }
                    }

                    @Override
                    public void onFailure(Call<RecipeDetail> call, Throwable t) {
                        Toast.makeText(getContext(), "Error loading details", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void displayData(RecipeDetail recipe) {
        tvTitle.setText(recipe.title);
        tvTime.setText(recipe.readyInMinutes + " min");
        Glide.with(this).load(recipe.image).into(ivImage);

        StringBuilder ingredients = new StringBuilder();
        if (recipe.extendedIngredients != null) {
            for (RecipeDetail.Ingredient ing : recipe.extendedIngredients) {
                ingredients.append("• ").append(ing.original).append("\n");
            }
        }
        tvIngredients.setText(ingredients.toString());

        StringBuilder instructions = new StringBuilder();
        if (recipe.analyzedInstructions != null && !recipe.analyzedInstructions.isEmpty()) {
            for (RecipeDetail.Step step : recipe.analyzedInstructions.get(0).steps) {
                instructions.append(step.number).append(". ").append(step.step).append("\n\n");
            }
        } else if (recipe.summary != null) {
            instructions.append(Html.fromHtml(recipe.summary, Html.FROM_HTML_MODE_COMPACT));
        }
        tvInstructions.setText(instructions.toString());

        if (recipe.nutrition != null && recipe.nutrition.nutrients != null) {
            StringBuilder nutritonText = new StringBuilder();
            for (RecipeDetail.Nutrient n : recipe.nutrition.nutrients) {
                // Filter for main ones only to avoid clutter
                if (n.name.equals("Calories") || n.name.equals("Protein") || n.name.equals("Fat")
                        || n.name.equals("Carbohydrates")) {
                    nutritonText.append(n.name).append(": ").append((int) n.amount).append(n.unit).append("\n");
                }
            }
            TextView tvNutrition = getView().findViewById(R.id.tv_nutrition_info);
            tvNutrition.setText(nutritonText.toString());
        }
    }

    private void toggleFavorite() {
        if (currentRecipe == null)
            return;

        executor.execute(() -> {
            RecipeEntity existing = db.recipeDao().getById(recipeId);
            if (existing == null) {
                // Add to favorites
                RecipeEntity entity = new RecipeEntity();
                entity.id = currentRecipe.id;
                entity.title = currentRecipe.title;
                entity.image = currentRecipe.image;
                entity.readyInMinutes = currentRecipe.readyInMinutes;

                // Serialize details
                entity.ingredientsJson = gson.toJson(currentRecipe.extendedIngredients);
                entity.instructionsJson = gson.toJson(currentRecipe.analyzedInstructions);
                entity.nutritionJson = gson.toJson(currentRecipe.nutrition);

                db.recipeDao().insert(entity);
                requireActivity().runOnUiThread(() -> {
                    btnFavorite.setImageResource(android.R.drawable.star_on);
                    Toast.makeText(getContext(), "Saved to Favorites", Toast.LENGTH_SHORT).show();
                });
            } else {
                // Remove
                db.recipeDao().delete(existing);
                requireActivity().runOnUiThread(() -> {
                    btnFavorite.setImageResource(android.R.drawable.star_off);
                    Toast.makeText(getContext(), "Removed from Favorites", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void checkIfFavorite() {
        executor.execute(() -> {
            RecipeEntity existing = db.recipeDao().getById(recipeId);
            boolean isFav = existing != null;
            requireActivity().runOnUiThread(() -> {
                btnFavorite.setImageResource(isFav ? android.R.drawable.star_on : android.R.drawable.star_off);
            });
        });
    }
}
