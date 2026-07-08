package com.rugedit.misenvios.webs.servicios.open;

import com.rugedit.misenvios.webs.Responses.ErrorResponse;
import com.rugedit.misenvios.webs.Responses.GestionesResponse;
import com.rugedit.misenvios.webs.requests.ErrorRequest;
import com.rugedit.misenvios.webs.requests.GestionesRequest;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface GestionesService {

    @POST("flameandroidopen13/gestion/set.php")
    Call<List<GestionesResponse>> saveGestiones(@Body List<GestionesRequest> GestionesRequest);
}
