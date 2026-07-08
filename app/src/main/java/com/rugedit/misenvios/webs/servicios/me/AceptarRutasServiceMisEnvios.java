package com.rugedit.misenvios.webs.servicios.me;

import com.rugedit.misenvios.webs.requests.ByRutaEmpresaRequest;
import com.rugedit.misenvios.webs.Responses.AceptarRutaResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.POST;

public interface AceptarRutasServiceMisEnvios {
    //@Headers({ "Content-Type: application/json;charset=UTF-8"})
    @POST("flameandroidmisenvios/Ruta/AjaxAceptar.php")
    Call<List<AceptarRutaResponse>> getAceptarRuta(@Body ByRutaEmpresaRequest byRutaEmpresaRequest, @Header("Authorization") String authHeader);


}
