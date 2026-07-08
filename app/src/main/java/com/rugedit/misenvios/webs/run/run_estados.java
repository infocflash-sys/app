package com.rugedit.misenvios.webs.run;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import com.rugedit.misenvios.sql.Json.Estados;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_estados;
import com.rugedit.misenvios.webs.Apiclient;
import com.rugedit.misenvios.webs.callbacks.EstadosCallback;
import com.rugedit.misenvios.webs.requests.BaseEstadosRequest;
import com.rugedit.misenvios.webs.Responses.BaseEstadosResponse;

import com.rugedit.misenvios.sql.consultas_interpretes.Core_de_estados;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;

public class run_estados {
    private static final String TAG = "run_estados";
    static Core_de_estados core_de_estados;
    static Context context;
    public static void getApkEstados(Context mcontext, BaseEstadosRequest request, @Nullable EstadosCallback callback) {
        context = mcontext;
        try {
            Call<List<BaseEstadosResponse>> call = Apiclient.getBaseEstadosService().getBaseEstados(request);
            call.enqueue(new Callback<List<BaseEstadosResponse>>() {
                @Override
                public void onResponse(@NonNull Call<List<BaseEstadosResponse>> call, @NonNull Response<List<BaseEstadosResponse>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        List<BaseEstadosResponse> estados = response.body();
                        Log.e(TAG, "onResponse isSuccessful");
                        if (callback != null) {
                            guardarEnBaseDeDatos(estados);
                            callback.onSuccess(estados);
                        } else {
                            // Modo silencioso: guardar directamente
                            guardarEnBaseDeDatos(estados);
                        }
                    } else {
                        Log.e(TAG, "onResponse no isSuccessful");
                        if (callback != null) {
                            callback.onError(new Exception("Respuesta no exitosa"));
                        } else {
                            // Modo silencioso: loggear o ignorar
                            Log.w(TAG, "Respuesta no exitosa sin callback");
                        }
                    }
                }

                @Override
                public void onFailure(@NonNull Call<List<BaseEstadosResponse>> call, @NonNull Throwable t) {
                    Log.e(TAG, "onFailure");
                    if (callback != null) {
                        callback.onError(t);
                    } else {
                        Log.e(TAG, "Error silencioso al obtener respuesta web", t);
                    }
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "catch");
            if (callback != null) {
                callback.onError(e);
            } else {
                Log.e(TAG, "Excepción silenciosa", e);
            }
        }
    }

    private static void guardarEnBaseDeDatos(List<BaseEstadosResponse> estados) {
        JSONObject json_row = new JSONObject();
        JSONArray json_rows = new JSONArray();
        for (BaseEstadosResponse estado : estados) {
            try {
                json_row = Estados.create(estado.get_estado_id(),estado.get_estado_nombre(), estado.get_estado_requiere_foto(), estado.getEstado_requiere_destinatario(), estado.get_empresa_id());
                json_rows.put(json_row);
            } catch (JSONException e) {

                Log.e(TAG, "guardarEnBaseDeDatos catch");
                throw new RuntimeException(e);
            }
        }
        if(json_rows.length()>0){
            consulta_de_estados.delete_estados( context);
            consulta_de_estados.insert_estados(json_rows, context);
        }

        /*
        //core_de_estados = new Core_de_estados(context.getApplicationContext());
        core_de_estados.guardar_estados(new ServicioExecutor.ResultadoCallback<JSONArray>() {
            @Override
            public void onResultado(JSONArray estados) {
                Log.d(TAG, String.valueOf(estados));
            }
            @Override
            public void onError(Exception e) {
                Log.e(TAG, "Error en guardar_estados", e);
                // mostrar error
            }
        },json_rows);
        Log.i("get_api_estados", "Estados guardados en base de datos");
        */
    }

}
