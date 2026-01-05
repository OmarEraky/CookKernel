package com.example.cookkernel.network;

import com.example.cookkernel.data.model.Recipe;
import com.example.cookkernel.data.model.RecipeDetail;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

 /**
 * @author Munther Moufeed
 */
public interface SpoonacularService {

        @GET("recipes/findByIngredients")
        Call<List<Recipe>> findRecipesByIngredients(
                        @Query("ingredients") String ingredients,
                        @Query("number") int number,
                        @Query("apiKey") String apiKey);

        @GET("recipes/{id}/information")
        Call<RecipeDetail> getRecipeInformation(
                        @Path("id") int id,
                        @Query("includeNutrition") boolean includeNutrition,
                        @Query("apiKey") String apiKey);

        @retrofit2.http.POST("food/images/classify")
        Call<com.example.cookkernel.data.model.ImageClassificationResponse> classifyImage(
                        @retrofit2.http.Part okhttp3.MultipartBody.Part image,
                        @Query("apiKey") String apiKey);

        @GET("recipes/informationBulk")
        Call<List<RecipeDetail>> getRecipeInformationBulk(
                        @Query("ids") String ids,
                        @Query("apiKey") String apiKey);
}
