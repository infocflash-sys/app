package com.rugedit.misenvios.webs.servicios.spp;

import com.rugedit.misenvios.webs.Responses.PiezasResponse;
import com.rugedit.misenvios.webs.requests.PiezasRequest;
import com.rugedit.misenvios.webs.Responses.FullResponse.Pieza;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.POST;

public interface PiezasService {
    //@Headers({ "Content-Type: application/json;charset=UTF-8"})
    @POST("flameandroid13/piezas/get.php")
    Call<List<Pieza>> getPiezas(@Body PiezasRequest Request, @Header("Authorization") String authHeader);
}
