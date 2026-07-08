package com.rugedit.misenvios.sql.consultas_interpretes;

import android.content.Context;

import com.rugedit.misenvios.funciones.FuncionesGlobales;
import com.rugedit.misenvios.funciones.Log;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_destinatarios;
import com.rugedit.misenvios.sql.helpers_executor.ServicioExecutor;

import org.json.JSONArray;

public class Core_de_destinatarios {
    private final Context context;
    private final ServicioExecutor executor;
    private final String TAG = "core_de_empresas";
    FuncionesGlobales funciones;
    public Core_de_destinatarios(Context context) {
        this.context = context.getApplicationContext(); // evita fugas
        this.executor = new ServicioExecutor(this.context);
        this.funciones = new FuncionesGlobales(context, null);
    }
    public void cerrar() {
        executor.cerrar();
    }




    public void buscar_destinatarios(ServicioExecutor.ResultadoCallback<JSONArray> callback) {
        executor.ejecutar("Consulta destinatarios", () -> {
            return consulta_de_destinatarios.select_destinatarios(1, context);
        }, new ServicioExecutor.ResultadoCallback<JSONArray>() {
            @Override
            public void onResultado(JSONArray destinatarios) {
                String Sdestinatarios = String.valueOf(funciones.lastJSONObject(destinatarios, TAG));
                Log.d(TAG, "Destinatarios encontrada: " + Sdestinatarios);
                callback.onResultado(destinatarios); // delega el resultado
            }
            @Override
            public void onError(Exception e) {
                Log.e(TAG, "Error en buscar_destinatarios");
                callback.onError(e); // delega el error
            }
        });
    }

    public void guardar_destinatarios(ServicioExecutor.ResultadoCallback<JSONArray> callback,JSONArray json_rows) {
        executor.ejecutar("Consulta set destinatarios", () -> {
            return consulta_de_destinatarios.insert_destinatarios(json_rows, context);
        }, new ServicioExecutor.ResultadoCallback<JSONArray>() {
            @Override
            public void onResultado(JSONArray destinatarios) {
                //JSONObject usuario = funciones.lastJSONObject(destinatarios, TAG);
                Log.d(TAG, "destinatarios guardados: " + destinatarios);
                callback.onResultado(destinatarios); // delega el resultado
            }
            @Override
            public void onError(Exception e) {
                Log.e(TAG, "Error en guardar_destinatarios");
                callback.onError(e); // delega el error
            }
        });
    }

    public void borrar_destinatarios(ServicioExecutor.ResultadoCallback<Boolean> callback) {
        executor.ejecutar("Consulta borrar destinatarios", () -> {
            return consulta_de_destinatarios.delete_destinatarios( context);
        }, new ServicioExecutor.ResultadoCallback<Boolean>() {
            @Override
            public void onResultado(Boolean resultado) {

            }
            @Override
            public void onError(Exception e) {
                Log.e(TAG, "Error en guardar_destinatarios");
                callback.onError(e); // delega el error
            }
        });
    }


}
