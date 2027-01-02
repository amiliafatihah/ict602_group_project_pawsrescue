package com.example.pawsrescue;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

// Singleton Retrofit client pointing to the XAMPP pet_tracker API
public class RetrofitClient {
    // Use your PC's Wi-Fi IPv4 address from `ipconfig` on a physical phone
    private static final String BASE_URL = "http://YOUR_PC_IP/pet_tracker/";

    private static Retrofit retrofit;

    public static PetApiService getApiService() {
        // Create Retrofit once and reuse it
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit.create(PetApiService.class);
    }
}