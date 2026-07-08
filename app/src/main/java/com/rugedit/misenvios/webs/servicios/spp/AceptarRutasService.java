package com.rugedit.misenvios.webs.servicios.spp;

import com.rugedit.misenvios.webs.requests.ByRutaEmpresaRequest;
import com.rugedit.misenvios.webs.Responses.FullResponse.Pieza;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.POST;

public interface AceptarRutasService {
    //@Headers({ "Content-Type: application/json;charset=UTF-8"})
    @POST("flameandroid13/piezas/aceptar.php")
    Call<List<Pieza>> getAceptarRuta(@Body ByRutaEmpresaRequest byRutaEmpresaRequest, @Header("Authorization") String authHeader);
}
