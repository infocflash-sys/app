package com.rugedit.misenvios.sql.consultas_interpretes;

import android.content.Context;

import com.rugedit.misenvios.funciones.FuncionesGlobales;
import com.rugedit.misenvios.funciones.Log;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_gestiones;
import com.rugedit.misenvios.sql.helpers_executor.ServicioExecutor;

import org.json.JSONArray;

public class Core_de_gestiones {
    private final Context context;
    private final ServicioExecutor executor;
    private final String TAG = "Caro_de_gestiones";
    FuncionesGlobales funciones;

    public Core_de_gestiones(Context context) {
        this.context = context.getApplicationContext(); // evita fugas
        this.executor = new ServicioExecutor(this.context);
        this.funciones = new FuncionesGlobales(context, null);
    }
    public void cerrar() {
        executor.cerrar();
    }

    public void buscar_gestiones_completadas(ServicioExecutor.ResultadoCallback<JSONArray> callback) {
        executor.ejecutar("Consulta gestiones_completadas", () -> {
            return consulta_de_gestiones.select_gestiones_completadas(context);
        }, new ServicioExecutor.ResultadoCallback<JSONArray>() {
            @Override
            public void onResultado(JSONArray gestiones) {
                String Sgestiones = String.valueOf(funciones.lastJSONObject(gestiones, TAG));
                Log.d(TAG, "gestiones encontrada: " + Sgestiones);
                callback.onResultado(gestiones); // delega el resultado
            }
            @Override
            public void onError(Exception e) {
                Log.e(TAG, "Error en buscar gestiones");
                callback.onError(e); // delega el error
            }
        });

    }
    public void borrar_gestiones(ServicioExecutor.ResultadoCallback<Boolean> callback) {
        /*
        executor.ejecutar("Consulta borrar estados", () -> {
            return consulta_de_estados.delete_estados( context);
        }, new ServicioExecutor.ResultadoCallback<Boolean>() {
            @Override
            public void onResultado(Boolean resultado) {

            }
            @Override
            public void onError(Exception e) {
                Log.e(TAG, "Error en guardar_estados");
                callback.onError(e); // delega el error
            }
        });
        */
    }






}
