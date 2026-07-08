package com.rugedit.misenvios.funciones;

import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import androidx.core.content.ContextCompat;

/**
 * Una clase simple y directa dedicada únicamente a VERIFICAR el estado de los permisos.
 * No solicita permisos ni muestra diálogos.
 */
public class PermissionsChecker {
    private final Context context;
    public PermissionsChecker(Context context) {
        // Usamos el contexto de la aplicación para evitar memory leaks.
        this.context = context.getApplicationContext();
    }
    /**
     * Verifica si los permisos de PRIMER PLANO (ubicación y notificaciones) están concedidos.
     * @return true si todos los permisos de primer plano están concedidos, false en caso contrario.
     */
    public boolean hasForegroundPermissions() {
        boolean locationGranted = ContextCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        // Las notificaciones solo son necesarias a partir de Android 13 (TIRAMISU).
        boolean notificationsGranted = (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) ||
                (ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED);
        return locationGranted && notificationsGranted;
    }
    /**
     * Verifica si el permiso de SEGUNDO PLANO (ubicación de fondo) está concedido.
     * @return true si el permiso está concedido o si no es necesario para la versión de Android, false en caso contrario.
     */
    public boolean hasBackgroundPermission() {
        // El permiso de segundo plano solo es necesario a partir de Android 10 (Q).
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            return true; // No se necesita, así que se considera "concedido".
        }
        return ContextCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_BACKGROUND_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    public boolean hasRecordAudioPermission() {
        return ContextCompat.checkSelfPermission(context, android.Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED;
    }

}
