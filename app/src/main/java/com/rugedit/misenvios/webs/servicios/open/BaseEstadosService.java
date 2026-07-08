package com.rugedit.misenvios.webs.servicios.open;

import com.rugedit.misenvios.webs.requests.BaseEstadosRequest;
import com.rugedit.misenvios.webs.Responses.BaseEstadosResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface BaseEstadosService {
    //@Headers({ "Content-Type: application/json;charset=UTF-8"})
    @POST("flameandroidopen13/estados/get.php")
    Call<List<BaseEstadosResponse>> getBaseEstados(@Body BaseEstadosRequest baseestadosRequest);
}
