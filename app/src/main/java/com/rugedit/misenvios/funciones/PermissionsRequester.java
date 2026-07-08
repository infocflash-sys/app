package com.rugedit.misenvios.funciones;

import android.app.Activity;
import android.content.Context;
import android.os.Build;
import androidx.core.app.ActivityCompat;
import java.util.ArrayList;
import java.util.jar.Manifest;

/**
 * Clase dedicada únicamente a SOLICITAR permisos. Delega la UI a PermissionsDialog.
 */
public class PermissionsRequester {

    private final Activity activity;
    private final Context context;
    private final PermissionsDialog dialogs; // Objeto para mostrar diálogos

    public static final int REQUEST_FOREGROUND_CODE = 101;
    public static final int REQUEST_BACKGROUND_CODE = 102;

    public static final int REQUEST_AUDIO_CODE = 103;
    public PermissionsRequester(Activity activity) {
        this.activity = activity;
        this.context = activity.getApplicationContext();
        this.dialogs = new PermissionsDialog(activity); // Inicializa el gestor de diálogos
    }

    public void requestForegroundPermissions() {
        ArrayList<String> perms = new ArrayList<>();
        perms.add(android.Manifest.permission.ACCESS_FINE_LOCATION);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            perms.add(android.Manifest.permission.POST_NOTIFICATIONS);
        }

        boolean showRationale = ActivityCompat.shouldShowRequestPermissionRationale(activity, android.Manifest.permission.ACCESS_FINE_LOCATION)
                | (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && ActivityCompat.shouldShowRequestPermissionRationale(activity, android.Manifest.permission.POST_NOTIFICATIONS));

        if (!showRationale && hasPermissionsBeenRequestedBefore("foreground")) {
            dialogs.showSettingsDialog("foreground");
        } else {
            dialogs.showPermissionExplanationDialog("foreground", perms.toArray(new String[0]), () -> {
                markPermissionsAsRequested("foreground");
                ActivityCompat.requestPermissions(activity, perms.toArray(new String[0]), REQUEST_FOREGROUND_CODE);
            });
        }
    }

    public void requestBackgroundPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return;

        String backgroundPerm = android.Manifest.permission.ACCESS_BACKGROUND_LOCATION;
        boolean showRationale = ActivityCompat.shouldShowRequestPermissionRationale(activity, backgroundPerm);

        if (!showRationale && hasPermissionsBeenRequestedBefore("background")) {
            dialogs.showSettingsDialog("background");
        } else {
            dialogs.showPermissionExplanationDialog("background", new String[]{backgroundPerm}, () -> {
                markPermissionsAsRequested("background");
                ActivityCompat.requestPermissions(activity, new String[]{backgroundPerm}, REQUEST_BACKGROUND_CODE);
            });
        }
    }

    // --- ¡NUEVO MÉTODO PARA SOLICITAR PERMISO DE AUDIO! ---
    public void requestAudioPermission() {
        String audioPerm = android.Manifest.permission.RECORD_AUDIO;
        String permissionType = "audio";
        boolean showRationale = ActivityCompat.shouldShowRequestPermissionRationale(activity, audioPerm);
        if (!showRationale && hasPermissionsBeenRequestedBefore(permissionType)) {
            dialogs.showSettingsDialog(permissionType);
        } else {
            /*
            dialogs.showPermissionExplanationDialog(permissionType, new String[]{audioPerm}, () -> {
                markPermissionsAsRequested(permissionType);

            });
            */
            ActivityCompat.requestPermissions(activity, new String[]{audioPerm}, REQUEST_AUDIO_CODE);
        }
    }


    // --- Métodos Auxiliares (sin cambios) ---
    private void markPermissionsAsRequested(String type) {
        context.getSharedPreferences("APP_PERMISSIONS", Context.MODE_PRIVATE)
                .edit()
                .putBoolean("has_requested_" + type, true)
                .apply();
    }

    private boolean hasPermissionsBeenRequestedBefore(String type) {
        return context.getSharedPreferences("APP_PERMISSIONS", Context.MODE_PRIVATE)
                .getBoolean("has_requested_" + type, false);
    }
}
