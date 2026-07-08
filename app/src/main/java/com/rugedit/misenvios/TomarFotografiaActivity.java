package com.rugedit.misenvios;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageCapture;
import androidx.camera.core.ImageCaptureException;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.google.android.material.button.MaterialButton;
import com.google.common.util.concurrent.ListenableFuture;
import com.rugedit.misenvios.GPS.services.LocationUpdatesService;
import com.rugedit.misenvios.funciones.close_account;
import com.rugedit.misenvios.utils.ImageUtils;

import java.io.File;
import java.util.concurrent.ExecutionException;

public class TomarFotografiaActivity extends AppCompatActivity {

    private PreviewView previewView;
    private ImageView capturedImage;
    private MaterialButton captureButton;
    private MaterialButton botonRegresar;
    private MaterialButton botonGuardar;

    private ImageCapture imageCapture;
    private Uri capturedUri;

    private BroadcastReceiver logoutReceiver;

    private final ActivityResultLauncher<String> requestCameraPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    startCamera();
                } else {
                    setResult(RESULT_CANCELED);
                    finish();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Restringir orientación solo para dispositivos móviles (no tablets)
        if (isMobileDevice()) {
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        }
        
        setContentView(R.layout.activity_tomar_fotografia);

        previewView = findViewById(R.id.preview_view);
        capturedImage = findViewById(R.id.captured_image);
        captureButton = findViewById(R.id.capture_button);
        botonRegresar = findViewById(R.id.boton_regresar);
        botonGuardar = findViewById(R.id.boton_guardar);

        // Configurar edge-to-edge completo para toda la activity (como en las otras)
        EdgeToEdgeHelper.setupCompleteEdgeToEdge(this, findViewById(android.R.id.content));
        setupLogoutReceiver();
        botonGuardar.setEnabled(false);
        botonGuardar.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.button_disabled_gray));


        botonRegresar.setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });

        captureButton.setOnClickListener(v -> takePhoto());

        botonGuardar.setOnClickListener(v -> {
            if (capturedUri != null) {
                Intent result = new Intent();
                result.setData(capturedUri);
                setResult(RESULT_OK, result);
                finish();
            }
        });

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            startCamera();
        } else {
            requestCameraPermission.launch(Manifest.permission.CAMERA);
        }
    }
    private void setupLogoutReceiver() {
        logoutReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if (LocationUpdatesService.ACTION_LOGOUT.equals(intent.getAction())) {
                    close_account closeAccount = new close_account(TomarFotografiaActivity.this);
                    closeAccount.logout();
                }
            }
        };
    }

    @Override
    protected void onResume() {
        super.onResume();
        IntentFilter filter = new IntentFilter(LocationUpdatesService.ACTION_LOGOUT);
        ContextCompat.registerReceiver(this, logoutReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED);
    }
    @Override
    protected void onPause() {
        super.onPause();
        try {
            unregisterReceiver(logoutReceiver);
        } catch (IllegalArgumentException e) {
        }
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
        try {
            unregisterReceiver(logoutReceiver);
        } catch (IllegalArgumentException e) {
        }
    }

    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture = ProcessCameraProvider.getInstance(this);
        cameraProviderFuture.addListener(() -> {
            try {
                ProcessCameraProvider cameraProvider = cameraProviderFuture.get();

                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(previewView.getSurfaceProvider());

                // La compresión B1 se aplica después al guardar la imagen (ImageUtils.resizeAndCompress)
                imageCapture = new ImageCapture.Builder()
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                        .build();

                CameraSelector cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA;

                cameraProvider.unbindAll();
                cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageCapture);
            } catch (ExecutionException | InterruptedException e) {
                e.printStackTrace();
            }
        }, ContextCompat.getMainExecutor(this));
    }
    private void takePhoto() {
        if (imageCapture == null) return;

        // 1. Definir el directorio de salida correcto (externo y persistente)
        File outputDir = getExternalFilesDir(android.os.Environment.DIRECTORY_PICTURES);
        if (outputDir == null) {
            // Manejar el caso de error donde el directorio no está disponible
            Log.e("TomarFotografia", "No se pudo acceder al directorio de imágenes externo.");
            return;
        }

        // 2. Crear un archivo único para la nueva foto
        // Usamos un timestamp para asegurar un nombre de archivo único
        String timeStamp = String.valueOf(System.currentTimeMillis());
        File photoFile = new File(outputDir, timeStamp + ".jpg");//

        // 3. Configurar las opciones de salida para guardar la imagen en el archivo creado
        ImageCapture.OutputFileOptions outputOptions = new ImageCapture.OutputFileOptions.Builder(photoFile).build();

        imageCapture.takePicture(outputOptions, ContextCompat.getMainExecutor(this), new ImageCapture.OnImageSavedCallback() {
            @Override
            public void onImageSaved(@NonNull ImageCapture.OutputFileResults outputFileResults) {
                // outputFileResults.getSavedUri() ya nos da la Uri correcta,
                // que será una "content://" Uri si usas FileProvider o una "file://" Uri si no.
                // Es más robusto usar la Uri que nos da el callback.
                capturedUri = outputFileResults.getSavedUri();
                if (capturedUri == null) {
                    // Como fallback, si la Uri del resultado es nula, la generamos desde el archivo.
                    // Esto requiere FileProvider.
                    capturedUri = FileProvider.getUriForFile(TomarFotografiaActivity.this,
                            getApplicationContext().getPackageName() + ".provider",
                            photoFile);
                }
                        Log.d("TomarFotografia", "Imagen guardada en: " + capturedUri.toString());

                        // B1: Redimensionar y comprimir la imagen para reducir tamaño
                        // Se procesa en un hilo separado para no bloquear la UI
                        new Thread(() -> {
                            boolean procesado = ImageUtils.resizeAndCompress(photoFile, TomarFotografiaActivity.this);
                            if (procesado) {
                                Log.d("TomarFotografia", "Imagen redimensionada y comprimida exitosamente");
                            } else {
                                Log.w("TomarFotografia", "No se pudo procesar la imagen, se usará la original");
                            }
                        }).start();

                        showCapturedImage(capturedUri);
            }

            @Override
            public void onError(@NonNull ImageCaptureException exception) {
                exception.printStackTrace();
                Log.e("TomarFotografia", "Error al guardar la imagen: " + exception.getMessage(), exception);
            }
        });
    }

    /*
    private void takePhoto() {
        if (imageCapture == null) return;

        try {
            File outputDir = getCacheDir();
            File photoFile = File.createTempFile("", ".jpg", outputDir);

            ImageCapture.OutputFileOptions outputOptions = new ImageCapture.OutputFileOptions.Builder(photoFile).build();

            imageCapture.takePicture(outputOptions, ContextCompat.getMainExecutor(this), new ImageCapture.OnImageSavedCallback() {
                @Override
                public void onImageSaved(@NonNull ImageCapture.OutputFileResults outputFileResults) {
                    capturedUri = Uri.fromFile(photoFile);
                    showCapturedImage(capturedUri);
                }

                @Override
                public void onError(@NonNull ImageCaptureException exception) {
                    exception.printStackTrace();
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    */
    private void showCapturedImage(Uri uri) {
        previewView.setVisibility(View.GONE);
        capturedImage.setVisibility(View.VISIBLE);
        capturedImage.setImageURI(uri);
        botonGuardar.setEnabled(true);
        botonGuardar.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.login_button_orange));
        captureButton.setText("");
        captureButton.setIcon(ContextCompat.getDrawable(this, R.drawable.ic_undo));
        captureButton.setOnClickListener(v -> retake());
    }

    private void retake() {
        capturedUri = null;
        capturedImage.setVisibility(View.GONE);
        previewView.setVisibility(View.VISIBLE);
        botonGuardar.setEnabled(false);
        botonGuardar.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.button_disabled_gray));
        captureButton.setIcon(ContextCompat.getDrawable(this, R.drawable.icono_foto));
        captureButton.setOnClickListener(v -> takePhoto());
    }

    /**
     * Determina si el dispositivo es móvil basándose en el tamaño de pantalla
     * @return true si es dispositivo móvil, false si es tablet
     */
    private boolean isMobileDevice() {
        Configuration configuration = getResources().getConfiguration();
        int screenLayout = configuration.screenLayout & Configuration.SCREENLAYOUT_SIZE_MASK;
        
        // SCREENLAYOUT_SIZE_SMALL, SCREENLAYOUT_SIZE_NORMAL = móvil
        // SCREENLAYOUT_SIZE_LARGE, SCREENLAYOUT_SIZE_XLARGE = tablet
        return screenLayout == Configuration.SCREENLAYOUT_SIZE_SMALL || 
               screenLayout == Configuration.SCREENLAYOUT_SIZE_NORMAL;
    }
}


