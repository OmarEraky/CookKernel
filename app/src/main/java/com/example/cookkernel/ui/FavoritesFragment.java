package com.example.cookkernel.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Room;
import com.example.cookkernel.R;
import com.example.cookkernel.data.AppDatabase;
import com.example.cookkernel.data.RecipeEntity;
import com.example.cookkernel.data.model.Recipe;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

 /**
 * @author Omar Mohamed
 */
public class FavoritesFragment extends Fragment {

    private RecyclerView recyclerView;
    private RecipeAdapter adapter;
    private AppDatabase db;
    private ExecutorService executor = Executors.newSingleThreadExecutor();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_favorites, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        NavController navController = Navigation.findNavController(view);
        db = Room.databaseBuilder(requireContext(), AppDatabase.class, "cookkernel-db")
                .fallbackToDestructiveMigration()
                .build();

        recyclerView = view.findViewById(R.id.rv_favorites_list);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        adapter = new RecipeAdapter(getContext(), new ArrayList<>(), recipe -> {
            Bundle args = new Bundle();
            args.putInt("recipeId", recipe.id);
            navController.navigate(R.id.action_favoritesFragment_to_recipeDetailFragment, args);
        });
        recyclerView.setAdapter(adapter);

        // Header Navigation
        view.findViewById(R.id.btn_back).setOnClickListener(v -> navController.navigateUp());

        // Footer Navigation
        view.findViewById(R.id.btn_nav_home).setOnClickListener(v -> navController.navigate(R.id.homeFragment));

        loadFavorites();
    }

    private void loadFavorites() {
        executor.execute(() -> {
            List<RecipeEntity> entities = db.recipeDao().getAll();

            // Convert Entity to Model for Adapter
            List<Recipe> recipes = new ArrayList<>();
            for (RecipeEntity entity : entities) {
                Recipe r = new Recipe();
                r.id = entity.id;
                r.title = entity.title;
                r.image = entity.image;
                // Favorites don't really have "missing count" context, so we can hide or set to
                // 0
                r.missedIngredientCount = 0;
                recipes.add(r);
            }

            requireActivity().runOnUiThread(() -> {
                adapter.updateData(recipes);
            });
        });
    }
}
