package com.rugedit.misenvios.webs.servicios.me;

import com.rugedit.misenvios.webs.requests.UserRequest;
import com.rugedit.misenvios.webs.Responses.UserResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface UserServiceMisEnvios {
    @POST("auth/androidmisenvios")
    Call<List<UserResponse>> saveUser(@Body UserRequest userRequest);
}
