package com.rugedit.misenvios.funciones;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.rugedit.misenvios.LoginActivity;
import com.rugedit.misenvios.services.AudioRecordingService;
import com.rugedit.misenvios.GPS.services.LocationUpdatesService;

/**
 * Clase encargada de manejar todas las operaciones de cierre de sesión.
 */
public class close_account {

    private static final String TAG = "close_account";
    private final Activity activity;
    public close_account(Activity activity) {
        this.activity = activity;
    }
    public void logout() {
        Log.d(TAG, "Iniciando proceso de cierre de sesión...");
        stopBackgroundServices();
        redirectToLogin();
    }
    private void stopBackgroundServices() {
        Context appContext = activity.getApplicationContext();
        Log.d(TAG, "Intentando detener LocationUpdatesService...");
        Intent locationServiceIntent = new Intent(appContext, LocationUpdatesService.class);
        appContext.stopService(locationServiceIntent);
        if (AudioRecordingService.isRunning()) {
            Log.d(TAG, "Intentando detener AudioRecordingService...");
            Intent audioServiceIntent = new Intent(appContext, AudioRecordingService.class);
            appContext.stopService(audioServiceIntent);
        }
    }
    private void redirectToLogin() {
        Log.d(TAG, "Redirigiendo a LoginActivity y finalizando " + activity.getClass().getSimpleName());
        Intent n_intent = new Intent(activity, LoginActivity.class);
        n_intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(n_intent);
        activity.finish();
    }
}
