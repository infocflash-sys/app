package com.rugedit.misenvios.webs.run;

import android.content.Context;
import android.util.Log;

import androidx.annotation.Nullable;

import com.rugedit.misenvios.sql.consultas_interpretes.Core_de_versiones;
import com.rugedit.misenvios.sql.Json.Versiones;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_versiones;
import com.rugedit.misenvios.webs.Apiclient;
import com.rugedit.misenvios.webs.callbacks.VersionesCallback;
import com.rugedit.misenvios.webs.requests.VersionesRequest;
import com.rugedit.misenvios.webs.Responses.VersionesResponse;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class run_versiones {
    private static final String TAG = "run_versiones";
    static Core_de_versiones core_de_versiones;
    static Context context;
    public static void getApkVersiones(Context mcontext, VersionesRequest request, @Nullable VersionesCallback callback) {
        context = mcontext;
        try {
            Call<List<VersionesResponse>> call = Apiclient.VersionesService().getVersion(request);
            call.enqueue(new Callback<List<VersionesResponse>>() {
                @Override
                public void onResponse(Call<List<VersionesResponse>> call, Response<List<VersionesResponse>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        List<VersionesResponse> versiones = response.body();

                        if (callback != null) {
                            callback.onSuccess(versiones);
                        } else {
                            // Modo silencioso: guardar directamente
                            guardarEnBaseDeDatos(versiones);
                        }
                    } else {
                        if (callback != null) {
                            callback.onError(new Exception("Respuesta no exitosa"));
                        } else {
                            // Modo silencioso: loggear o ignorar
                            Log.w("get_api_versiones", "Respuesta no exitosa sin callback");
                        }
                    }
                }

                @Override
                public void onFailure(Call<List<VersionesResponse>> call, Throwable t) {
                    if (callback != null) {
                        callback.onError(t);
                    } else {
                        Log.e("get_api_versiones", "Error silencioso al obtener versiones", t);
                    }
                }
            });
        } catch (Exception e) {
            if (callback != null) {
                callback.onError(e);
            } else {
                Log.e("get_api_versiones", "Excepción silenciosa", e);
            }
        }
    }
    private static void guardarEnBaseDeDatos(List<VersionesResponse> versiones) {
        JSONObject json_row = new JSONObject();
        JSONArray json_rows = new JSONArray();
        for (VersionesResponse version : versiones) {
            try {
                json_row = Versiones.create(version.get_version_actual(),version.get_view_mostrar(), version.get_view_mensaje_texto(), version.get_view_mensaje_color(), version.get_boton_mostrar(), version.get_boton_mensaje(), version.get_empresas_numero(), version.get_apk());
                json_rows.put(json_row);
            } catch (JSONException e) {
                throw new RuntimeException(e);
            }
        }
        if(json_rows.length()>0) {
            consulta_de_versiones.delete_versiones(context);
            consulta_de_versiones.insert_versiones(json_rows, context);
        }
    }

}
