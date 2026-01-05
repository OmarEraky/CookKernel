package com.example.cookkernel.data.model;

import com.example.cookkernel.data.RecipeEntity;
import com.google.gson.annotations.SerializedName;

 /**
 * @author Munther Moufeed
 */
public class Recipe {
    @SerializedName("id")
    public int id;

    @SerializedName("title")
    public String title;

    @SerializedName("image")
    public String image;

    @SerializedName("missedIngredientCount")
    public int missedIngredientCount;

    @SerializedName("usedIngredientCount")
    public int usedIngredientCount;

    @SerializedName("readyInMinutes")
    public int readyInMinutes;

    // Helper to convert to Entity
    public RecipeEntity toEntity() {
        RecipeEntity entity = new RecipeEntity();
        entity.id = this.id;
        entity.title = this.title;
        entity.image = this.image;
        // Default value, actual detail fetch updates this
        entity.readyInMinutes = 0;
        return entity;
    }
}
