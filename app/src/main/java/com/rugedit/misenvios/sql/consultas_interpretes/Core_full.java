package com.rugedit.misenvios.sql.consultas_interpretes;
import android.content.Context;
import com.rugedit.misenvios.funciones.FuncionesGlobales;
import com.rugedit.misenvios.sql.helpers_executor.ServicioExecutor;

public class Core_full {
    private final Context context;
    private final ServicioExecutor executor;
    private final String TAG = "Core_full";
    FuncionesGlobales funciones;
    public Core_full(Context context) {
        this.context = context.getApplicationContext(); // evita fugas
        this.executor = new ServicioExecutor(this.context);
        this.funciones = new FuncionesGlobales(context, null);
    }
    public void cerrar() {
        executor.cerrar();
    }
}
