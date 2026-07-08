package com.rugedit.misenvios.webs.servicios.spp;


import com.rugedit.misenvios.webs.Responses.ImagenResponse;

import java.util.List;

import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.http.Header;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;

public interface MultyImageService {
    @Multipart
    @POST("flameandroid13/imagen/set.php")
    Call<List<ImagenResponse>> saveImages(@Part List<MultipartBody.Part> files, @Header("Authorization") String authHeader, @Part("version") String versionRequest);
}

