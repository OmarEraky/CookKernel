package com.example.cookkernel;

import org.junit.Test;
import static org.junit.Assert.*;
import com.example.cookkernel.util.InputValidator;

public class IngredientValidatorTest {
    @Test
    public void ingredient_isValid() {
        assertTrue(InputValidator.isValidIngredient("Chicken"));
        assertTrue(InputValidator.isValidIngredient("bell pepper"));
    }

    @Test
    public void ingredient_isInvalid() {
        assertFalse(InputValidator.isValidIngredient(""));
        assertFalse(InputValidator.isValidIngredient("a")); // Too short
        assertFalse(InputValidator.isValidIngredient("123")); // Numbers
        assertFalse(InputValidator.isValidIngredient(null));
    }
}
