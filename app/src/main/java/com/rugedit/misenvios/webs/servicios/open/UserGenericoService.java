package com.rugedit.misenvios.webs.servicios.open;

import com.rugedit.misenvios.webs.requests.UserRequest;
import com.rugedit.misenvios.webs.Responses.UserResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface UserGenericoService {
    @POST("auth/androidgenerico")
    Call<List<UserResponse>> saveUser(@Body UserRequest userRequest);
}
