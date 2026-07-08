package com.rugedit.misenvios.webs.servicios.spp;

import com.rugedit.misenvios.webs.Responses.FirmaResponse;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Header;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;

public interface FirmaImageService {
    @Multipart
    @POST("flameandroid13/imagen/firma.php")
    Call<FirmaResponse> saveFirma(
            @Part MultipartBody.Part firma,
            @Part("pieza_id") RequestBody piezaId,
            @Part("empresa") RequestBody empresa,
            @Header("Authorization") String authHeader
    );
}