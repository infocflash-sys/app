package com.rugedit.misenvios.webs.servicios.spp;

import com.rugedit.misenvios.webs.Responses.ImagenResponse;

import java.util.List;

import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Header;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;

public interface ImageService {
    @Multipart
    @POST("flameandroid/Image/AjaxSet.php")
    Call<List<ImagenResponse>> saveImage(@Part("image\"; filename=\"myfile.jpg\" ") RequestBody file, @Header("filename") String FileURL, @Header("Authorization") String authHeader);
}
