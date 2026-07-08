package com.rugedit.misenvios.sql.consultas_interpretes;

import android.content.Context;

import com.rugedit.misenvios.funciones.FuncionesGlobales;
import com.rugedit.misenvios.sql.helpers_executor.ServicioExecutor;

public class Core_de_recorrido_aceptar {
    private final Context context;
    private final ServicioExecutor executor;
    private final String TAG = "Core_de_recorrido_aceptar";
    FuncionesGlobales funciones;
    public Core_de_recorrido_aceptar(Context context) {
        this.context = context.getApplicationContext(); // evita fugas
        this.executor = new ServicioExecutor(this.context);
        this.funciones = new FuncionesGlobales(context, null);
    }
    public void cerrar() {
        executor.cerrar();
    }
}
