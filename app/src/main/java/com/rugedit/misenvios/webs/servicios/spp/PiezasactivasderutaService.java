package com.rugedit.misenvios.webs.servicios.spp;

import com.rugedit.misenvios.webs.requests.ByRutaRequest;
import com.rugedit.misenvios.webs.Responses.PiezasactivasResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.POST;

public interface PiezasactivasderutaService {
    //@Headers({ "Content-Type: application/json;charset=UTF-8"})
    @POST("flameandroid/Piezas/AjaxGetpiezasderutaParaGPS.php")
    Call<List<PiezasactivasResponse>> getRutas(@Body ByRutaRequest byRutaRequest, @Header("Authorization") String authHeader);
}
