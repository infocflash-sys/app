package com.rugedit.misenvios.webs.run;

import android.content.Context;
import android.util.Log;

import androidx.annotation.Nullable;

import com.rugedit.misenvios.webs.Apiclient;
import com.rugedit.misenvios.webs.Responses.CheckFirmaResponse;
import com.rugedit.misenvios.webs.callbacks.CheckFirmaCallback;
import com.rugedit.misenvios.webs.requests.CheckFirmaRequest;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class run_check_firma {
    private static final String TAG = "run_check_firma";

    public static void checkFirma(Context context, CheckFirmaRequest request, String auth, @Nullable CheckFirmaCallback callback) {
        try {
            Call<CheckFirmaResponse> call = Apiclient.getCheckFirmaService().checkFirma(request, auth);
            call.enqueue(new Callback<CheckFirmaResponse>() {
                @Override
                public void onResponse(Call<CheckFirmaResponse> call, Response<CheckFirmaResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        CheckFirmaResponse m_response = response.body();
                        if (callback != null) {
                            callback.onSuccess(m_response);
                        }
                    } else {
                        String errorBody = "";
                        try {
                            if (response.errorBody() != null) {
                                errorBody = response.errorBody().string();
                            }
                        } catch (Exception e) { }
                        Log.e(TAG, "Error en respuesta: codigo=" + response.code() + " body=" + errorBody);
                        if (callback != null) {
                            callback.onError(new Exception("Respuesta no exitosa: " + response.code() + " - " + errorBody));
                        }
                    }
                }

                @Override
                public void onFailure(Call<CheckFirmaResponse> call, Throwable t) {
                    Log.e(TAG, "Error de conexión al verificar firma", t);
                    if (callback != null) {
                        callback.onError(t);
                    } else {
                        Log.w(TAG, "Error silencioso", t);
                    }
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "Excepción al llamar checkFirma", e);
            if (callback != null) {
                callback.onError(e);
            }
        }
    }
}