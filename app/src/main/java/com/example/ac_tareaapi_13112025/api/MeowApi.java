package com.example.ac_tareaapi_13112025.api;

import com.example.ac_tareaapi_13112025.model.MeowResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface MeowApi {
    @GET("/")
    Call<MeowResponse> getFacts(
            @Query("count") Integer count,
            @Query("id") Integer id,
            @Query("lang") String lang
    );
}


