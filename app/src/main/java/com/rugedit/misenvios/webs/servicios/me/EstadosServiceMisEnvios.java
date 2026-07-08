//
package com.rugedit.misenvios.webs.servicios.me;

import com.rugedit.misenvios.webs.requests.EstadosRequest;
import com.rugedit.misenvios.webs.Responses.EstadosResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.POST;

public interface EstadosServiceMisEnvios {//@Headers({ "Content-Type: application/json;charset=UTF-8"})
    @POST("flameandroidmisenvios/Estados/AjaxSet.php")
    Call<List<EstadosResponse>> saveEstados(@Body List<EstadosRequest> estadosRequest, @Header("Authorization") String authHeader);
}
