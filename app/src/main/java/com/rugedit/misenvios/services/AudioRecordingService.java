package com.rugedit.misenvios.services; // O la ruta que prefieras para tus servicios

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;
import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import com.rugedit.misenvios.R; // Asegúrate de tener un ícono para la notificación
import com.rugedit.misenvios.funciones.AudioClientThread;

public class AudioRecordingService extends Service {
    private static final String TAG = "AudioRecordingService";
    public static final String CHANNEL_ID = "AudioRecordingChannel";
    private AudioClientThread audioThread;
    public static volatile boolean isServiceRunning = false;

    public static boolean isRunning() {
        return isServiceRunning;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        isServiceRunning = true;
        createNotificationChannel();
        //Log.d(TAG, "Servicio de audio creado.");
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {

        // --- ¡AQUÍ ESTÁ LA SOLUCIÓN! ---
        // Comprueba si el Intent es nulo. Esto sucede si el sistema reinicia el servicio.
        if (intent == null) {
            Log.e(TAG, "El servicio se reinició con un Intent nulo. Deteniéndolo para evitar un error.");
            stopSelf(); // Detiene el servicio de forma segura.
            return START_NOT_STICKY; // Indica al sistema que no intente reiniciar el servicio de nuevo.
        }
        // ---------------------------------

        // Si llegamos aquí, el 'intent' no es nulo y podemos usarlo de forma segura.
        int idUsuario = intent.getIntExtra("ID_USUARIO", -1);
        if (idUsuario == -1) {
            Log.e(TAG, "ID de usuario no proporcionado. Deteniendo servicio.");
            stopSelf();
            return START_NOT_STICKY;
        }

        // El resto de tu lógica para iniciar el servicio en primer plano y el hilo...
        Notification notification = createNotification();
        startForeground(1, notification);

        if (audioThread != null && audioThread.isAlive()) {
            audioThread.interrupt();
        }

        audioThread = new AudioClientThread(idUsuario,this);
        audioThread.start();
        Log.d(TAG, "Servicio iniciado en primer plano y hilo de grabación comenzado para usuario: " + idUsuario);

        // START_STICKY es útil, pero ahora estamos manejando el reinicio nulo, así que es más seguro.
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        isServiceRunning = false;
        // --- Detiene el hilo y libera recursos ---
        if (audioThread != null) {
            audioThread.interrupt(); // Importante para detener el bucle while
            audioThread = null;
        }
        stopForeground(true); // Detiene el servicio en primer plano
        //Log.d(TAG, "Servicio de audio detenido y recursos liberados.");
        super.onDestroy();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null; // No usamos binding, así que devolvemos null
    }

    // --- Métodos para la notificación obligatoria ---

    private void createNotificationChannel() {
        NotificationChannel serviceChannel = new NotificationChannel(
                CHANNEL_ID,
                "Canal de Servicio de GrupoFlash",
                NotificationManager.IMPORTANCE_LOW // Baja importancia para que no haga ruido
        );
        NotificationManager manager = getSystemService(NotificationManager.class);
        manager.createNotificationChannel(serviceChannel);
    }

    private Notification createNotification() {
        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Servicio de GrupoFlash Activo")
                .setContentText("GrupoFlash en segundo plano.")
                .setSmallIcon(R.drawable.ic_check_white) // ¡IMPORTANTE! Debes tener un ícono llamado 'ic_mic' en tu carpeta drawable
                .build();
    }
}
