package com.rugedit.misenvios.webs.servicios.me;

import com.rugedit.misenvios.webs.requests.ByRutaRequest;
import com.rugedit.misenvios.webs.Responses.PiezasResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.POST;

public interface PiezasServiceMisEnvios {
    //@Headers({ "Content-Type: application/json;charset=UTF-8"})
    @POST("flameandroidmisenvios/Piezas/AjaxGet.php")
    Call<List<PiezasResponse>> getPiezas(@Body ByRutaRequest byRutaRequest, @Header("Authorization") String authHeader);
}

