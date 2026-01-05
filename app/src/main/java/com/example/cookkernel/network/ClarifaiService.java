package com.example.cookkernel.network;

import com.example.cookkernel.data.model.ClarifaiRequest;
import com.example.cookkernel.data.model.ClarifaiResponse;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.Headers;
import retrofit2.http.POST;

 /**
 * @author Munther Moufeed
 */
public interface ClarifaiService {
    // Model ID: bd367be194cf45149e75f01d59f77ba7 (Food Item Recognition)
    // Version ID: dfebc169854e429086aceb8368662641 (Required for App Key access)
    @Headers("Content-Type: application/json")
    @POST("v2/models/bd367be194cf45149e75f01d59f77ba7/versions/dfebc169854e429086aceb8368662641/outputs")
    Call<ClarifaiResponse> predictFood(
            @Header("Authorization") String authorization,
            @Body ClarifaiRequest request);
}
