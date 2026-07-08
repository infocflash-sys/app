package com.rugedit.misenvios;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.Nullable;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

/**
 * Vista personalizada para capturar firmas digitales dibujadas con el dedo.
 * Proporciona canvas táctil, borrado y exportación a JPEG.
 */
public class SignatureView extends View {

    private static final float STROKE_WIDTH = 5f;
    private static final float TOUCH_TOLERANCE = 4f;

    // Paint para dibujar
    private Paint paint;
    private Paint guideLinePaint;

    // Trayectoria actual y puntos
    private Path drawPath;
    private float lastX, lastY;

    // Bitmap de respaldo para persistencia
    private Bitmap signatureBitmap;
    private Canvas signatureCanvas;

    // Dimensiones
    private RectF signatureBounds;
    private boolean hasSignature = false;

    public SignatureView(Context context) {
        super(context);
        init();
    }

    public SignatureView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public SignatureView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(STROKE_WIDTH);
        paint.setColor(Color.BLACK);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);

        guideLinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        guideLinePaint.setStyle(Paint.Style.STROKE);
        guideLinePaint.setStrokeWidth(2f);
        guideLinePaint.setColor(Color.LTGRAY);
        guideLinePaint.setStrokeCap(Paint.Cap.ROUND);
        guideLinePaint.setStrokeJoin(Paint.Join.ROUND);

        drawPath = new Path();
        signatureBounds = new RectF();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (w > 0 && h > 0) {
            signatureBitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            signatureCanvas = new Canvas(signatureBitmap);
            signatureCanvas.drawColor(Color.WHITE);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        // Dibujar línea guía "Firme aquí"
        if (!hasSignature) {
            float centerX = getWidth() / 2f;
            float centerY = getHeight() / 2f;
            guideLinePaint.setTextSize(40f);
            guideLinePaint.setColor(Color.LTGRAY);
            guideLinePaint.setStyle(Paint.Style.FILL);
            canvas.drawText("Firme aquí", centerX - 100, centerY + 15, guideLinePaint);
            guideLinePaint.setStyle(Paint.Style.STROKE);
            guideLinePaint.setColor(Color.LTGRAY);
            canvas.drawLine(centerX - 180, centerY + 40, centerX + 180, centerY + 40, guideLinePaint);
        }

        // Dibujar el bitmap persistente
        if (signatureBitmap != null) {
            canvas.drawBitmap(signatureBitmap, 0, 0, null);
        }

        // Dibujar el path actual
        canvas.drawPath(drawPath, paint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX();
        float y = event.getY();

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                drawPath.reset();
                drawPath.moveTo(x, y);
                lastX = x;
                lastY = y;
                hasSignature = true;
                invalidate();
                return true;

            case MotionEvent.ACTION_MOVE:
                float dx = Math.abs(x - lastX);
                float dy = Math.abs(y - lastY);
                if (dx >= TOUCH_TOLERANCE || dy >= TOUCH_TOLERANCE) {
                    drawPath.quadTo(lastX, lastY, (x + lastX) / 2, (y + lastY) / 2);
                    lastX = x;
                    lastY = y;
                    invalidate();
                }
                return true;

            case MotionEvent.ACTION_UP:
                drawPath.lineTo(lastX, lastY);
                // Dibujar el path actual en el bitmap de respaldo
                if (signatureCanvas != null) {
                    signatureCanvas.drawPath(drawPath, paint);
                }
                drawPath.reset();
                invalidate();
                return true;
        }
        return super.onTouchEvent(event);
    }

    /**
     * Borra toda la firma y reinicia el canvas
     */
    public void clearSignature() {
        if (signatureCanvas != null) {
            signatureCanvas.drawColor(Color.WHITE);
        }
        drawPath.reset();
        hasSignature = false;
        signatureBounds.setEmpty();
        invalidate();
    }

    /**
     * Verifica si hay una firma dibujada
     */
    public boolean hasSignature() {
        return hasSignature;
    }

    /**
     * Genera y guarda la firma como archivo JPEG optimizado.
     * 
     * @param outputFile Archivo de destino
     * @return true si se guardó correctamente
     */
    public boolean saveSignatureToFile(File outputFile) {
        if (!hasSignature || signatureBitmap == null) {
            return false;
        }

        try {
            // Calcular bounds de la firma para recortar espacios vacíos
            calculateSignatureBounds();

            int width = (int) (signatureBounds.width() + 20);
            int height = (int) (signatureBounds.height() + 20);

            // Tamaño mínimo
            if (width < 100) width = 300;
            if (height < 50) height = 100;

            // Crear bitmap recortado con padding
            int cropLeft = Math.max(0, (int) signatureBounds.left - 10);
            int cropTop = Math.max(0, (int) signatureBounds.top - 10);
            int cropWidth = Math.min(width, signatureBitmap.getWidth() - cropLeft);
            int cropHeight = Math.min(height, signatureBitmap.getHeight() - cropTop);

            Bitmap croppedBitmap;
            if (cropWidth > 0 && cropHeight > 0) {
                croppedBitmap = Bitmap.createBitmap(signatureBitmap, cropLeft, cropTop, cropWidth, cropHeight);
            } else {
                croppedBitmap = signatureBitmap;
            }

            // Redimensionar a un tamaño razonable (max 600px ancho)
            int finalWidth = croppedBitmap.getWidth();
            int finalHeight = croppedBitmap.getHeight();
            if (finalWidth > 600) {
                float ratio = 600f / finalWidth;
                finalWidth = 600;
                finalHeight = Math.round(finalHeight * ratio);
            }

            Bitmap resizedBitmap = Bitmap.createScaledBitmap(croppedBitmap, finalWidth, finalHeight, true);

            // Guardar como JPEG calidad 90 (buena calidad para firma)
            FileOutputStream out = new FileOutputStream(outputFile);
            resizedBitmap.compress(Bitmap.CompressFormat.JPEG, 90, out);
            out.flush();
            out.close();

            // Liberar memoria
            if (resizedBitmap != croppedBitmap) {
                resizedBitmap.recycle();
            }
            if (croppedBitmap != signatureBitmap) {
                croppedBitmap.recycle();
            }

            return true;

        } catch (IOException e) {
            e.printStackTrace();
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Calcula los bounds de la firma (área con píxeles no blancos)
     */
    private void calculateSignatureBounds() {
        if (signatureBitmap == null) return;

        int width = signatureBitmap.getWidth();
        int height = signatureBitmap.getHeight();
        int[] pixels = new int[width * height];
        signatureBitmap.getPixels(pixels, 0, width, 0, 0, width, height);

        int minX = width, minY = height, maxX = 0, maxY = 0;
        boolean found = false;

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int pixel = pixels[y * width + x];
                int alpha = (pixel >> 24) & 0xFF;
                int red = (pixel >> 16) & 0xFF;
                int green = (pixel >> 8) & 0xFF;
                int blue = pixel & 0xFF;

                // Detectar píxeles que no son blanco puro
                if (alpha > 0 && (red < 250 || green < 250 || blue < 250)) {
                    if (x < minX) minX = x;
                    if (x > maxX) maxX = x;
                    if (y < minY) minY = y;
                    if (y > maxY) maxY = y;
                    found = true;
                }
            }
        }

        if (found) {
            signatureBounds.set(minX, minY, maxX, maxY);
        } else {
            // Si no se encontró nada, usar toda el área
            signatureBounds.set(0, 0, width, height);
        }
    }
}