package com.rugedit.misenvios.webs.run;

import android.content.Context;
import android.util.Log;

import androidx.annotation.Nullable;

import com.rugedit.misenvios.sql.consultas_interpretes.Core_de_gps;

import com.rugedit.misenvios.webs.Apiclient;
import com.rugedit.misenvios.webs.Responses.GPSResponse;
import com.rugedit.misenvios.webs.callbacks.GPSCallback;
import com.rugedit.misenvios.webs.requests.GPSRequest;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class run_GPS {
    private static final String TAG = "run_GPS";
    static Core_de_gps core_de_gps;
    static Context context;

    public static void setApkGPS(Context mcontext, List<GPSRequest> request, String auth, @Nullable GPSCallback callback) {
        context = mcontext;
        try {
            Call<List<GPSResponse>> call = Apiclient.getGPSService().saveGPS(request,auth);
            call.enqueue(new Callback<List<GPSResponse>>() {
                @Override
                public void onResponse(Call<List<GPSResponse>> call, Response<List<GPSResponse>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        List<GPSResponse> m_response = response.body();
                        if (callback != null) {
                            callback.onSuccess(m_response);
                        } else {
                            // Modo silencioso: guardar directamente
                            guardarEnBaseDeDatos(m_response);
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
                public void onFailure(Call<List<GPSResponse>> call, Throwable t) {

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
    private static void guardarEnBaseDeDatos(List<GPSResponse> response) {

        JSONObject json_row = new JSONObject();
        JSONArray json_rows = new JSONArray();
        /*
        for (BaseEstadosResponse estado : estados) {
            try {
                json_row = Estados.create(estado.get_estado_id(),estado.get_estado_nombre(), estado.get_estado_requiere_foto(), estado.get_empresa_id());
                json_rows.put(json_row);
            } catch (JSONException e) {
                throw new RuntimeException(e);
            }
        }
        consulta_de_estados.delete_estados( context);
        consulta_de_estados.insert_estados(json_rows, context);
        */
    }

}
