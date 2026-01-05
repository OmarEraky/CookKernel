package com.example.cookkernel.data.model;

import com.google.gson.annotations.SerializedName;

 /**
 * @author Munther Moufeed
 */
public class ImageClassificationResponse {
    @SerializedName("category")
    private String category;

    @SerializedName("probability")
    private double probability;

    @SerializedName("status")
    private String status;

    public String getCategory() {
        return category;
    }

    public double getProbability() {
        return probability;
    }
}
