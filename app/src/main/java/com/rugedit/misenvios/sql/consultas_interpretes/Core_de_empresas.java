package com.rugedit.misenvios.sql.consultas_interpretes;

import android.content.Context;

import com.rugedit.misenvios.funciones.FuncionesGlobales;
import com.rugedit.misenvios.funciones.Log;
import com.rugedit.misenvios.sql.helpers_executor.ServicioExecutor;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_empresas;

import org.json.JSONArray;
import org.json.JSONObject;

public class Core_de_empresas {
    private final Context context;
    private final ServicioExecutor executor;
    private final String TAG = "core_de_empresas";
    FuncionesGlobales funciones;
    public Core_de_empresas(Context context) {
        this.context = context.getApplicationContext(); // evita fugas
        this.executor = new ServicioExecutor(this.context);
        this.funciones = new FuncionesGlobales(context, null);
    }
    public void cerrar() {
        executor.cerrar();
    }



    public void buscar_empresas(ServicioExecutor.ResultadoCallback<JSONArray> callback) {
        executor.ejecutar("Consulta empresas", () -> {
            return consulta_de_empresas.select_empresas(context);
        }, new ServicioExecutor.ResultadoCallback<JSONArray>() {
            @Override
            public void onResultado(JSONArray empresas) {
                String LogString = String.valueOf(empresas);
                Log.d(TAG, LogString);
                callback.onResultado(empresas); // delega el resultado
            }
            @Override
            public void onError(Exception e) {
                Log.e(TAG, "Error en buscar_empresas");
                callback.onError(e); // delega el error
            }
        });
    }
    public void buscar_empresa(ServicioExecutor.ResultadoCallback<JSONObject> callback) {
        executor.ejecutar("Consulta empresa", () -> {
            return consulta_de_empresas.select_empresas(context);
        }, new ServicioExecutor.ResultadoCallback<JSONArray>() {
            @Override
            public void onResultado(JSONArray empresas) {
                JSONObject empresa = funciones.lastJSONObject(empresas, TAG);
                String LogString = String.valueOf(empresa);
                Log.d(TAG, LogString);
                callback.onResultado(empresa); // delega el resultado
            }
            @Override
            public void onError(Exception e) {
                Log.e(TAG, "Error en buscar_empresa");
                callback.onError(e); // delega el error
            }
        });
    }
}
/*
import com.rugedit.misenvios.sql.Cores.Core_de_empresas;
Core_de_empresas core_de_empresas;
core_de_empresas = new Core_de_empresas(context);
protected void buscar_empresas() {
        core_de_empresas.buscar_empresas(new ServicioExecutor.ResultadoCallback<JSONArray>() {
            @Override
            public void onResultado(JSONArray empresas) {
                Log.d(TAG, String.valueOf(empresas));
            }
            @Override
            public void onError(Exception e) {
                Log.e(TAG, "Error en buscar_empresas", e);
                // mostrar error
            }
        });
    }
    protected void buscar_empresa() {
        core_de_empresas.buscar_empresa(new ServicioExecutor.ResultadoCallback<JSONObject>() {
            @Override
            public void onResultado(JSONObject empresas) {
                Log.d(TAG, String.valueOf(empresas));
            }
            @Override
            public void onError(Exception e) {
                Log.e(TAG, "Error en buscar_empresa", e);
            }
        });
    }
*/