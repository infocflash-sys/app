package com.rugedit.misenvios.webs.servicios.spp;

import com.rugedit.misenvios.webs.Responses.FullResponse.Recorrido;
import com.rugedit.misenvios.webs.requests.RutaRequest;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.POST;

public interface RutaService {
    //@Headers({ "Content-Type: application/json;charset=UTF-8"})
    @POST("flameandroid13/rutas/get.php")
    Call<List<Recorrido>> getRutas(@Body RutaRequest rutaRequest, @Header("Authorization") String authHeader);
}
