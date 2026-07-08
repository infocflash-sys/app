package com.rugedit.misenvios.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

/**
 * Utilidad para redimensionar y comprimir imágenes sin perder calidad visible.
 * 
 * Estrategia B1+B3:
 * - B3: CameraX configurado con resolución máxima 1920x1080 (en TomarFotografiaActivity)
 * - B1: Redimensionar a máx 1200px en lado más largo + comprimir JPEG calidad 85
 */
public class ImageUtils {

    private static final String TAG = "ImageUtils";
    
    // Tamaño máximo del lado más largo de la imagen (en píxeles)
    private static final int MAX_DIMENSION = 1200;
    
    // Calidad de compresión JPEG (85 es prácticamente indistinguible del original)
    private static final int JPEG_QUALITY = 85;

    /**
     * Redimensiona y comprime una imagen, sobrescribiendo el archivo original.
     * 
     * @param imageFile Archivo de imagen a procesar
     * @param context Contexto de la aplicación
     * @return true si se procesó correctamente, false en caso de error
     */
    public static boolean resizeAndCompress(File imageFile, Context context) {
        if (imageFile == null || !imageFile.exists()) {
            Log.e(TAG, "El archivo de imagen no existe: " + (imageFile != null ? imageFile.getAbsolutePath() : "null"));
            return false;
        }

        try {
            // 1. Decodificar el bitmap con las dimensiones originales para calcular el sample size
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(imageFile.getAbsolutePath(), options);
            
            int originalWidth = options.outWidth;
            int originalHeight = options.outHeight;
            
            Log.d(TAG, "Dimensiones originales: " + originalWidth + "x" + originalHeight);
            
            // Si la imagen ya es más pequeña que el máximo, solo comprimir sin redimensionar
            if (originalWidth <= MAX_DIMENSION && originalHeight <= MAX_DIMENSION) {
                return compressOnly(imageFile);
            }
            
            // 2. Calcular el sample size para reducir la imagen antes de decodificarla
            int sampleSize = calculateSampleSize(originalWidth, originalHeight, MAX_DIMENSION);
            options = new BitmapFactory.Options();
            options.inSampleSize = sampleSize;
            
            // 3. Decodificar la imagen con el sample size
            Bitmap sampledBitmap = BitmapFactory.decodeFile(imageFile.getAbsolutePath(), options);
            if (sampledBitmap == null) {
                Log.e(TAG, "Error al decodificar el bitmap");
                return false;
            }
            
            // 4. Redimensionar exactamente al tamaño deseado
            int newWidth = sampledBitmap.getWidth();
            int newHeight = sampledBitmap.getHeight();
            
            // Calcular las nuevas dimensiones manteniendo el aspect ratio
            if (newWidth > MAX_DIMENSION || newHeight > MAX_DIMENSION) {
                float ratio;
                if (newWidth > newHeight) {
                    ratio = (float) MAX_DIMENSION / newWidth;
                } else {
                    ratio = (float) MAX_DIMENSION / newHeight;
                }
                newWidth = Math.round(newWidth * ratio);
                newHeight = Math.round(newHeight * ratio);
            }
            
            Bitmap resizedBitmap = Bitmap.createScaledBitmap(sampledBitmap, newWidth, newHeight, true);
            
            // 5. Liberar el bitmap temporal si es diferente al redimensionado
            if (sampledBitmap != resizedBitmap) {
                sampledBitmap.recycle();
            }
            
            // 6. Corregir la orientación según los metadatos EXIF
            Bitmap correctedBitmap = correctOrientation(resizedBitmap, imageFile.getAbsolutePath());
            if (correctedBitmap != resizedBitmap) {
                resizedBitmap.recycle();
            }
            
            // 7. Guardar la imagen comprimida (sobrescribiendo el original)
            FileOutputStream out = new FileOutputStream(imageFile);
            correctedBitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out);
            out.flush();
            out.close();
            
            // 8. Liberar memoria
            correctedBitmap.recycle();
            
            Log.d(TAG, "Imagen procesada: " + newWidth + "x" + newHeight + " calidad=" + JPEG_QUALITY);
            return true;
            
        } catch (IOException e) {
            Log.e(TAG, "Error al procesar la imagen", e);
            return false;
        } catch (OutOfMemoryError e) {
            Log.e(TAG, "OutOfMemoryError al procesar la imagen", e);
            return false;
        }
    }

    /**
     * Solo comprime la imagen sin redimensionar (para imágenes ya pequeñas)
     */
    private static boolean compressOnly(File imageFile) throws IOException {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = 1;
        Bitmap bitmap = BitmapFactory.decodeFile(imageFile.getAbsolutePath(), options);
        if (bitmap == null) {
            return false;
        }
        
        // Corregir orientación
        bitmap = correctOrientation(bitmap, imageFile.getAbsolutePath());
        
        FileOutputStream out = new FileOutputStream(imageFile);
        boolean result = bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out);
        out.flush();
        out.close();
        bitmap.recycle();
        return result;
    }

    /**
     * Calcula el sample size óptimo para reducir la imagen antes de decodificarla
     */
    private static int calculateSampleSize(int width, int height, int maxDimension) {
        int sampleSize = 1;
        while (width / sampleSize > maxDimension || height / sampleSize > maxDimension) {
            sampleSize *= 2;
        }
        return sampleSize;
    }

    /**
     * Corrige la orientación de la imagen según los metadatos EXIF
     */
    private static Bitmap correctOrientation(Bitmap bitmap, String filePath) {
        try {
            ExifInterface exif = new ExifInterface(filePath);
            int orientation = exif.getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            );
            
            int rotation = 0;
            boolean flipHorizontal = false;
            boolean flipVertical = false;
            
            switch (orientation) {
                case ExifInterface.ORIENTATION_ROTATE_90:
                    rotation = 90;
                    break;
                case ExifInterface.ORIENTATION_ROTATE_180:
                    rotation = 180;
                    break;
                case ExifInterface.ORIENTATION_ROTATE_270:
                    rotation = 270;
                    break;
                case ExifInterface.ORIENTATION_FLIP_HORIZONTAL:
                    flipHorizontal = true;
                    break;
                case ExifInterface.ORIENTATION_FLIP_VERTICAL:
                    flipVertical = true;
                    break;
                case ExifInterface.ORIENTATION_TRANSPOSE:
                    rotation = 90;
                    flipHorizontal = true;
                    break;
                case ExifInterface.ORIENTATION_TRANSVERSE:
                    rotation = 270;
                    flipHorizontal = true;
                    break;
                default:
                    return bitmap;
            }
            
            if (rotation != 0 || flipHorizontal || flipVertical) {
                Matrix matrix = new Matrix();
                if (rotation != 0) {
                    matrix.postRotate(rotation);
                }
                if (flipHorizontal || flipVertical) {
                    matrix.postScale(flipHorizontal ? -1 : 1, flipVertical ? -1 : 1);
                }
                
                Bitmap rotatedBitmap = Bitmap.createBitmap(
                    bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true
                );
                
                if (rotatedBitmap != bitmap) {
                    bitmap.recycle();
                }
                return rotatedBitmap;
            }
            
        } catch (IOException e) {
            Log.e(TAG, "Error al leer EXIF", e);
        }
        
        return bitmap;
    }
}