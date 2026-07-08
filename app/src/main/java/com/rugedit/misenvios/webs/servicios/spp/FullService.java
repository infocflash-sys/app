package com.rugedit.misenvios.webs.servicios.spp;

import com.rugedit.misenvios.webs.Responses.FullResponse.R_;
import com.rugedit.misenvios.webs.requests.FullRequest;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.POST;

public interface FullService {
    @POST("flameandroid13/full/get.php")
    Call<R_> getFull(@Body FullRequest fullRequest, @Header("Authorization") String authHeader);
}
