package com.rugedit.misenvios.webs.servicios.open;

import com.rugedit.misenvios.webs.requests.VersionesRequest;
import com.rugedit.misenvios.webs.Responses.VersionesResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;
public interface VersionesService {
    //@Headers({ "Content-Type: application/json;charset=UTF-8"})
    @POST("flameandroidopen13/version/get.php")
    Call<List<VersionesResponse>> getVersion(@Body VersionesRequest versionRequest);
}
