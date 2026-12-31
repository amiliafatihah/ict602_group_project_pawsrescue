package com.example.pawsrescue;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    // 127.0.0.1 == 10.0.2.2 in emulator (localhost)
    private static final String BASE_URL = "http://10.0.2.2/pet_tracker/*";

    private  static Retrofit retrofit = null;

    public static PetApiService getApiService() {

        if(retrofit == null){
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit.create(PetApiService.class);
    }
}

