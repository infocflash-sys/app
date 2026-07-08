package com.rugedit.misenvios.webs.run;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.rugedit.misenvios.sql.consultas_interpretes.Core_de_destinatarios;
import com.rugedit.misenvios.sql.Json.Destinatarios;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_destinatarios;
import com.rugedit.misenvios.webs.Apiclient;
import com.rugedit.misenvios.webs.callbacks.DestinatariosCallback;
import com.rugedit.misenvios.webs.requests.BaseDestinatariosRequest;
import com.rugedit.misenvios.webs.Responses.BaseDestinatariosResponse;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class run_destinatarios {
    private static final String TAG = "run_destinatarios";
    static Core_de_destinatarios core_de_destinatarios;
    static Context context;
    public static void getApkDestinatarios(Context mcontext, BaseDestinatariosRequest request, @Nullable DestinatariosCallback callback) {
        context = mcontext;
        try {
            Call<List<BaseDestinatariosResponse>> call = Apiclient.getBaseDestinatariosService().getBaseDestinatarios(request);
            call.enqueue(new Callback<List<BaseDestinatariosResponse>>() {
                @Override
                public void onResponse(@NonNull Call<List<BaseDestinatariosResponse>> call, @NonNull Response<List<BaseDestinatariosResponse>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        List<BaseDestinatariosResponse> destinatarios = response.body();

                        if (callback != null) {
                            guardarEnBaseDeDatos(destinatarios);
                            callback.onSuccess(destinatarios);
                        } else {
                            // Modo silencioso: guardar directamente
                            guardarEnBaseDeDatos(destinatarios);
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
                public void onFailure(Call<List<BaseDestinatariosResponse>> call, Throwable t) {
                    if (callback != null) {
                        callback.onError(t);
                    } else {
                        Log.e(TAG, "Error silencioso al obtener estados", t);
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

    private static void guardarEnBaseDeDatos(List<BaseDestinatariosResponse> destinatarios) {
        JSONObject json_row = new JSONObject();
        JSONArray json_rows = new JSONArray();
        for (BaseDestinatariosResponse destinatario : destinatarios) {
            try {
                json_row = Destinatarios.create(destinatario.get_destinatario_id(), destinatario.get_nombre(), destinatario.get_empresa_id());
                json_rows.put(json_row);
            } catch (JSONException e) {
                throw new RuntimeException(e);
            }
        }

        if(json_rows.length()>0){
            consulta_de_destinatarios.delete_destinatarios( context);
            consulta_de_destinatarios.insert_destinatarios(json_rows, context);
        }
    }




}
