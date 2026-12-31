package com.example.pawsrescue;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;

public interface PetApiService {

    @GET("api.php")
    Call<List<PetPointInfo>> getPets();
}
