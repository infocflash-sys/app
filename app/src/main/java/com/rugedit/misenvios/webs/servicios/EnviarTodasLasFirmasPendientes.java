package com.rugedit.misenvios.webs.servicios;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;

import com.rugedit.misenvios.funciones.FuncionesGlobales;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_firmas_pendientes;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_usuarios;
import com.rugedit.misenvios.webs.Responses.FirmaResponse;
import com.rugedit.misenvios.webs.callbacks.FirmaImageCallback;
import com.rugedit.misenvios.webs.run.run_firma;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.util.List;

public class EnviarTodasLasFirmasPendientes {
    public interface OnCompletionListener {
        void onComplete();
    }

    String TAG = "EnviarTodasLasFirmasPendientes:";
    FuncionesGlobales funciones;

    public void run(int data_empresa, Context context, OnCompletionListener completionListener) {
        funciones = new FuncionesGlobales(context, null);

        // Obtener token del usuario
        JSONObject user = funciones.lastJSONObject(consulta_de_usuarios.select_usuarios(data_empresa, context), TAG);
        String api_token = "";
        if (user.length() > 0) {
            try {
                api_token = user.getString("api_token");
            } catch (JSONException e) {
                Log.e(TAG, "Error al obtener token", e);
                if (completionListener != null) completionListener.onComplete();
                return;
            }
        } else {
            Log.w(TAG, "Usuario no encontrado");
            if (completionListener != null) completionListener.onComplete();
            return;
        }

        // Buscar firmas pendientes en SQLite local
        JSONArray firmasPendientes = consulta_de_firmas_pendientes.select_firmas_pendientes(data_empresa, context);

        if (firmasPendientes == null || firmasPendientes.length() == 0) {
            Log.d(TAG, "No hay firmas pendientes para enviar.");
            if (completionListener != null) completionListener.onComplete();
            return;
        }

        Log.d(TAG, "Procesando " + firmasPendientes.length() + " firmas pendientes.");

        // Procesar cada firma pendiente
        procesarFirmas(firmasPendientes, data_empresa, api_token, context, completionListener);
    }

    private void procesarFirmas(JSONArray firmas, int empresa, String apiToken, Context context, OnCompletionListener completionListener) {
        final int[] index = {0};

        enviarSiguienteFirma(firmas, index, empresa, apiToken, context, completionListener);
    }

    private void enviarSiguienteFirma(JSONArray firmas, int[] index, int empresa, String apiToken, Context context, OnCompletionListener completionListener) {
        if (index[0] >= firmas.length()) {
            Log.d(TAG, "Todas las firmas han sido procesadas.");
            if (completionListener != null) completionListener.onComplete();
            return;
        }

        try {
            JSONObject firma = firmas.getJSONObject(index[0]);
            int piezaId = firma.getInt("pieza_id");
            int empresaId = firma.getInt("empresa_id");
            String nombreArchivo = firma.getString("nombre_archivo");

            // Obtener la ruta completa del archivo
            File storageDir = context.getExternalFilesDir(android.os.Environment.DIRECTORY_PICTURES);
            File firmaFile = new File(storageDir, nombreArchivo);

            if (!firmaFile.exists()) {
                Log.w(TAG, "Archivo de firma no encontrado: " + nombreArchivo + ". Eliminando pendiente.");
                consulta_de_firmas_pendientes.delete_firma_pendiente(piezaId, context);
                index[0]++;
                enviarSiguienteFirma(firmas, index, empresa, apiToken, context, completionListener);
                return;
            }

            Log.d(TAG, "Enviando firma para pieza " + piezaId + ": " + nombreArchivo);

            run_firma.enviarFirma(context, piezaId, empresa, firmaFile.getAbsolutePath(), "Bearer " + apiToken, new FirmaImageCallback() {
                @Override
                public void onSuccess(FirmaResponse response) {
                    Log.i(TAG, "Firma enviada correctamente para pieza " + piezaId + ". Codigo=" + response.getCodigo());

                    // Eliminar el archivo local
                    if (firmaFile.exists()) {
                        firmaFile.delete();
                    }

                    // Eliminar de la tabla de pendientes
                    consulta_de_firmas_pendientes.delete_firma_pendiente(piezaId, context);

                    // Procesar siguiente
                    index[0]++;
                    enviarSiguienteFirma(firmas, index, empresa, apiToken, context, completionListener);
                }

                @Override
                public void onError(Throwable t) {
                    Log.e(TAG, "Error al enviar firma para pieza " + piezaId, t);
                    // No eliminar, quedará pendiente para el próximo ciclo
                    index[0]++;
                    enviarSiguienteFirma(firmas, index, empresa, apiToken, context, completionListener);
                }
            });

        } catch (JSONException e) {
            Log.e(TAG, "Error al procesar firma", e);
            index[0]++;
            enviarSiguienteFirma(firmas, index, empresa, apiToken, context, completionListener);
        }
    }
}