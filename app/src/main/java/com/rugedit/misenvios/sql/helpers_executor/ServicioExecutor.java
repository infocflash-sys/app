package com.rugedit.misenvios.sql.helpers_executor;

import android.app.Activity;
import android.content.Context;
import android.util.Log;

import java.lang.ref.WeakReference;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ServicioExecutor {

    private final ExecutorService executor = Executors.newFixedThreadPool(2);
    private final Context context;
    private final WeakReference<Activity> activityRef; // puede ser null

    public ServicioExecutor(Context context) {
        this.context = context.getApplicationContext();
        this.activityRef = null;
    }

    public ServicioExecutor(Context context, Activity activity) {
        this.context = context.getApplicationContext();
        this.activityRef = new WeakReference<>(activity);
    }

    public <T> void ejecutar(String nombreTarea, Callable<T> tarea, ResultadoCallback<T> callback) {
        executor.execute(() -> {
            try {
                T resultado = tarea.call();
                if (activityRef != null) {
                    Activity activity = activityRef.get();
                    if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
                        Log.w("ServicioExecutor", "Tarea '" + nombreTarea + "' descartada: actividad destruida");
                        return;
                    }
                }
                callback.onResultado(resultado);
            } catch (Exception e) {
                if (activityRef != null) {
                    Activity activity = activityRef.get();
                    if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
                        Log.w("ServicioExecutor", "Error en '" + nombreTarea + "' descartado: actividad destruida");
                        return;
                    }
                }
                callback.onError(e);
            }
        });
    }

    public void cerrar() {
        executor.shutdown();
    }

    public interface ResultadoCallback<T> {
        void onResultado(T resultado);
        void onError(Exception e);
    }
}
