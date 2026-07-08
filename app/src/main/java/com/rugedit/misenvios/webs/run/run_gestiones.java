package com.rugedit.misenvios.webs.run;

import android.content.Context;
import android.util.Log;

import androidx.annotation.Nullable;

import com.rugedit.misenvios.sql.consultas_interpretes.Core_de_piezas;
import com.rugedit.misenvios.webs.Apiclient;
import com.rugedit.misenvios.webs.Responses.GestionesResponse;
import com.rugedit.misenvios.webs.callbacks.GestionesCallback;
import com.rugedit.misenvios.webs.requests.GestionesRequest;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class run_gestiones {
    private static final String TAG = "run_gestiones";
    static Core_de_piezas core_de_estado_de_pieza;
    static Context context;
    public static void setApkgestiones(Context mcontext, List<GestionesRequest> request, @Nullable GestionesCallback callback) {
        context = mcontext;
        try {
            Call<List<GestionesResponse>> call = Apiclient.getGestionesService().saveGestiones(request);
            call.enqueue(new Callback<List<GestionesResponse>>() {
                @Override
                public void onResponse(Call<List<GestionesResponse>> call, Response<List<GestionesResponse>> response) {
                    List<GestionesResponse> m_response = response.body();
                    if (callback != null) {
                        //guardarEnBaseDeDatos(m_response, request);
                        callback.onSuccess(m_response);
                    } else {
                        // Modo silencioso: guardar directamente
                        //guardarEnBaseDeDatos(m_response, request);
                    }
                }

                @Override
                public void onFailure(Call<List<GestionesResponse>> call, Throwable t) {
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
