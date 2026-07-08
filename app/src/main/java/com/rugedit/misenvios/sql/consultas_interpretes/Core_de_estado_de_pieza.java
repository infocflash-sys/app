package com.rugedit.misenvios.sql.consultas_interpretes;

import android.content.Context;

import com.rugedit.misenvios.funciones.FuncionesGlobales;
import com.rugedit.misenvios.funciones.Log;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_estados_de_pieza;
import com.rugedit.misenvios.sql.helpers_executor.ServicioExecutor;

import org.json.JSONArray;
import org.json.JSONObject;

public class Core_de_estado_de_pieza {
    private final Context context;
    private final ServicioExecutor executor;
    private final String TAG = "core_de_estado_de_pieza";
    FuncionesGlobales funciones;
    public Core_de_estado_de_pieza(Context context) {
        this.context = context.getApplicationContext(); // evita fugas
        this.executor = new ServicioExecutor(this.context);
        this.funciones = new FuncionesGlobales(context, null);
    }
    public void cerrar() {
        executor.cerrar();
    }

    public void guardar_estado_de_pieza(ServicioExecutor.ResultadoCallback<JSONArray> callback, JSONArray json_rows) {
        executor.ejecutar("Consulta set estados", () -> {
            return consulta_de_estados_de_pieza.insert_estados_de_pieza(json_rows, context);
        }, new ServicioExecutor.ResultadoCallback<JSONArray>() {
            @Override
            public void onResultado(JSONArray estados) {
                //JSONObject usuario = funciones.lastJSONObject(estados, TAG);
                Log.d(TAG, "guardados: " + estados);
                callback.onResultado(estados); // delega el resultado
            }
            @Override
            public void onError(Exception e) {
                Log.e(TAG, "Error en guardar_estado_de_pieza");
                callback.onError(e); // delega el error
            }
        });
    }

    public void buscar_estado_de_pieza(int empresa_id, ServicioExecutor.ResultadoCallback<JSONObject> callback) {
        executor.ejecutar("Consulta usuario", () -> {
            return consulta_de_estados_de_pieza.select_estados_de_piezas(empresa_id, context);
        }, new ServicioExecutor.ResultadoCallback<JSONArray>() {
            @Override
            public void onResultado(JSONArray usuarios) {
                JSONObject usuario = funciones.lastJSONObject(usuarios, TAG);
                Log.d(TAG, "Usuarios encontrada: " + usuario);
                callback.onResultado(usuario); // delega el resultado
            }
            @Override
            public void onError(Exception e) {
                Log.e(TAG, "Error en buscar_usuario");
                callback.onError(e); // delega el error
            }
        });
    }
    public void buscar_estados_de_piezas(int empresa_id, ServicioExecutor.ResultadoCallback<JSONArray> callback) {
        executor.ejecutar("Consulta usuario", () -> {
            return consulta_de_estados_de_pieza.select_estados_de_piezas(empresa_id, context);
        }, new ServicioExecutor.ResultadoCallback<JSONArray>() {
            @Override
            public void onResultado(JSONArray respuesta) {
                //JSONObject usuario = funciones.lastJSONObject(usuarios, TAG);
                //Log.d(TAG, "Usuarios encontrada: " + usuario);
                callback.onResultado(respuesta); // delega el resultado
            }
            @Override
            public void onError(Exception e) {
                Log.e(TAG, "Error en buscar_usuario");
                callback.onError(e); // delega el error
            }
        });
    }
}
