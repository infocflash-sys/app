package com.rugedit.misenvios.webs.servicios;

import android.content.Context;
import android.util.Log;

import com.rugedit.misenvios.funciones.FuncionesGlobales;
import com.rugedit.misenvios.sql.Json.Piezas_estados_negados;
import com.rugedit.misenvios.sql.consultas_interpretes.Core_de_estado_de_pieza;
import com.rugedit.misenvios.sql.consultas_interpretes.Core_de_gestiones;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_gestiones;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_piezas_estados_negados;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_ultima_coneccion_novedad;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_usuarios;
import com.rugedit.misenvios.sql.helpers_executor.ServicioExecutor;
import com.rugedit.misenvios.webs.Responses.EstadoDePiezaResponse;
import com.rugedit.misenvios.webs.Responses.GestionesResponse;
import com.rugedit.misenvios.webs.callbacks.GestionesCallback;
import com.rugedit.misenvios.webs.requests.GestionesRequest;
import com.rugedit.misenvios.webs.run.run_gestiones;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class EnviarTodasLasGestiones {
    public interface OnCompletionListener {
        void onComplete();
    }
    String TAG = "EnviarTodasLasGestiones:";
    FuncionesGlobales funciones;
    Core_de_gestiones core_de_gestiones;

    public void run(Context context, EnviarTodasLasGestiones.OnCompletionListener completionListener){
        funciones = new FuncionesGlobales(context, null);
        core_de_gestiones = new Core_de_gestiones(context);
        buscar_gestiones(context, completionListener);
    }

    public void buscar_gestiones(Context context, EnviarTodasLasGestiones.OnCompletionListener completionListener){
        core_de_gestiones.buscar_gestiones_completadas(new ServicioExecutor.ResultadoCallback<JSONArray>() {
            @Override
            public void onResultado(JSONArray resultado) {
                int respuesta = generar_request(resultado, context, completionListener);
                if(respuesta==1){
                    if (completionListener != null) {
                        completionListener.onComplete();
                    }
                }

            }

            @Override
            public void onError(Exception e) {
                Log.e(TAG, "Error en guardar gestiones", e);
                if (completionListener != null) {
                    completionListener.onComplete();
                }
            }
        });
    }

    public int generar_request(JSONArray resultado, Context context, EnviarTodasLasGestiones.OnCompletionListener completionListener){
        List<GestionesRequest> listaDeGestiones = new ArrayList<GestionesRequest>();
        if (resultado == null || resultado.length() == 0) {
            Log.d(TAG, "No se encontraron gestiones pendientes para enviar.");
            return 1;
        } else {
            Log.d(TAG, "Procesando " + resultado.length() + " gestiones pendientes.");
        }

        try {
            for (int i = 0; i < resultado.length(); i++) {
                GestionesRequest gestionesRequest = new GestionesRequest();
                JSONObject estadoJson = resultado.getJSONObject(i);
                gestionesRequest.setId(estadoJson.getInt("id"));
                gestionesRequest.setEmpresa_id(estadoJson.getInt("empresa_id"));
                gestionesRequest.setCartero_id(estadoJson.getInt("cartero_id"));
                gestionesRequest.setFecha_creacion(estadoJson.getString("fecha_creacion"));
                gestionesRequest.setEstado(estadoJson.getInt("estado"));
                gestionesRequest.setFecha_inicio(estadoJson.getString("fecha_inicio"));
                gestionesRequest.setFecha_fin(estadoJson.getString("fecha_fin"));
                gestionesRequest.setLatitude_inicio(estadoJson.getDouble("latitude_inicio"));
                gestionesRequest.setLongitude_inicio(estadoJson.getDouble("longitude_inicio"));
                gestionesRequest.setLatitude_fin(estadoJson.getDouble("latitude_fin"));
                gestionesRequest.setLongitude_fin(estadoJson.getDouble("longitude_fin"));
                listaDeGestiones.add(gestionesRequest);
            }
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
        // 7. Ahora tienes una lista completa. ¿Qué hacer con ella?
        // Debes enviarla al servidor. Supongo que tu clase 'run_estado_de_pieza'
        // tiene un método para enviar la lista completa.
        if (!listaDeGestiones.isEmpty()) {
            Log.d(TAG, "Enviando " + listaDeGestiones.size() + " gestiones al servidor.");
            enviar_gestiones(context, listaDeGestiones,completionListener);
            return 1;
        }
        return 0;
    }
    public void enviar_gestiones(Context context, List<GestionesRequest> listaDeGestiones,EnviarTodasLasGestiones.OnCompletionListener completionListener){
        run_gestiones.setApkgestiones(context, listaDeGestiones, new GestionesCallback() {
            @Override
            public void onSuccess(List<GestionesResponse> response) {
                Log.d(TAG, "Enviado " + listaDeGestiones.size() + " gestiones al servidor.");
                Log.d(TAG, "response " + response );
                consulta_de_ultima_coneccion_novedad.create_and_update_ultima_coneccion_novedad(context);

                actualizar_o_eliminar_gestiones_informadas(context, response);
                if (completionListener != null) {
                    completionListener.onComplete();
                }
            }
            @Override
            public void onError(Throwable t) {
                Log.e(TAG, "Falló el envío de gestiones", t);
                if (completionListener != null) {
                    completionListener.onComplete();
                }
            }
        });
    }
    public void actualizar_o_eliminar_gestiones_informadas(Context context, List<GestionesResponse> response){
        if (response == null) {
            Log.e(TAG, "La respuesta del servidor en eliminar_gestiones_informadas fue nula. No se puede procesar.");
            return; // Sal del método para evitar el NullPointerException.
        }
        boolean falla_en_gestion = false;
        for (GestionesResponse gestionesResponse : response) {
            String mensaje = gestionesResponse.getMensaje();
            int codigo = gestionesResponse.getCodigo();
            switch (codigo){
                case -1:
                    falla_en_gestion=true;
                    break;
                case 0:
                    falla_en_gestion=true;
                    break;
                default:
                    if(gestionesResponse.getEstado()==1){
                        consulta_de_gestiones.update_estado_gestiones(mensaje, 2, context);
                    }else{
                        consulta_de_gestiones.delete_gestiones_por_id(context, mensaje);
                    }

                    break;
            }

        }
        if (falla_en_gestion){
            consulta_de_gestiones.delete_gestiones(context);
        }
        //delete_gestiones_por_fecha
    }
}
