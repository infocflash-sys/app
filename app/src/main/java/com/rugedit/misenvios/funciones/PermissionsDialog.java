package com.rugedit.misenvios.funciones;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.provider.Settings;
import androidx.core.app.ActivityCompat;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * Clase centralizada para mostrar todos los diálogos relacionados con permisos y GPS.
 */
public class PermissionsDialog {

    private final Activity activity;

    public PermissionsDialog(Activity activity) {
        this.activity = activity;
    }

    /**
     * Muestra el diálogo de explicación para solicitar un permiso.
     * @param type "foreground" o "background".
     * @param permissionsArray Los permisos a solicitar.
     * @param onAccept La acción a ejecutar cuando el usuario acepta.
     */
    public void showPermissionExplanationDialog(String type, String[] permissionsArray, Runnable onAccept) {
        String title = "background".equals(type) ? "Permiso Adicional Requerido" : "Permisos Obligatorios";
        String message = "background".equals(type)
                ? "Para registrar correctamente tu ruta incluso cuando la app está cerrada, por favor, selecciona 'Permitir todo el tiempo' en la siguiente pantalla."
                : "Para funcionar, 'Mis Envíos' necesita acceso a tu ubicación y poder mostrar notificaciones. Ambos son obligatorios.";

        new MaterialAlertDialogBuilder(activity)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("De acuerdo", (dialog, which) -> onAccept.run())
                .setNegativeButton("Cerrar App", (dialog, which) -> activity.finish())
                .setCancelable(false)
                .show();
    }
    public void showAudioRequiredDialog(Runnable onRetry) {
        new MaterialAlertDialogBuilder(activity)
                .setTitle("Audio No Es Obligatorio")
                .setMessage("La activación del Audio No es obligatoria para continuar. Por favor, actívalo.")
                .setPositiveButton("Reintentar", (dialog, which) -> onRetry.run())
                .setCancelable(false)
                .show();
    }
    /**
     * Muestra el diálogo que guía al usuario a los ajustes de la app porque un permiso fue bloqueado.
     * @param type "foreground" o "background".
     */
    public void showSettingsDialog(String type) {
        String message = "background".equals(type)
                ? "Has denegado permanentemente el permiso de 'Ubicación en segundo plano'. Por favor, ve a 'Permisos' -> 'Ubicación' y selecciona 'Permitir todo el tiempo'."
                : "Has denegado un permiso obligatorio de forma permanente. Por favor, ve a 'Permisos' y activa los permisos necesarios para usar la app.";

        new MaterialAlertDialogBuilder(activity)
                .setTitle("Permisos Bloqueados")
                .setMessage(message)
                .setPositiveButton("Ir a Ajustes", (dialog, which) -> {
                    Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                    Uri uri = Uri.fromParts("package", activity.getPackageName(), null);
                    intent.setData(uri);
                    activity.startActivity(intent);
                })
                .setNegativeButton("Cerrar App", (dialog, which) -> activity.finish())
                .setCancelable(false)
                .show();
    }

    /**
     * Muestra el diálogo que pide al usuario activar el GPS.
     * @param onRetry La acción a ejecutar cuando el usuario quiere reintentar.
     */
    public void showGpsRequiredDialog(Runnable onRetry) {
        new MaterialAlertDialogBuilder(activity)
                .setTitle("GPS Obligatorio")
                .setMessage("La activación del GPS es obligatoria para continuar. Por favor, actívalo.")
                .setPositiveButton("Reintentar", (dialog, which) -> onRetry.run())
                .setNegativeButton("Cerrar App", (dialog, which) -> activity.finish())
                .setCancelable(false)
                .show();
    }
}
