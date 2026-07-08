// C:/Users/corre/AndroidStudioProjects/misenvios 2/app/src/main/java/com/rugedit/misenvios/GPS/services/GpsStatusReceiver.java

package com.rugedit.misenvios.GPS.services;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.location.LocationManager;
import android.util.Log;

public class GpsStatusReceiver extends BroadcastReceiver {

    private static final String TAG = "GpsStatusReceiver";
    private GpsStatusListener mListener;

    public GpsStatusReceiver(GpsStatusListener listener) {
        this.mListener = listener;
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        // Asegurarse de que la acción es la correcta
        if (intent.getAction() != null && intent.getAction().equals(LocationManager.PROVIDERS_CHANGED_ACTION)) {
            LocationManager locationManager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
            if (locationManager != null) {
                boolean isGpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
                boolean isNetworkEnabled = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER);

                Log.d(TAG, "Cambio en el estado de los proveedores de ubicación. GPS: " + isGpsEnabled + ", Red: " + isNetworkEnabled);

                // Si ambos están desactivados, no podemos obtener ubicación.
                if (!isGpsEnabled && !isNetworkEnabled) {
                    if (mListener != null) {
                        mListener.onGpsStatusChanged(false);
                    }
                } else {
                    if (mListener != null) {
                        mListener.onGpsStatusChanged(true);
                    }
                }
            }
        }
    }

    // Interfaz para comunicar el estado de vuelta al servicio
    public interface GpsStatusListener {
        void onGpsStatusChanged(boolean isEnabled);
    }
}
