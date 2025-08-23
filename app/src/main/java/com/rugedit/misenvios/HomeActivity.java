package com.rugedit.misenvios;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

/**
 * HomeActivity - Pantalla de inicio después del login exitoso
 * Temporal para pruebas - se rediseñará posteriormente
 */
public class HomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Configurar edge-to-edge usando la clase utilitaria
        EdgeToEdgeHelper.setupCompleteEdgeToEdge(this, findViewById(android.R.id.content));
        
        setContentView(R.layout.activity_home);
        
        // TODO: Implementar funcionalidad completa de la pantalla de inicio
    }
}
