package com.rugedit.misenvios.webs.run;

import android.content.Context;
import android.util.Log;
import androidx.annotation.Nullable;

import com.rugedit.misenvios.sql.Json.Piezas;
import com.rugedit.misenvios.sql.Json.Recorridos;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_recorridos;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_piezas;
import com.rugedit.misenvios.webs.Apiclient;
import com.rugedit.misenvios.webs.Responses.FullResponse.Pieza;
import com.rugedit.misenvios.webs.Responses.FullResponse.R_;
import com.rugedit.misenvios.webs.Responses.FullResponse.Recorrido;
import com.rugedit.misenvios.webs.Responses.FullResponse.Usuario;
import com.rugedit.misenvios.webs.callbacks.FullCallback;
import com.rugedit.misenvios.webs.requests.FullRequest;
import com.rugedit.misenvios.sql.consultas_interpretes.Core_full;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class run_full {
    private static final String TAG = "run_full";
    static Core_full core_full;
    static Context context;


    public static void getfull(Context mcontext, FullRequest request, String auth, @Nullable FullCallback callback) {
        context = mcontext;
        try {
            Call<R_> call = Apiclient.getFullService().getFull(request,auth);
            call.enqueue(new Callback<R_>() {
                @Override
                public void onResponse(Call<R_> call, Response<R_> response) {
                    Log.e(TAG, "onResponse");
                    if (response.isSuccessful() && response.body() != null) {
                        R_ m_response = response.body();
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
                public void onFailure(Call<R_> call, Throwable t) {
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
    private static void guardarEnBaseDeDatos(R_ response) {
        List<Recorrido> recorridos = response.getRecorridos();
        List<Pieza> piezas = response.getPiezas();
        List<Usuario> usuario = response.getUsuarios();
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

        try {
            JSONObject json_row = new JSONObject();
            JSONArray json_rows = new JSONArray();
            for (Pieza Pieza : piezas) {
                try {
                    json_row = Piezas.create(Pieza.getEmpresa_id(), Pieza.getUser_id(), Pieza.getRecorrido_id(), Pieza.getId(), Pieza.getEstado_id(), Pieza.getEstado_nombre(), Double.parseDouble(Pieza.getLatitud()), Double.parseDouble(Pieza.getLongitud()), Pieza.getDestinatario(), Pieza.getDomicilio(), Pieza.getCodigo_postal(), Pieza.getLocalidad(), Pieza.getMail_dest(), Pieza.getCelular_dest(), Pieza.getOrden_de_recorrido(), Pieza.getOmitir_gestion(), Pieza.getOmitir_orden(), Pieza.getOmitir_ubicacion());
                    json_rows.put(json_row);
                    //Log.e(TAG, String.valueOf(json_row));
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
            }
            consulta_de_piezas.delete_piezas( context);
            JSONArray ids = consulta_de_piezas.insert_piezas(json_rows, context);
            //Log.w(TAG, "Piezas Guardadas " + ids);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
