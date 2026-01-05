package com.example.cookkernel.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "recipes")
 /**
 * @author Munther Moufeed
 */
public class RecipeEntity {
    @PrimaryKey
    public int id;

    public String title;
    public String image;
    public int readyInMinutes;

    // Storing complex data as strings (JSON)
    public String ingredientsJson;
    public String instructionsJson;
    public String nutritionJson;
}
