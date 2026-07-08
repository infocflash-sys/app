package com.rugedit.misenvios;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.google.android.material.button.MaterialButton;

import java.io.File;

public class SignatureActivity extends AppCompatActivity {

    private static final String TAG = "SignatureActivity";

    public static final String EXTRA_PIEZA_ID = "extra_pieza_id";
    public static final String EXTRA_EMPRESA_ID = "extra_empresa_id";
    public static final String EXTRA_RECORRIDO_ID = "extra_recorrido_id";
    public static final String EXTRA_CARTERO_ID = "extra_carteroid";
    public static final String EXTRA_API_TOKEN = "extra_api_token";

    public static final String RESULT_SIGNATURE_FILE = "result_signature_file";
    public static final String RESULT_SIGNATURE_FILENAME = "result_signature_filename";

    private SignatureView signatureView;
    private MaterialButton btnClear;
    private MaterialButton btnConfirm;

    private int piezaId;
    private int empresaId;
    private int recorridoId;
    private int carteroId;
    private String apiToken;
    private File signatureFile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signature);

        // Obtener datos
        Intent intent = getIntent();
        piezaId = intent.getIntExtra(EXTRA_PIEZA_ID, 0);
        empresaId = intent.getIntExtra(EXTRA_EMPRESA_ID, 0);
        recorridoId = intent.getIntExtra(EXTRA_RECORRIDO_ID, 0);
        carteroId = intent.getIntExtra(EXTRA_CARTERO_ID, 0);
        apiToken = intent.getStringExtra(EXTRA_API_TOKEN);

        signatureView = findViewById(R.id.signature_view);
        btnClear = findViewById(R.id.btn_clear);
        btnConfirm = findViewById(R.id.btn_confirm);

        btnClear.setOnClickListener(v -> signatureView.clearSignature());

        btnConfirm.setOnClickListener(v -> {
            if (!signatureView.hasSignature()) {
                Toast.makeText(this, "Debe dibujar una firma primero", Toast.LENGTH_SHORT).show();
                return;
            }
            saveAndReturn();
        });
    }

    private void saveAndReturn() {
        try {
            // Crear nombre de archivo: FRM_[pieza_id]_[timestamp].jpg
            String timeStamp = String.valueOf(System.currentTimeMillis());
            String fileName = "FRM_" + piezaId + "_" + timeStamp + ".jpg";

            // Directorio de imágenes (mismo que usan las fotos)
            File outputDir = getExternalFilesDir(android.os.Environment.DIRECTORY_PICTURES);
            if (outputDir == null) {
                Toast.makeText(this, "Error: no se puede acceder al almacenamiento", Toast.LENGTH_SHORT).show();
                return;
            }

            signatureFile = new File(outputDir, fileName);

            // Guardar la firma como JPEG
            boolean saved = signatureView.saveSignatureToFile(signatureFile);
            if (!saved) {
                Toast.makeText(this, "Error al guardar la firma", Toast.LENGTH_SHORT).show();
                return;
            }

            Log.d(TAG, "Firma guardada en: " + signatureFile.getAbsolutePath());

            // Obtener URI para devolver
            Uri fileUri = FileProvider.getUriForFile(this,
                    getApplicationContext().getPackageName() + ".provider",
                    signatureFile);

            // Devolver resultado
            Intent resultIntent = new Intent();
            resultIntent.setData(fileUri);
            resultIntent.putExtra(RESULT_SIGNATURE_FILE, fileUri.toString());
            resultIntent.putExtra(RESULT_SIGNATURE_FILENAME, fileName);
            setResult(RESULT_OK, resultIntent);
            finish();

        } catch (Exception e) {
            Log.e(TAG, "Error al guardar firma", e);
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}