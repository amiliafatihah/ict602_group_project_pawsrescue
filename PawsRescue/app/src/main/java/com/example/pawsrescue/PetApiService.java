package com.example.pawsrescue;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

// API endpoints for map markers and user authentication
public interface PetApiService {
    @GET("api.php")
    Call<List<PetPointInfo>> getPets();

    @POST("login.php")
    Call<AuthResponse> login(@Body AuthRequest request);

    @POST("register.php")
    Call<AuthResponse> register(@Body AuthRequest request);

    // Submit a new report to pet_reports via api.php
    @POST("api.php")
    Call<ReportResponse> createReport(@Body ReportRequest request);
}