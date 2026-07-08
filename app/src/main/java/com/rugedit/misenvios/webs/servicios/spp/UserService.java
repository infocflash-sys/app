package com.rugedit.misenvios.webs.servicios.spp;
import com.rugedit.misenvios.webs.requests.UserRequest;
import com.rugedit.misenvios.webs.Responses.UserResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface UserService {
    @POST("auth/android")
    Call<List<UserResponse>> saveUser(@Body UserRequest userRequest);
}
