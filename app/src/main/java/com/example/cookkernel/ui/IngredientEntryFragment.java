package com.example.cookkernel.ui;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import com.example.cookkernel.R;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import java.util.ArrayList;
import java.util.List;

 /**
 * @author Omar Mohamed
 */
public class IngredientEntryFragment extends Fragment {

    private ChipGroup chipGroup;
    private EditText etIngredient;
    private List<String> ingredientsList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_ingredient_entry, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        NavController navController = Navigation.findNavController(view);
        chipGroup = view.findViewById(R.id.chip_group_ingredients);
        etIngredient = view.findViewById(R.id.et_ingredient_input);

        // Back Button
        view.findViewById(R.id.btn_back).setOnClickListener(v -> navController.navigateUp());

        // Add Button
        view.findViewById(R.id.btn_add_ingredient).setOnClickListener(v -> addIngredient());

        if (getArguments() != null) {
            java.util.ArrayList<String> initialList = getArguments().getStringArrayList("initial_ingredients");
            if (initialList != null) {
                for (String ing : initialList) {
                    if (!ingredientsList.contains(ing.toLowerCase())) {
                        addChip(ing);
                        ingredientsList.add(ing.toLowerCase());
                    }
                }
            }
        }

        // Find Recipes Button
        view.findViewById(R.id.btn_find_recipes).setOnClickListener(v -> {
            if (ingredientsList.isEmpty()) {
                Toast.makeText(getContext(), "Please add at least one ingredient", Toast.LENGTH_SHORT).show();
                return;
            }

            // Convert list to comma-separated string: "chicken,tomato,cheese"
            String ingredientsArg = TextUtils.join(",", ingredientsList);

            // Navigate with Bundle manually since we are not using SafeArgs plugin for
            // simplicity
            Bundle args = new Bundle();
            args.putString("ingredients", ingredientsArg);
            navController.navigate(R.id.action_ingredientEntryFragment_to_recipeListFragment, args);
        });
    }

    private void addIngredient() {
        String ingredient = etIngredient.getText().toString().trim();
        if (ingredient.isEmpty())
            return;

        if (!com.example.cookkernel.util.InputValidator.isValidIngredient(ingredient)) {
            etIngredient.setError("Invalid ingredient (at least 2 letters)");
            return;
        }

        if (ingredientsList.contains(ingredient.toLowerCase())) {
            Toast.makeText(getContext(), "Ingredient already added", Toast.LENGTH_SHORT).show();
            return;
        }

        addChip(ingredient);
        ingredientsList.add(ingredient.toLowerCase());
        etIngredient.setText("");
    }

    private void addChip(String text) {
        Chip chip = new Chip(getContext());
        chip.setText(text);
        chip.setCloseIconVisible(true);
        chip.setOnCloseIconClickListener(v -> {
            chipGroup.removeView(chip);
            ingredientsList.remove(text.toLowerCase());
        });
        chipGroup.addView(chip);
    }
}
