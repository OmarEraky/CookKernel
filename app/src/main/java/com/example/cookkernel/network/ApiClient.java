package com.example.cookkernel.network;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

 /**
 * @author Munther Moufeed
 */
public class ApiClient {
    private static final String BASE_URL = "https://api.spoonacular.com/";
    // Keeping key here for simplicity as requested, usually usually in BuildConfig
    public static final String API_KEY = "e06c03d11be84d7aba833be68d524504";

    private static Retrofit retrofit = null;

    public static SpoonacularService getService() {
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit.create(SpoonacularService.class);
    }

    private static Retrofit clarifaiRetrofit = null;

    public static ClarifaiService getClarifaiService() {
        if (clarifaiRetrofit == null) {
            clarifaiRetrofit = new Retrofit.Builder()
                    .baseUrl("https://api.clarifai.com/")
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return clarifaiRetrofit.create(ClarifaiService.class);
    }
}