package com.rugedit.misenvios.sql.consultas_interpretes;

import android.content.Context;

import com.rugedit.misenvios.funciones.FuncionesGlobales;
import com.rugedit.misenvios.funciones.Log;
import com.rugedit.misenvios.sql.helpers_executor.ServicioExecutor;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_usuarios;

import org.json.JSONArray;
import org.json.JSONObject;

public class Core_de_usuarios {
    private final Context context;
    private final ServicioExecutor executor;
    private final String TAG = "core_de_empresas";
    FuncionesGlobales funciones;
    public Core_de_usuarios(Context context) {
        this.context = context.getApplicationContext(); // evita fugas
        this.executor = new ServicioExecutor(this.context);
        this.funciones = new FuncionesGlobales(context, null);
    }
    public void cerrar() {
        executor.cerrar();
    }



    public void buscar_usuarios(int empresa_id, ServicioExecutor.ResultadoCallback<JSONArray> callback) {
        executor.ejecutar("Consulta usuarios", () -> {
            return consulta_de_usuarios.select_usuarios(empresa_id, context);
        }, new ServicioExecutor.ResultadoCallback<JSONArray>() {
            @Override
            public void onResultado(JSONArray usuarios) {
                String Susuarios = String.valueOf(funciones.lastJSONObject(usuarios, TAG));
                Log.d(TAG, "Usuarios encontrada: " + Susuarios);
                callback.onResultado(usuarios); // delega el resultado
            }
            @Override
            public void onError(Exception e) {
                Log.e(TAG, "Error en buscar_usuarios");
                callback.onError(e); // delega el error
            }
        });
    }

    public void buscar_usuario(int empresa_id, ServicioExecutor.ResultadoCallback<JSONObject> callback) {
        executor.ejecutar("Consulta usuario", () -> {
            return consulta_de_usuarios.select_usuarios(empresa_id, context);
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

}
