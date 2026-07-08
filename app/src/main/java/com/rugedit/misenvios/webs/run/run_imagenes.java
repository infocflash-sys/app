package com.rugedit.misenvios.webs.run;

import android.content.Context;
import android.util.Log;

import androidx.annotation.Nullable;

import com.rugedit.misenvios.sql.consultas_interpretes.Core_de_imagenes;
import com.rugedit.misenvios.webs.Apiclient;
import com.rugedit.misenvios.webs.Responses.ImagenResponse;
import com.rugedit.misenvios.webs.callbacks.ImagenCallback;

import java.util.List;

import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class run_imagenes {
    private static final String TAG = "run_imagenes";
    static Core_de_imagenes core_de_imagenes;
    static Context context;

    public static void enviar_imagenes(Context mcontext, List<MultipartBody.Part> parts, String auth, @Nullable ImagenCallback callback) {
        context = mcontext;
        try {
            Call<List<ImagenResponse>> call = Apiclient.getMultyImageService().saveImages(parts,auth,"1");
            call.enqueue(new Callback<List<ImagenResponse>>() {
                @Override
                public void onResponse(Call<List<ImagenResponse>> call, Response<List<ImagenResponse>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        List<ImagenResponse> m_response = response.body();
                        if (callback != null) {
                            //guardarEnBaseDeDatos(m_response, request);
                            callback.onSuccess(m_response);
                        } else {
                            // Modo silencioso: guardar directamente
                            //guardarEnBaseDeDatos(m_response, request);
                        }
                    } else {
                        if (callback != null) {
                            callback.onError(new Exception("Respuesta no exitosa"));
                        } else {
                            // Modo silencioso: loggear o ignorar
                            Log.w(TAG, "Respuesta no exitosa sin callback");
                        }
                    }
                }

                @Override
                public void onFailure(Call<List<ImagenResponse>> call, Throwable t) {
                    if (callback != null) {
                        callback.onError(t);
                    } else {
                        Log.e(TAG, "Error silencioso al obtener respuesta web", t);
                    }
                }
            });
        } catch (Exception e) {
            if (callback != null) {
                callback.onError(e);
            } else {
                Log.e(TAG, "Excepción silenciosa", e);
            }
        }
    }

}
