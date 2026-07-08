package com.rugedit.misenvios.webs.servicios;

import android.content.Context;
import android.util.Log;

import com.rugedit.misenvios.funciones.FuncionesGlobales;
import com.rugedit.misenvios.sql.Json.Piezas_estados_negados;
import com.rugedit.misenvios.sql.consultas_interpretes.Core_de_estado_de_pieza;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_estados_de_pieza;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_firmas_pendientes;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_piezas;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_piezas_estados_negados;

import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_ultima_coneccion_novedad;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_usuarios;
import com.rugedit.misenvios.sql.helpers_executor.ServicioExecutor;
import com.rugedit.misenvios.webs.Responses.EstadoDePiezaResponse;
import com.rugedit.misenvios.webs.callbacks.EstadoDePiezaCallback;
import com.rugedit.misenvios.webs.requests.BaseEstadosRequest;
import com.rugedit.misenvios.webs.requests.EstadoDePiezaRequest;
import com.rugedit.misenvios.webs.run.run_estado_de_pieza;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class EnviarTodosLosEstadosPendientes {
    public interface OnCompletionListener {
        void onComplete();
    }
    String TAG = "EnviarTodosLosEstadosPendientes:";
    FuncionesGlobales funciones;
    Core_de_estado_de_pieza core_de_estado_de_pieza;
    public void run(int data_empresa, Context context, EnviarTodosLosEstadosPendientes.OnCompletionListener completionListener){
        funciones = new FuncionesGlobales(context, null);
        core_de_estado_de_pieza = new Core_de_estado_de_pieza(context);
        buscar_estados_de_piezas(data_empresa, context, completionListener);
    }

    public void buscar_estados_de_piezas(int data_empresa, Context context, EnviarTodosLosEstadosPendientes.OnCompletionListener completionListener){
        core_de_estado_de_pieza.buscar_estados_de_piezas(data_empresa, new ServicioExecutor.ResultadoCallback<JSONArray>() {
            @Override
            public void onResultado(JSONArray resultado) {
                int respuesta = generar_request(data_empresa, resultado, context, completionListener);
                if(respuesta==1){
                    if (completionListener != null) {
                        completionListener.onComplete();
                    }
                }
            }

            @Override
            public void onError(Exception e) {
                Log.e(TAG, "Error en guardar_estado_de_pieza", e);
                if (completionListener != null) {
                    completionListener.onComplete();
                }
            }
        });
    }

    public int generar_request(int data_empresa, JSONArray resultado, Context context, EnviarTodosLosEstadosPendientes.OnCompletionListener completionListener){
        JSONObject user = funciones.lastJSONObject(consulta_de_usuarios.select_usuarios(data_empresa, context), TAG);
        String api_token = "";
        if (user.length() > 0) {
            try {
                api_token = user.getString("api_token");
            } catch (JSONException e) {
                Log.e(TAG, "Error al intentar obtener usuario. ir a login.", e);
            }
        } else {
            Log.e(TAG, "Usuario no encontrado ir a login.");
        }
        List<EstadoDePiezaRequest> listaDeEstados = new ArrayList<EstadoDePiezaRequest>();

        if (resultado == null || resultado.length() == 0) {
            Log.d(TAG, "No se encontraron estados pendientes para enviar.");
            return 1;
        } else {
            Log.d(TAG, "Procesando " + resultado.length() + " estados pendientes.");
        }

        try {
            // 2. Iterar sobre cada elemento del JSONArray de resultados.
            for (int i = 0; i < resultado.length(); i++) {

                // 3. ¡MUY IMPORTANTE! Crear un NUEVO objeto en CADA iteración.
                EstadoDePiezaRequest estadoDePiezaRequest = new EstadoDePiezaRequest();

                // 4. Obtener el JSONObject actual para no repetir llamadas.
                JSONObject estadoJson = resultado.getJSONObject(i);

                // 5. Rellenar el nuevo objeto con los datos del JSON.
                estadoDePiezaRequest.setEmpresa_id(estadoJson.getInt("empresa_id"));
                estadoDePiezaRequest.setCartero_id(estadoJson.getInt("cartero_id"));
                estadoDePiezaRequest.setRecorrido_id(estadoJson.getInt("recorrido_id"));
                estadoDePiezaRequest.setPieza_id(estadoJson.getInt("pieza_id"));
                estadoDePiezaRequest.setEstado_id(estadoJson.getInt("estado_id"));
                estadoDePiezaRequest.setFoto(estadoJson.getString("foto"));
                estadoDePiezaRequest.setVinculo(estadoJson.getString("vinculo"));
                estadoDePiezaRequest.setDni(estadoJson.getString("dni"));
                estadoDePiezaRequest.setRecibio(estadoJson.getString("recibio"));
                estadoDePiezaRequest.setLatitude(estadoJson.getDouble("latitude"));
                estadoDePiezaRequest.setLongitude(estadoJson.getDouble("longitude"));
                estadoDePiezaRequest.setAltitude(estadoJson.getDouble("altitude"));
                estadoDePiezaRequest.setSpeed(estadoJson.getDouble("speed"));
                estadoDePiezaRequest.setAccuracy(estadoJson.getDouble("accuracy"));
                estadoDePiezaRequest.setTime(estadoJson.getDouble("time"));
                estadoDePiezaRequest.setProvider("");

                // Inicializar firma como string vacío (como foto)
                estadoDePiezaRequest.setFirma("");

                // Buscar si hay firma pendiente para esta pieza
                int piezaId = estadoJson.getInt("pieza_id");
                try {
                    JSONArray firmasPendientes = consulta_de_firmas_pendientes.select_firmas_pendientes(estadoJson.getInt("empresa_id"), context);
                    for (int f = 0; f < firmasPendientes.length(); f++) {
                        JSONObject firmaObj = firmasPendientes.getJSONObject(f);
                        if (firmaObj.getInt("pieza_id") == piezaId) {
                            String firmaArchivo = firmaObj.getString("nombre_archivo");
                            estadoDePiezaRequest.setFirma(firmaArchivo);
                            Log.d(TAG, "Asignando firma para pieza " + piezaId + ": " + firmaArchivo);
                            break;
                        }
                    }
                } catch (Exception e) {
                    Log.w(TAG, "Error al buscar firma pendiente para pieza " + piezaId, e);
                }

                // 6. Añadir el objeto recién creado y rellenado a la lista.
                listaDeEstados.add(estadoDePiezaRequest);
            }
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
        // 7. Ahora tienes una lista completa. ¿Qué hacer con ella?
        // Debes enviarla al servidor. Supongo que tu clase 'run_estado_de_pieza'
        // tiene un método para enviar la lista completa.
        if (!listaDeEstados.isEmpty()) {
            Log.d(TAG, "Enviando " + listaDeEstados.size() + " estados al servidor.");
            enviar_estados(context, listaDeEstados, api_token, completionListener);
            return 1;
        }
        return 0;
    }
    public void enviar_estados(Context context, List<EstadoDePiezaRequest> listaDeEstados, String api_token, EnviarTodosLosEstadosPendientes.OnCompletionListener completionListener){
        run_estado_de_pieza.setApkEstadoDePiezas(context, listaDeEstados, "Bearer " + api_token, new EstadoDePiezaCallback() {
            @Override
            public void onSuccess(List<EstadoDePiezaResponse> response) {
                Log.d(TAG, "Enviado " + listaDeEstados.size() + " estados al servidor.");
                Log.d(TAG, "response " + response );
                consulta_de_ultima_coneccion_novedad.create_and_update_ultima_coneccion_novedad(context);
                eliminar_estado_pendientes(context, response);
                actualizar_piezas(context, response);
                if (completionListener != null) {
                    completionListener.onComplete();
                }
            }
            @Override
            public void onError(Throwable t) {
                Log.e(TAG, "Falló el envío de estado_de_pieza", t);
                if (completionListener != null) {
                    completionListener.onComplete();
                }
            }
        });
    }
    public void eliminar_estado_pendientes(Context context, List<EstadoDePiezaResponse> response){
        boolean falla_en_pieza = false;
        for (EstadoDePiezaResponse estadoDePiezaResponse : response) {
            int empresa_id = estadoDePiezaResponse.getEmpresa_id();
            int cartero_id = estadoDePiezaResponse.getCartero_id();
            int recorrido_id = estadoDePiezaResponse.getRecorrido_id();
            int pieza_id = estadoDePiezaResponse.getPieza_id();
            int estado_id = estadoDePiezaResponse.getEstado_id();
            String mensaje = estadoDePiezaResponse.getMensaje();
            int codigo = estadoDePiezaResponse.getCodigo();
            switch (codigo){
                case -1:
                    try {
                        //guardo el detalle de la falla en la base de datos piezas_estados_negados
                        JSONArray json_rows = new JSONArray();
                        JSONObject json_row = new JSONObject();
                        json_row = Piezas_estados_negados.create(cartero_id,pieza_id,recorrido_id,0,mensaje,empresa_id);
                        json_rows.put(json_row);
                        consulta_de_piezas_estados_negados.insert_piezas_estados_negados(json_rows, context);
                    } catch (JSONException e) {
                        throw new RuntimeException(e);
                    }
                    falla_en_pieza=true;
                break;
                case 0:
                    falla_en_pieza=true;
                break;
                default:
                    consulta_de_estados_de_pieza.delete_piezas_estados_especifica(context, empresa_id, cartero_id, recorrido_id, pieza_id);
                break;
            }
        }
        //si alguna pieza falla luego de realizar el envio elimino los datos de la base.
        if (falla_en_pieza){
            consulta_de_estados_de_pieza.delete_estados_de_pieza(context);
        }
    }
    public void actualizar_piezas(Context context,List<EstadoDePiezaResponse> response){
        boolean falla_en_pieza = false;
        for (EstadoDePiezaResponse estadoDePiezaResponse : response) {
            int empresa_id = estadoDePiezaResponse.getEmpresa_id();
            int cartero_id = estadoDePiezaResponse.getCartero_id();
            int recorrido_id = estadoDePiezaResponse.getRecorrido_id();
            int pieza_id = estadoDePiezaResponse.getPieza_id();
            int estado_id = estadoDePiezaResponse.getEstado_id();
            String estado = estadoDePiezaResponse.getEstado();
            String mensaje = estadoDePiezaResponse.getMensaje();
            int codigo = estadoDePiezaResponse.getCodigo();
            if(codigo==0){
                falla_en_pieza=true;
            }else {
                consulta_de_piezas.update_piezas_estado(context, empresa_id, recorrido_id, pieza_id, estado_id, estado);
            }
            //consulta_de_estados_de_pieza.delete_piezas_estados_especifica();
        }
        //si alguna pieza falla luego de realizar el envio elimino los datos de la base.
        if (falla_en_pieza){
            //consulta_de_estados_de_pieza.delete_estados_de_pieza(context);
        }
    }


}
