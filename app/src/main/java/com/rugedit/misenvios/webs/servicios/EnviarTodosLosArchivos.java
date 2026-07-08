package com.rugedit.misenvios.webs.servicios;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.content.FileProvider;

import com.rugedit.misenvios.funciones.FuncionesGlobales;
import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_ultima_coneccion_gps;

import com.rugedit.misenvios.sql.consultas_secundarias.consulta_de_usuarios;
import com.rugedit.misenvios.webs.Responses.ImagenResponse;
import com.rugedit.misenvios.webs.callbacks.ImagenCallback;
import com.rugedit.misenvios.webs.run.run_imagenes;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;

public class EnviarTodosLosArchivos {
    public interface OnCompletionListener {
        void onComplete();
    }
    String TAG = "EnviarTodosLosArchivos:";
    FuncionesGlobales funciones;

    public int run(int data_empresa, Context context, OnCompletionListener completionListener){
        funciones = new FuncionesGlobales(context, null);

        // 1. Buscamos TODAS las imágenes en el directorio.
        List<Uri> imagenesParaEnviar = buscarImagenesPendientes(context);

        if (imagenesParaEnviar.isEmpty()) {
            Log.w(TAG, "no se encontraron imágenes para enviar.");
            // Opcional: Mostrar un mensaje al usuario.
            if (completionListener != null) {
                completionListener.onComplete();
            }
            return 0;
        }

        // 2. Preparamos la lista de MultipartBody.Part
        List<MultipartBody.Part> parts = new ArrayList<>();
        for (int i = 0; i < imagenesParaEnviar.size(); i++) {
            Uri imagenUri = imagenesParaEnviar.get(i);
            // Usamos el método prepareFilePart que ya tienes, pero con la Uri correcta.
            // Es VITAL que prepareFilePart esté modificado para aceptar Uri.
            parts.add(prepareFilePart("files[" + i + "]", imagenUri,context));
        }

        // 3. Obtenemos el token y realizamos el envío (tu lógica existente)
        JSONObject user = funciones.lastJSONObject(consulta_de_usuarios.select_usuarios(data_empresa, context), TAG);
        String api_token = "";
        if (user.length() > 0) {
            try {
                api_token = user.getString("api_token");
            } catch (JSONException e) {
                Log.e(TAG, "Error al intentar obtener usuario. ir a login.", e);
                if (completionListener != null) {
                    completionListener.onComplete();
                }
                return 0; // Salir si no hay token
            }
        } else {
            Log.e(TAG, "Usuario no encontrado ir a login.");
            if (completionListener != null) {
                completionListener.onComplete();
            }
            return 0; // Salir si no hay usuario
        }

        // 4. Enviamos todas las imágenes al servidor
        run_imagenes.enviar_imagenes(context, parts, "Bearer " + api_token, new ImagenCallback() {
            @Override
            public void onSuccess(List<ImagenResponse> respuesta) {
                Log.i(TAG, "¡Éxito! Se enviaron " + parts.size() + " imágenes. Respuesta: " + respuesta);
                // ¡Paso CRÍTICO! Borrar las imágenes después de enviarlas con éxito.
                borrarImagenesEnviadas(imagenesParaEnviar,context);
                if (completionListener != null) {
                    completionListener.onComplete();
                }
            }
            @Override
            public void onError(Throwable t) {
                Log.e(TAG, "Falló el envío de imágenes", t);
                if (completionListener != null) {
                    completionListener.onComplete();
                }
            }
        });
        if (completionListener != null) {
            completionListener.onComplete();
        }
        return 1;
    }

    private List<Uri> buscarImagenesPendientes(Context context) {
        List<Uri> urisDeImagenes = new ArrayList<>();
        // Obtiene el directorio donde se guardan las fotos, el mismo que usa TomarFotografiaActivity
        File storageDir = context.getExternalFilesDir(android.os.Environment.DIRECTORY_PICTURES);

        if (storageDir != null && storageDir.exists()) {
            // Lista todos los archivos en el directorio
            File[] archivos = storageDir.listFiles();
            if (archivos != null) {
                for (File archivo : archivos) {
                    // Filtra para asegurarnos de que son archivos y terminan en .jpg
                    if (archivo.isFile() && archivo.getName().toLowerCase().endsWith(".jpg")) {
                        // Convierte el File a una Uri usando FileProvider (la forma más segura y moderna)
                        // Asegúrate de que tu authorities string coincida con el de tu AndroidManifest.xml
                        Uri uri = FileProvider.getUriForFile(context, context.getApplicationContext().getPackageName() + ".provider", archivo);
                        urisDeImagenes.add(uri);
                        Log.d(TAG, "Imagen encontrada para enviar: " + uri.toString());
                    }
                    break;
                }
            }
        } else {
            Log.e(TAG, "El directorio de imágenes no existe o no se puede acceder.");
        }
        return urisDeImagenes;
    }


