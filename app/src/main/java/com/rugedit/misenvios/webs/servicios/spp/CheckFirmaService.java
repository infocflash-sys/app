package com.rugedit.misenvios.webs.servicios.spp;

import com.rugedit.misenvios.webs.Responses.CheckFirmaResponse;
import com.rugedit.misenvios.webs.requests.CheckFirmaRequest;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.POST;

public interface CheckFirmaService {
    @POST("public/archivos/check.php")
    Call<CheckFirmaResponse> checkFirma(@Body CheckFirmaRequest request, @Header("Authorization") String authHeader);
}