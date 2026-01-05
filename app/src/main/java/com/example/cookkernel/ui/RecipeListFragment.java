package com.example.cookkernel.ui;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.cookkernel.R;
import com.example.cookkernel.data.model.Recipe;
import com.example.cookkernel.network.ApiClient;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

 /**
 * @author Omar Mohamed
 */
public class RecipeListFragment extends Fragment {

    private RecyclerView recyclerView;
    private RecipeAdapter adapter;
    private String ingredients;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_recipe_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        NavController navController = Navigation.findNavController(view);

        // Get Arguments
        if (getArguments() != null) {
            ingredients = getArguments().getString("ingredients", "");
        }

        // Setup RecyclerView
        recyclerView = view.findViewById(R.id.rv_recipe_list);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new RecipeAdapter(getContext(), new ArrayList<>(), recipe -> {
            // Navigate to Detail
            Bundle args = new Bundle();
            args.putInt("recipeId", recipe.id);
            navController.navigate(R.id.action_recipeListFragment_to_recipeDetailFragment, args);
        });
        recyclerView.setAdapter(adapter);

        // Back Button
        view.findViewById(R.id.btn_back).setOnClickListener(v -> navController.navigateUp());

        // Fetch Data
        if (ingredients != null && !ingredients.isEmpty()) {
            fetchRecipes(ingredients);
        }
    }

    private void fetchRecipes(String ingredients) {
        // Find 10 recipes
        ApiClient.getService().findRecipesByIngredients(ingredients, 10, ApiClient.API_KEY)
                .enqueue(new Callback<List<Recipe>>() {
                    @Override
                    public void onResponse(Call<List<Recipe>> call, Response<List<Recipe>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            List<Recipe> recipes = response.body();

                            // Sort by missed ingredient count (Ascending)
                            java.util.Collections.sort(recipes,
                                    (r1, r2) -> Integer.compare(r1.missedIngredientCount, r2.missedIngredientCount));

                            adapter.updateData(recipes);

                            if (recipes.isEmpty()) {
                                Toast.makeText(getContext(), "No recipes found", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(getContext(), "Failed to fetch recipes", Toast.LENGTH_SHORT).show();
                            Log.e("RecipeList", "Error: " + response.code());
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Recipe>> call, Throwable t) {
                        Toast.makeText(getContext(), "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        Log.e("RecipeList", "Failure: ", t);
                    }
                });
    }
}