    @NonNull
    private MultipartBody.Part prepareFilePart(String partName, Uri fileUri, Context context) {
        ContentResolver contentResolver = context.getContentResolver();
        String fileName = getFileName(contentResolver, fileUri); // Método auxiliar
        String mimeType = contentResolver.getType(fileUri);

        // Si el mimeType es nulo, le asignamos uno por defecto.
        if (mimeType == null) {
            mimeType = "image/jpeg";
        }

        RequestBody requestFile = null;
        try (InputStream inputStream = contentResolver.openInputStream(fileUri)) {
            if (inputStream == null) throw new IOException("InputStream es nulo para la Uri: " + fileUri);

            byte[] fileBytes = getBytes(inputStream);
            if (fileBytes.length == 0) {
                //FuncionesGlobales.setStringError(context, "Error: El archivo está vacío. Uri: " + fileUri, TAG);
            }
            requestFile = RequestBody.create(fileBytes, okhttp3.MediaType.parse(mimeType));
        } catch (IOException e) {
            //FuncionesGlobales.setStringError(context, "Error de IO al leer la Uri: " + e.getMessage(), TAG);
            // Devolvemos una parte vacía para no detener la app, pero logueamos el error.
            RequestBody emptyBody = RequestBody.create(new byte[0], MediaType.parse("text/plain"));
            return MultipartBody.Part.createFormData(partName, "", emptyBody);
        }

        return MultipartBody.Part.createFormData(partName, fileName, requestFile);
    }
    private String getFileName(ContentResolver contentResolver, Uri uri) {
        String result = null;
        // Comprueba si la Uri es de tipo "content"
        if (uri.getScheme() != null && uri.getScheme().equals("content")) {
            // Usa un Cursor para consultar los metadatos de la Uri
            try (Cursor cursor = contentResolver.query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    // Busca la columna que contiene el nombre de visualización del archivo
                    int nameIndex = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME);
                    if (nameIndex != -1) {
                        result = cursor.getString(nameIndex);
                    }
                }
            } catch (Exception e) {
                Log.e(TAG, "Error al obtener el nombre del archivo de la Uri de contenido.", e);
            }
        }
        // Si no se pudo obtener el nombre (p.ej., si es una Uri "file://"), lo extraemos de la ruta
        if (result == null) {
            result = uri.getPath();
            if (result != null) {
                int cut = result.lastIndexOf('/');
                if (cut != -1) {
                    result = result.substring(cut + 1);
                }
            }
        }
        // Si después de todo, el resultado es nulo, devolvemos un nombre por defecto
        return result != null ? result : "unknown_file.jpg";
    }

    /**
     * Lee todos los bytes de un InputStream y los devuelve en un array de bytes.
     * @param inputStream El flujo de entrada para leer (p. ej., desde una Uri).
     * @return Un array de bytes con el contenido del archivo.
     * @throws IOException Si ocurre un error durante la lectura.
     */
    @NonNull
    private byte[] getBytes(InputStream inputStream) throws IOException {
        ByteArrayOutputStream byteBuffer = new java.io.ByteArrayOutputStream();
        int bufferSize = 1024;
        byte[] buffer = new byte[bufferSize];
        int len;
        while ((len = inputStream.read(buffer)) != -1) {
            byteBuffer.write(buffer, 0, len);
        }
        return byteBuffer.toByteArray();
    }


    private void borrarImagenesEnviadas(List<Uri> urisDeImagenes, Context context) {

        ContentResolver contentResolver = context.getContentResolver();
        for (Uri uri : urisDeImagenes) {
            try {
                int rowsDeleted = contentResolver.delete(uri, null, null);
                if (rowsDeleted > 0) {
                    Log.i(TAG, "Imagen borrada exitosamente: " + uri.toString());
                } else {
                    Log.w(TAG, "No se pudo borrar la imagen (o ya no existía): " + uri.toString());
                }
            } catch (Exception e) {
                Log.e(TAG, "Error al intentar borrar la imagen: " + uri.toString(), e);
            }
        }
    }

}
