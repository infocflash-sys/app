package com.rugedit.misenvios.funciones;

import android.Manifest;
import android.content.Context;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.util.Log;

import androidx.annotation.RequiresPermission;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.Socket;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedList;

public class AudioClientThread extends Thread {
    private static final String TAG = "AudioClientThread";
    private String serverHost = "intranetflash.com";
    private int serverPort = 5002;
    private int idUsuario;
    private Context context;
    private static final long RECORDING_CHUNK_DURATION_MS = 60 * 1000;
    private static final long ACTION_DELAY_MS = 5 * 1000;
    private static final double AMPLITUDE_THRESHOLD = 100.0;

    public AudioClientThread(int idUsuario, Context context) {
        this.idUsuario = idUsuario;
        this.context = context.getApplicationContext();
    }
    @RequiresPermission(Manifest.permission.RECORD_AUDIO)
    @Override
    public void run() {
        // --- 1. CONFIGURACIÓN INICIAL DEL GRABADOR ---
        int sampleRate = 16000;
        int channelConfig = AudioFormat.CHANNEL_IN_MONO;
        int audioFormat = AudioFormat.ENCODING_PCM_16BIT;
        int bufferSize = AudioRecord.getMinBufferSize(sampleRate, channelConfig, audioFormat);

        AudioRecord recorder = new AudioRecord(MediaRecorder.AudioSource.MIC,
                sampleRate, channelConfig, audioFormat, bufferSize);
        byte[] buffer = new byte[bufferSize];

        try {
            recorder.startRecording();
            Log.d(TAG, "Grabación iniciada. Entrando en modo 'Store and Forward'.");

            // --- 2. BUCLE PRINCIPAL DE LÓGICA ---
            while (!Thread.interrupted()) {
                // --- TAREA A: GRABAR SIEMPRE UN FRAGMENTO DE AUDIO ---
                guardarAudioLocalmente(recorder, buffer);

                // --- TAREA B: INTENTAR ENVIAR ARCHIVOS SI HAY WIFI ---
                if (FuncionesGlobales.isWifiConnected(context)) {
                    enviarArchivosGuardados(buffer);
                }

                // Pausa breve para evitar un bucle infinito y rápido
                try {
                    Thread.sleep(ACTION_DELAY_MS);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt(); // Restablece el estado de interrupción para salir del bucle
                }
            }
        } finally {
            // --- 3. LIMPIEZA FINAL ---
            Log.d(TAG, "El hilo ha sido interrumpido. Deteniendo grabación y liberando recursos.");
            if (recorder.getRecordingState() == AudioRecord.RECORDSTATE_RECORDING) {
                recorder.stop();
            }
            recorder.release();
            Log.d(TAG, "Recursos del grabador liberados. Hilo terminado.");
        }
    }

