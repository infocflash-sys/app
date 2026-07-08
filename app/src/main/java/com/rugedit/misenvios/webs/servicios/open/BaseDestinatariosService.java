package com.rugedit.misenvios.webs.servicios.open;

import com.rugedit.misenvios.webs.requests.BaseDestinatariosRequest;
import com.rugedit.misenvios.webs.Responses.BaseDestinatariosResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;
public interface BaseDestinatariosService {
    //@Headers({ "Content-Type: application/json;charset=UTF-8"})
    @POST("flameandroidopen13/destinatarios/get.php")//BaseDestinatarios
    Call<List<BaseDestinatariosResponse>> getBaseDestinatarios(@Body BaseDestinatariosRequest basedestinatariosRequest);
}
