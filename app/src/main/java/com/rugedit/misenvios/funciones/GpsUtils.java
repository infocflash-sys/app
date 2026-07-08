// C:/Users/corre/AndroidStudioProjects/misenvios 2/app/src/main/java/com/rugedit/misenvios/funciones/GpsUtils.java

package com.rugedit.misenvios.funciones;

import android.app.Activity;
import android.util.Log;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.IntentSenderRequest;

import com.google.android.gms.common.api.ResolvableApiException;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationSettingsRequest;
import com.google.android.gms.location.LocationSettingsResponse;
import com.google.android.gms.location.Priority;
import com.google.android.gms.location.SettingsClient;
import com.google.android.gms.tasks.Task;

public class GpsUtils {

    private static final String TAG = "GpsUtils";

    // Interfaz para comunicar el resultado de vuelta a la Activity
    public interface GpsCheckListener {
        void onGpsCheckSuccess(); // Se llama si el GPS ya está activo.
        void onGpsCheckFailure(); // Se llama si el usuario no activa el GPS o hay un error.
    }

    public static void checkLocationSettings(
            Activity activity,
            ActivityResultLauncher<IntentSenderRequest> locationSettingsLauncher,
            GpsCheckListener listener
    ) {
        // 1. Crear una solicitud de ubicación para definir el nivel de precisión requerido.
        LocationRequest locationRequest = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 10000).build();

        // 2. Crear un builder de ajustes y añadir nuestra solicitud.
        LocationSettingsRequest.Builder builder = new LocationSettingsRequest.Builder()
                .addLocationRequest(locationRequest);

        // 3. Obtener el cliente de ajustes.
        SettingsClient client = LocationServices.getSettingsClient(activity);

        // 4. Verificar si los ajustes actuales del dispositivo son adecuados.
        Task<LocationSettingsResponse> task = client.checkLocationSettings(builder.build());

        task.addOnSuccessListener(activity, locationSettingsResponse -> {
            // Todos los ajustes de ubicación están satisfechos (el GPS está encendido).
            Log.i(TAG, "Los ajustes de ubicación están activos.");
            listener.onGpsCheckSuccess(); // Notificar a la Activity que puede continuar.
        });

        task.addOnFailureListener(activity, e -> {
            if (e instanceof ResolvableApiException) {
                // Los ajustes de ubicación no están satisfechos, pero podemos solucionarlo
                // mostrando al usuario un diálogo del sistema.
                try {
                    // Muestra el diálogo llamando a launch() en el ActivityResultLauncher de la Activity.
                    ResolvableApiException resolvable = (ResolvableApiException) e;
                    IntentSenderRequest intentSenderRequest = new IntentSenderRequest.Builder(resolvable.getResolution()).build();
                    locationSettingsLauncher.launch(intentSenderRequest);
                    Log.i(TAG, "Mostrando diálogo para activar ajustes de ubicación.");
                } catch (Exception sendEx) {
                    // Ignorar el error si no se puede mostrar el diálogo.
                    Log.e(TAG, "Error al intentar mostrar el diálogo de ajustes de ubicación.", sendEx);
                    listener.onGpsCheckFailure(); // Notificar fallo si el diálogo no se puede mostrar.
                }
            } else {
                // El problema no se puede resolver (p. ej., no hay hardware de ubicación).
                Log.e(TAG, "No se puede resolver el problema con los ajustes de ubicación.", e);
                listener.onGpsCheckFailure(); // Notificar fallo irrecuperable.
            }
        });
    }
}
