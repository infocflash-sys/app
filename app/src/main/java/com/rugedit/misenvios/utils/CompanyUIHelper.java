package com.rugedit.misenvios.utils;

import android.content.Context;
import android.view.View;
import android.widget.ImageView;

import androidx.core.content.ContextCompat;

import com.rugedit.misenvios.R;
import com.rugedit.misenvios.data.TestLoginData;

/**
 * Clase utilitaria para configurar la UI según la empresa seleccionada
 * Centraliza la lógica de configuración de logos y headers
 */
public class CompanyUIHelper {

    /**
     * Configura el logo y header de la empresa en una activity
     * 
     * @param context Contexto de la activity
     * @param selectedCompany Empresa seleccionada (FLASH o MIS ENVIOS)
     * @param companyLogo ImageView del logo de la empresa
     * @param headerContainer View del contenedor del header
     */
    public static void configureCompanyUI(Context context, String selectedCompany, 
                                        ImageView companyLogo, View headerContainer) {
        if (TestLoginData.COMPANY_FLASH.equals(selectedCompany)) {
            configureForFlash(context, companyLogo, headerContainer);
        } else if (TestLoginData.COMPANY_MISENVIOS.equals(selectedCompany)) {
            configureForMisenvios(context, companyLogo, headerContainer);
        }
    }

    /**
     * Configura la UI para FLASH
     */
    private static void configureForFlash(Context context, ImageView companyLogo, View headerContainer) {
        // Logo FLASH
        companyLogo.setImageResource(R.drawable.flash_logo_blanco);
        
        // Configurar header con fondo azul
        if (headerContainer != null) {
            headerContainer.setBackground(ContextCompat.getDrawable(context, R.drawable.header_background_flash));
        }
    }

    /**
     * Configura la UI para MIS ENVIOS
     */
    private static void configureForMisenvios(Context context, ImageView companyLogo, View headerContainer) {
        // Logo MIS ENVIOS
        companyLogo.setImageResource(R.drawable.misenvios_logo_blanco);
        
        // Configurar header con fondo verde
        if (headerContainer != null) {
            headerContainer.setBackground(ContextCompat.getDrawable(context, R.drawable.header_background_misenvios));
        }
    }

    /**
     * Configura solo el logo de la empresa (sin header)
     * 
     * @param context Contexto de la activity
     * @param selectedCompany Empresa seleccionada
     * @param companyLogo ImageView del logo de la empresa
     */
    public static void configureCompanyLogo(Context context, String selectedCompany, ImageView companyLogo) {
        configureCompanyUI(context, selectedCompany, companyLogo, null);
    }

    /**
     * Configura solo el header de la empresa (sin logo)
     * 
     * @param context Contexto de la activity
     * @param selectedCompany Empresa seleccionada
     * @param headerContainer View del contenedor del header
     */
    public static void configureCompanyHeader(Context context, String selectedCompany, View headerContainer) {
        if (TestLoginData.COMPANY_FLASH.equals(selectedCompany)) {
            headerContainer.setBackground(ContextCompat.getDrawable(context, R.drawable.header_background_flash));
        } else if (TestLoginData.COMPANY_MISENVIOS.equals(selectedCompany)) {
            headerContainer.setBackground(ContextCompat.getDrawable(context, R.drawable.header_background_misenvios));
        }
    }
}
