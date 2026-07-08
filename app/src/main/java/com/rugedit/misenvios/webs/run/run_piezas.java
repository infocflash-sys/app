package com.rugedit.misenvios.webs.run;

import android.content.Context;
import android.util.Log;

import androidx.annotation.Nullable;

import com.rugedit.misenvios.sql.Json.Piezas;
import com.rugedit.misenvios.sql.Json.Recorridos;
import com.rugedit.misenvios.sql.consultas_interpretes.Core_de_piezas;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_piezas;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_recorridos;
import com.rugedit.misenvios.webs.Apiclient;
//import com.rugedit.misenvios.webs.Responses.PiezasResponse;
import com.rugedit.misenvios.webs.Responses.FullResponse.Pieza;
import com.rugedit.misenvios.webs.Responses.FullResponse.Recorrido;
import com.rugedit.misenvios.webs.callbacks.PiezasCallback;
import com.rugedit.misenvios.webs.requests.PiezasRequest;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class run_piezas {
    private static final String TAG = "run_piezas";
    static Core_de_piezas core_de_piezas;
    static Context context;
    public static void getApkPiezas(Context mcontext, PiezasRequest request, String auth, @Nullable PiezasCallback callback) {
        context = mcontext;
        try {
            Call<List<Pieza>> call = Apiclient.getPiezasService().getPiezas(request,auth);
            call.enqueue(new Callback<List<Pieza>>() {
                @Override
                public void onResponse(Call<List<Pieza>> call, Response<List<Pieza>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        List<Pieza> m_response = response.body();
                        if (callback != null) {
                            guardarEnBaseDeDatos(m_response, request);
                            callback.onSuccess(m_response);
                        } else {
                            // Modo silencioso: guardar directamente
                            guardarEnBaseDeDatos(m_response, request);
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
                public void onFailure(Call<List<Pieza>> call, Throwable t) {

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
    private static void guardarEnBaseDeDatos(List<Pieza> response, PiezasRequest request) {
        List<Pieza> piezas = response;
        try {
            JSONObject json_row = new JSONObject();
            JSONArray json_rows = new JSONArray();
            for (Pieza pieza : piezas) {
                try {
                    json_row = Piezas.create(pieza.getEmpresa_id(), pieza.getUser_id(), pieza.getRecorrido_id(), pieza.getId(), pieza.getEstado_id(), pieza.getEstado_nombre(), Double.parseDouble(pieza.getLatitud()), Double.parseDouble(pieza.getLongitud()), pieza.getDestinatario(), pieza.getDomicilio(), pieza.getCodigo_postal(), pieza.getLocalidad(), pieza.getMail_dest(), pieza.getCelular_dest(), pieza.getOrden_de_recorrido(), pieza.getOmitir_gestion(), pieza.getOmitir_orden(), pieza.getOmitir_ubicacion());
                    json_rows.put(json_row);
                    //Log.e(TAG, String.valueOf(json_row));
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
            }
            consulta_de_piezas.delete_piezas_por_recorrido_y_empresa(context, request.getRecorrido(), request.getEmpresa_id());
            JSONArray ids = consulta_de_piezas.insert_piezas(json_rows, context);
            //Log.w(TAG, "Rutas Guardadas " + ids);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        int user = request.getCartero_id();
        int recorrido = request.getRecorrido();
        int empresa = request.getEmpresa_id();
        int pendientes = 0;
        for (Pieza pieza : piezas) {
            if(pieza.getEstado_id()==2){
                pendientes++;
            }
        }
        consulta_de_recorridos.update_piezas_pendientes(request.getEmpresa_id(), recorrido, pendientes, context);

    }

}
