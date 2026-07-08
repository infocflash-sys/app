package com.rugedit.misenvios.webs.servicios.spp;

import com.rugedit.misenvios.webs.Responses.EstadoDePiezaResponse;
import com.rugedit.misenvios.webs.requests.EstadoDePiezaRequest;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.POST;

public interface EstadosDePiezasService {//@Headers({ "Content-Type: application/json;charset=UTF-8"})
    @POST("flameandroid13/estados/set.php")
    Call<List<EstadoDePiezaResponse>> saveEstados(@Body List<EstadoDePiezaRequest> estadoDePiezaRequest, @Header("Authorization") String authHeader);
}
