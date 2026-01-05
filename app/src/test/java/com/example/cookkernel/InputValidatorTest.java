package com.example.cookkernel;

import org.junit.Test;
import static org.junit.Assert.*;
import com.example.cookkernel.util.InputValidator;

/**
 * @author Munther Moufeed
 */
public class InputValidatorTest {

    @Test
    public void ingredient_isValid() {
        assertTrue(InputValidator.isValidIngredient("Chicken"));
        assertTrue(InputValidator.isValidIngredient("bell pepper"));
        assertTrue(InputValidator.isValidIngredient("Salt"));
    }

    @Test
    public void ingredient_isInvalid() {
        assertFalse("Empty string should be invalid", InputValidator.isValidIngredient(""));
        assertFalse("Single character should be invalid", InputValidator.isValidIngredient("a"));
        assertFalse("Numbers should be invalid", InputValidator.isValidIngredient("123"));
        assertFalse("Null should be invalid", InputValidator.isValidIngredient(null));
        assertFalse("Whitespace only should be invalid", InputValidator.isValidIngredient("   "));
        assertFalse("Special characters should be invalid", InputValidator.isValidIngredient("Chicken!"));
    }
}
