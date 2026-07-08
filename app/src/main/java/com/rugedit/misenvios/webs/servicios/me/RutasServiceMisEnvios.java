package com.rugedit.misenvios.webs.servicios.me;

import com.rugedit.misenvios.webs.requests.RutaRequest;
import com.rugedit.misenvios.webs.Responses.RutaResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.POST;

public interface RutasServiceMisEnvios {
    //@Headers({ "Content-Type: application/json;charset=UTF-8"})
    @POST("flameandroidmisenvios/Ruta/AjaxGet.php")
    Call<List<RutaResponse>> getRutas(@Body RutaRequest rutaRequest, @Header("Authorization") String authHeader);
}



