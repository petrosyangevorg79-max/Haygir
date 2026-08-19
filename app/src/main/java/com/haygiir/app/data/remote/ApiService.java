package com.haygiir.app.data.remote;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.POST;

public interface ApiService {
    @POST("chat/completions")
    Call<ChatResponse> getChatCompletion(
            @Header("Authorization") String authorization,
            @Body ChatRequest request
    );
}