package com.rugedit.misenvios.webs.servicios.open;

import com.rugedit.misenvios.webs.requests.ErrorRequest;
import com.rugedit.misenvios.webs.Responses.ErrorResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface ErrorService {
    //@Headers({ "Content-Type: application/json;charset=UTF-8"})
    @POST("flameandroidopen13/error/set.php")
    Call<ErrorResponse> getError(@Body ErrorRequest ErrorRequest);
}
