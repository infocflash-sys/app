package com.rugedit.misenvios.webs.run;

import android.content.Context;
import android.util.Log;

import androidx.annotation.Nullable;

import com.rugedit.misenvios.sql.consultas_interpretes.Core_de_piezas;
import com.rugedit.misenvios.webs.Apiclient;
import com.rugedit.misenvios.webs.Responses.EstadoDePiezaResponse;
import com.rugedit.misenvios.webs.callbacks.EstadoDePiezaCallback;
import com.rugedit.misenvios.webs.requests.EstadoDePiezaRequest;

import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
public class run_estado_de_pieza {
    private static final String TAG = "run_estado_de_pieza";
    static Core_de_piezas core_de_estado_de_pieza;
    static Context context;
    public static void setApkEstadoDePiezas(Context mcontext, List<EstadoDePiezaRequest> request, String auth, @Nullable EstadoDePiezaCallback callback) {
        context = mcontext;
        try {
            Call<List<EstadoDePiezaResponse>> call = Apiclient.getEstadosDePiezasService().saveEstados(request,auth);
            call.enqueue(new Callback<List<EstadoDePiezaResponse>>() {
                @Override
                public void onResponse(Call<List<EstadoDePiezaResponse>> call, Response<List<EstadoDePiezaResponse>> response) {
                    List<EstadoDePiezaResponse> m_response = response.body();
                    if (callback != null) {
                        //guardarEnBaseDeDatos(m_response, request);
                        callback.onSuccess(m_response);
                    } else {
                        // Modo silencioso: guardar directamente
                        //guardarEnBaseDeDatos(m_response, request);
                    }
                }

                @Override
                public void onFailure(Call<List<EstadoDePiezaResponse>> call, Throwable t) {
                    if (callback != null) {
                        callback.onError(new Exception("Respuesta no exitosa"));
                    } else {
                        // Modo silencioso: loggear o ignorar
                        Log.w(TAG, "Respuesta no exitosa sin callback");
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
