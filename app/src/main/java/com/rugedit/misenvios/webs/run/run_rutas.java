package com.rugedit.misenvios.webs.run;

import android.content.Context;
import android.util.Log;

import androidx.annotation.Nullable;

import com.rugedit.misenvios.sql.Json.Recorridos;
import com.rugedit.misenvios.sql.consultas_interpretes.Core_de_recorridos;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_recorridos;
import com.rugedit.misenvios.webs.Apiclient;
//import com.rugedit.misenvios.webs.Responses.RutaResponse;
import com.rugedit.misenvios.webs.Responses.FullResponse.Recorrido;
import com.rugedit.misenvios.webs.callbacks.RutasCallback;
import com.rugedit.misenvios.webs.requests.RutaRequest;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class run_rutas {

    private static final String TAG = "run_rutas";
    static Core_de_recorridos core_de_recorridos;
    static Context context;

    public static void getApkRutas(Context mcontext, RutaRequest request, String auth, @Nullable RutasCallback callback) {
        context = mcontext;
        try {
            Call<List<Recorrido>> call = Apiclient.getRutasService().getRutas(request,auth);
            call.enqueue(new Callback<List<Recorrido>>() {
                @Override
                public void onResponse(Call<List<Recorrido>> call, Response<List<Recorrido>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        List<Recorrido> m_response = response.body();
                        if (callback != null) {
                            guardarEnBaseDeDatos(m_response);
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
                public void onFailure(Call<List<Recorrido>> call, Throwable t) {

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
    private static void guardarEnBaseDeDatos(List<Recorrido> response) {
        List<Recorrido> recorridos = response;
        try {
            JSONObject json_row = new JSONObject();
            JSONArray json_rows = new JSONArray();
            for (Recorrido Recorrido : recorridos) {
                try {
                    json_row = Recorridos.create(Recorrido.getEmpresa_id(), Recorrido.getId(), Recorrido.getAceptada(), Recorrido.getEjecuta_hoy(), Recorrido.getPiezas_totales(), Recorrido.getPiezas_pendientes(), Recorrido.getVencimiento());
                    json_rows.put(json_row);
                    //Log.e(TAG, String.valueOf(json_row));
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
            }
            consulta_de_recorridos.delete_recorridos(context);
            JSONArray ids = consulta_de_recorridos.insert_recorridos(json_rows, context);
            //Log.w(TAG, "Rutas Guardadas " + ids);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
