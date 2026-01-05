package com.example.cookkernel.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import com.example.cookkernel.R;

 /**
 * @author Omar Mohamed
 */
public class HomeFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        NavController navController = Navigation.findNavController(view);

        // Scan Camera Button
        view.findViewById(R.id.btn_scan_camera).setOnClickListener(v -> {
            navController.navigate(R.id.cameraFragment);
        });

        // Listen for result from Camera
        navController.getCurrentBackStackEntry().getSavedStateHandle().getLiveData("scanned_ingredients_list")
                .observe(getViewLifecycleOwner(), (Object result) -> {
                    if (result instanceof java.util.ArrayList) {
                        java.util.ArrayList<String> ingredients = (java.util.ArrayList<String>) result;

                        // Consume the result immediately to prevent navigation loops
                        navController.getCurrentBackStackEntry().getSavedStateHandle()
                                .remove("scanned_ingredients_list");

                        if (!ingredients.isEmpty()) {
                            Bundle args = new Bundle();
                            args.putStringArrayList("initial_ingredients", ingredients);
                            navController.navigate(R.id.action_homeFragment_to_ingredientEntryFragment, args);
                        }
                    }
                });

        // Enter Manually Text
        view.findViewById(R.id.tv_enter_manually).setOnClickListener(v -> {
            navController.navigate(R.id.action_homeFragment_to_ingredientEntryFragment);
        });

        // Favorites Navigation
        view.findViewById(R.id.btn_nav_favorites).setOnClickListener(v -> {
            navController.navigate(R.id.action_homeFragment_to_favoritesFragment);
        });
    }
}
