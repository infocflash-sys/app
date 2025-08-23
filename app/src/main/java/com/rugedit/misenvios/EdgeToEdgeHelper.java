package com.rugedit.misenvios;

import android.os.Build;
import android.view.View;
import android.view.Window;
import androidx.activity.ComponentActivity;
import androidx.activity.EdgeToEdge;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

/**
 * Clase utilitaria para gestionar la configuración edge-to-edge de manera reutilizable
 * Compatible con Android API 26-36, usando las mejores prácticas actuales
 */
public class EdgeToEdgeHelper {
    
    /**
     * Habilita edge-to-edge para la actividad especificada
     * Usa las APIs modernas recomendadas por Google
     * @param activity La actividad donde habilitar edge-to-edge
     */
    public static void enableEdgeToEdge(ComponentActivity activity) {
        EdgeToEdge.enable(activity);
    }
    
    /**
     * Configuración edge-to-edge para splash screen sin aplicar insets
     * Ideal para pantallas que deben ocupar toda la pantalla
     * @param activity La actividad
     */
    public static void setupEdgeToEdgeForSplash(ComponentActivity activity) {
        // Usar EdgeToEdge.enable() que es la forma moderna recomendada
        EdgeToEdge.enable(activity);
        
        Window window = activity.getWindow();
        
        // Configuración adicional para pantalla completa usando WindowCompat
        WindowCompat.setDecorFitsSystemWindows(window, false);
        
        // Configurar la apariencia de las barras del sistema
        WindowInsetsControllerCompat windowInsetsController = 
            WindowCompat.getInsetsController(window, window.getDecorView());

        // Para splash con fondo negro, usar iconos claros
        windowInsetsController.setAppearanceLightStatusBars(false);
        windowInsetsController.setAppearanceLightNavigationBars(false);

        // Ocultar las barras del sistema para experiencia inmersiva
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            windowInsetsController.hide(WindowInsetsCompat.Type.systemBars());
            windowInsetsController.setSystemBarsBehavior(
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            );
        }
    }
    
    /**
     * Configura el listener de insets para un view específico
     * @param view El view principal donde aplicar los insets
     */
    public static void setupEdgeToEdgeInsets(View view) {
        ViewCompat.setOnApplyWindowInsetsListener(view, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
    
    /**
     * Configura edge-to-edge completo para una actividad normal
     * @param activity La actividad
     * @param view El view principal
     */
    public static void setupCompleteEdgeToEdge(ComponentActivity activity, View view) {
        enableEdgeToEdge(activity);
        setupEdgeToEdgeInsets(view);
    }
}
