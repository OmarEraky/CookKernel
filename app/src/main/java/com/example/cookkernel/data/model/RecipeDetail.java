package com.example.cookkernel.data.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

 /**
 * @author Munther Moufeed
 */
public class RecipeDetail {
    @SerializedName("id")
    public int id;

    @SerializedName("title")
    public String title;

    @SerializedName("image")
    public String image;

    @SerializedName("readyInMinutes")
    public int readyInMinutes;

    @SerializedName("extendedIngredients")
    public List<Ingredient> extendedIngredients;

    @SerializedName("analyzedInstructions")
    public List<AnalyzedInstruction> analyzedInstructions;

    @SerializedName("summary")
    public String summary;

    public static class Ingredient {
        @SerializedName("original")
        public String original;
    }

    public static class AnalyzedInstruction {
        @SerializedName("steps")
        public List<Step> steps;
    }

    public static class Step {
        @SerializedName("number")
        public int number;
        @SerializedName("step")
        public String step;
    }

    @SerializedName("nutrition")
    public Nutrition nutrition;

    public static class Nutrition {
        @SerializedName("nutrients")
        public List<Nutrient> nutrients;
    }

    public static class Nutrient {
        @SerializedName("name")
        public String name;
        @SerializedName("amount")
        public double amount;
        @SerializedName("unit")
        public String unit;
    }
}