    /**
     * Graba audio del micrófono. Solo los fragmentos de sonido que superan un umbral de
     * volumen se guardan en el archivo.
     */
    private void guardarAudioLocalmente(AudioRecord recorder, byte[] buffer) {
        // --- VERIFICACIÓN DE ESPACIO ---
        if (!isEnoughSpaceAvailable()) {
            Log.e(TAG, "No hay suficiente espacio para guardar. Se omitirá la grabación.");
            // ... (código de espera y retorno igual que antes)
            return;
        }

        // --- PREPARACIÓN DEL ARCHIVO Y VARIABLES ---
        File audioFile = createAudioFile();
        if (audioFile == null) {
            Log.e(TAG, "No se pudo crear el archivo de audio para grabar.");
            return;
        }

        Log.d(TAG, "Iniciando nuevo archivo de grabación: " + audioFile.getName());
        long bytesWritten = 0;

        // --- CONFIGURACIÓN DEL BUFFER DE PRE-GRABACIÓN (PRE-ROLL) ---
        // Calcula cuántos buffers de 'recorder' caben en ~1 segundo.
        // Tasa de bytes por segundo = sampleRate * 2 (por 16-bit)
        int preRollBufferSize = (16000 * 2) / buffer.length; // Aprox. número de fragmentos en 1 seg.
        LinkedList<byte[]> preRollBuffer = new LinkedList<>();

        // --- CONFIGURACIÓN DEL PERIODO DE GRACIA (POST-ROLL) ---
        // Tiempo en ms para seguir grabando después de que el sonido caiga por debajo del umbral.
        long postRollGracePeriodMs = 1000; // 1 segundo
        long timeOfLastLoudSound = 0;

        // --- BUCLE DE GRABACIÓN Y FILTRADO AVANZADO ---
        try (FileOutputStream fos = new FileOutputStream(audioFile)) {
            long startTime = System.currentTimeMillis();
            while (System.currentTimeMillis() - startTime < RECORDING_CHUNK_DURATION_MS && !Thread.interrupted()) {
                int read = recorder.read(buffer, 0, buffer.length);
                if (read > 0) {
                    byte[] currentBuffer = Arrays.copyOf(buffer, read); // Crea una copia para el buffer

                    // --- CÁLCULO DE AMPLITUD ---
                    double maxAmplitude = 0;
                    for (int i = 0; i < read; i += 2) {
                        short sample = (short) ((currentBuffer[i + 1] << 8) | (currentBuffer[i] & 0xFF));
                        if (Math.abs(sample) > maxAmplitude) {
                            maxAmplitude = Math.abs(sample);
                        }
                    }

                    boolean isLoud = maxAmplitude > AMPLITUDE_THRESHOLD;
                    boolean isWithinGracePeriod = System.currentTimeMillis() - timeOfLastLoudSound < postRollGracePeriodMs;

                    // --- DECISIÓN DE ESCRITURA CON LÓGICA PRE/POST-ROLL ---
                    if (isLoud || isWithinGracePeriod) {

                        // 1. Si hay sonido fuerte, vaciar el buffer de pre-grabación (si no está vacío)
                        if (!preRollBuffer.isEmpty()) {
                            Log.d(TAG, "Sonido detectado. Vaciando buffer de pre-grabación (" + preRollBuffer.size() + " fragmentos).");
                            for (byte[] preBuffer : preRollBuffer) {
                                fos.write(preBuffer);
                                bytesWritten += preBuffer.length;
                            }
                            preRollBuffer.clear(); // Limpiar después de vaciar
                        }

                        // 2. Escribir el buffer actual
                        fos.write(currentBuffer);
                        bytesWritten += currentBuffer.length;

                        // 3. Si fue un sonido fuerte, actualizar el temporizador del periodo de gracia
                        if (isLoud) {
                            timeOfLastLoudSound = System.currentTimeMillis();
                        }

                    } else {
                        // Si es silencioso, lo guardamos en el buffer de pre-grabación
                        preRollBuffer.add(currentBuffer);
                        // Mantener el buffer de pre-grabación en ~1 segundo
                        if (preRollBuffer.size() > preRollBufferSize) {
                            preRollBuffer.removeFirst(); // Elimina el más antiguo
                        }
                    }
                }
            }
        } catch (IOException e) {
            Log.e(TAG, "Error al guardar audio. Borrando archivo corrupto.", e);
            if (audioFile.exists()) audioFile.delete();
            return;
        }

        // --- LIMPIEZA FINAL DEL ARCHIVO ---
        if (bytesWritten == 0) {
            Log.w(TAG, "El fragmento completo fue silencioso. Eliminando archivo vacío: " + audioFile.getName());
            audioFile.delete();
        } else {
            Log.i(TAG, "Archivo de audio guardado con " + bytesWritten + " bytes de datos.");
        }
    }



    /**
     * Busca todos los archivos guardados, los envía uno por uno y los elimina si el envío es exitoso.
     */
    private void enviarArchivosGuardados(byte[] buffer) {
        Log.d(TAG, "WiFi detectado. Buscando archivos para enviar...");
        File[] filesToSend = findArchivedFiles();

        if (filesToSend.length == 0) {
            Log.d(TAG, "No hay archivos pendientes para enviar.");
            return;
        }

        Log.i(TAG, "Se encontraron " + filesToSend.length + " archivos pendientes. Iniciando envío.");
        for (File file : filesToSend) {
            if (Thread.interrupted()) break; // Detener si el hilo fue interrumpido

            Log.d(TAG, "Intentando enviar archivo: " + file.getName());
            boolean sentSuccessfully = sendSingleFile(file, buffer);

            if (sentSuccessfully) {
                Log.i(TAG, "Archivo " + file.getName() + " enviado con éxito. Eliminando.");
                file.delete();
            } else {
                Log.e(TAG, "Falló el envío del archivo " + file.getName() + ". Se reintentará en el próximo ciclo.");
                // Si falla un archivo, dejamos de intentar por ahora para no bloquearnos con un archivo problemático.
                break;
            }
        }
    }

