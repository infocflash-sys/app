package com.rugedit.misenvios.webs.run;

import android.content.Context;
import android.util.Log;

import androidx.annotation.Nullable;

import com.rugedit.misenvios.sql.Json.Estados;
import com.rugedit.misenvios.sql.consultas_interpretes.Core_de_usuarios;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_estados;
import com.rugedit.misenvios.webs.Apiclient;
import com.rugedit.misenvios.webs.Responses.BaseEstadosResponse;
import com.rugedit.misenvios.webs.Responses.UserResponse;
import com.rugedit.misenvios.webs.Responses.VersionesResponse;
import com.rugedit.misenvios.webs.callbacks.UsersCallback;
import com.rugedit.misenvios.webs.requests.UserRequest;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class run_usuarios {
    private static final String TAG = "run_usuarios";
    static Core_de_usuarios core_de_usuarios;
    static Context context;

    public static void getApkUsuarios(Context mcontext, UserRequest request, @Nullable UsersCallback callback) {
        context = mcontext;
        try {
            Call<List<UserResponse>> call = Apiclient.getUserGenericoService().saveUser(request);
            call.enqueue(new Callback<List<UserResponse>>() {
                @Override
                public void onResponse(Call<List<UserResponse>> call, Response<List<UserResponse>> response) {
                    if (response.body() != null) {
                        if (response.code() != 200) {
                            Log.e(TAG, "Codigo web: " + response.code());
                        }
                    }

                    if (response.isSuccessful() && response.body() != null) {
                        List<UserResponse> m_response = response.body();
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
                public void onFailure(Call<List<UserResponse>> call, Throwable t) {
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
    private static void guardarEnBaseDeDatos(List<UserResponse> response) {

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
