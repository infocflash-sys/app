package com.rugedit.misenvios.webs.servicios.spp;
import com.rugedit.misenvios.webs.requests.GPSRequest;
import com.rugedit.misenvios.webs.Responses.GPSResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.POST;

public interface GPSService {
    //@Headers({ "Content-Type: application/json;charset=UTF-8"})
    @POST("flameandroid13/gps/set.php")
    Call<List<GPSResponse>> saveGPS(@Body List<GPSRequest> gpsRequest, @Header("Authorization") String authHeader);
}