    /**
     * Lógica de red para enviar el contenido de UN solo archivo.
     * @return true si el envío fue exitoso, false en caso contrario.
     */
    private boolean sendSingleFile(File fileToSend, byte[] buffer) {
        try (Socket socket = new Socket(serverHost, serverPort);
             OutputStream out = socket.getOutputStream();
             FileInputStream fis = new FileInputStream(fileToSend)) {

            String header = String.valueOf(idUsuario) + "\n";
            out.write(header.getBytes("UTF-8"));

            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
            }
            out.flush();
            return true; // Éxito

        } catch (Exception e) {
            Log.e(TAG, "Error de red al enviar el archivo: " + e.getMessage());
            return false; // Falla
        }
    }

    /**
     * Busca y devuelve una lista de todos los archivos de audio guardados, ordenados del más antiguo al más nuevo.
     * @return Un array de Files. Si no hay archivos, el array estará vacío.
     */
    private File[] findArchivedFiles() {
        File audioDir = new File(context.getFilesDir(), "recorded_audio_backup");
        if (!audioDir.exists() || !audioDir.isDirectory()) {
            return new File[0]; // Devuelve un array vacío si no existe el directorio
        }
        File[] files = audioDir.listFiles();
        if (files == null) {
            return new File[0]; // Devuelve un array vacío si hay un error al listar
        }
        // Ordena los archivos por fecha de modificación (del más antiguo al más nuevo)
        Arrays.sort(files, Comparator.comparingLong(File::lastModified));
        return files;
    }

    /**
     * Crea un objeto File para un nuevo archivo de audio con un nombre único.
     */
    private File createAudioFile() {
        File audioDir = new File(context.getFilesDir(), "recorded_audio_backup");
        if (!audioDir.exists()) {
            if (!audioDir.mkdirs()) {
                Log.e(TAG, "CRÍTICO: No se pudo crear el directorio para los audios.");
                return null;
            }
        }
        String fileName = "audio_" + idUsuario + "_" + System.currentTimeMillis() + ".pcm";
        return new File(audioDir, fileName);
    }

    /**
     * Verifica si hay suficiente espacio de almacenamiento disponible para guardar un nuevo archivo.
     * @return true si hay espacio suficiente, false en caso contrario.
     */
    private boolean isEnoughSpaceAvailable() {
        // Define un umbral mínimo de espacio libre (ej. 20 MB)
        final long MINIMUM_SPACE_REQUIRED_BYTES = 20 * 1024 * 1024; // 20 MB

        File audioDir = new File(context.getFilesDir(), "recorded_audio_backup");

        // --- SOLUCIÓN APLICADA AQUÍ ---
        // 1. Asegurarse de que el directorio exista ANTES de comprobar el espacio.
        //    Esto 'despierta' el contexto de almacenamiento para la app.
        if (!audioDir.exists()) {
            if (!audioDir.mkdirs()) {
                Log.e(TAG, "CRÍTICO: No se pudo crear el directorio de audio. La comprobación de espacio fallará.");
                return false; // Si no se puede crear, definitivamente no hay espacio.
            }
        }
        // --- FIN DE LA SOLUCIÓN ---


        // 2. Ahora, la llamada a getFreeSpace() devolverá un valor correcto.
        long freeSpace = audioDir.getFreeSpace();

        if (freeSpace < MINIMUM_SPACE_REQUIRED_BYTES) {
            Log.e(TAG, "Alerta de poco espacio: Espacio libre (" + (freeSpace / 1024 / 1024) + " MB) es menor que el mínimo requerido (" + (MINIMUM_SPACE_REQUIRED_BYTES / 1024 / 1024) + " MB).");
            return false;
        }

        // Opcional: Log para confirmar que la verificación fue exitosa.
        Log.d(TAG, "Verificación de espacio OK. Espacio libre: " + (freeSpace / 1024 / 1024) + " MB.");
        return true;
    }



}
