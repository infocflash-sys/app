package com.rugedit.misenvios.webs.run;

import android.content.Context;
import android.util.Log;

import androidx.annotation.Nullable;

import com.rugedit.misenvios.webs.Apiclient;
import com.rugedit.misenvios.webs.Responses.FirmaResponse;
import com.rugedit.misenvios.webs.callbacks.FirmaImageCallback;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class run_firma {
    private static final String TAG = "run_firma";

    public static void enviarFirma(Context context, int piezaId, int empresa, String filePath, String auth, @Nullable FirmaImageCallback callback) {
        try {
            // Preparar el archivo
            java.io.File file = new java.io.File(filePath);
            if (!file.exists()) {
                Log.e(TAG, "El archivo de firma no existe: " + filePath);
                if (callback != null) {
                    callback.onError(new Exception("Archivo no encontrado: " + filePath));
                }
                return;
            }

            RequestBody requestFile = RequestBody.create(file, MediaType.parse("image/jpeg"));
            MultipartBody.Part firmaPart = MultipartBody.Part.createFormData("firma", file.getName(), requestFile);

            RequestBody piezaIdBody = RequestBody.create(String.valueOf(piezaId), MediaType.parse("text/plain"));
            RequestBody empresaBody = RequestBody.create(String.valueOf(empresa), MediaType.parse("text/plain"));

            Log.d(TAG, "Enviando firma - pieza_id=" + piezaId + ", empresa=" + empresa + ", archivo=" + file.getName());

            Call<FirmaResponse> call = Apiclient.getFirmaImageService().saveFirma(firmaPart, piezaIdBody, empresaBody, auth);
            call.enqueue(new Callback<FirmaResponse>() {
                @Override
                public void onResponse(Call<FirmaResponse> call, Response<FirmaResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        FirmaResponse m_response = response.body();
                        Log.i(TAG, "Firma enviada OK. Codigo=" + m_response.getCodigo() + ", Mensaje=" + m_response.getMensaje());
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
                        Log.e(TAG, "Error en respuesta firma: codigo=" + response.code() + " body=" + errorBody);
                        if (callback != null) {
                            callback.onError(new Exception("Respuesta no exitosa: " + response.code() + " - " + errorBody));
                        }
                    }
                }

                @Override
                public void onFailure(Call<FirmaResponse> call, Throwable t) {
                    Log.e(TAG, "Error de conexión al enviar firma", t);
                    if (callback != null) {
                        callback.onError(t);
                    }
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "Excepción al enviar firma", e);
            if (callback != null) {
                callback.onError(e);
            }
        }
    }
}