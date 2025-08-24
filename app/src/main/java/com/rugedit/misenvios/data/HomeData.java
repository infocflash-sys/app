package com.rugedit.misenvios.data;

/**
 * Clase que contiene los datos necesarios para la HomeActivity
 */
public class HomeData {
    private String username;
    private String selectedCompany;
    private int novedadesPendientes;
    private int imagenesPendientes;
    private int recorridosSinAceptar;
    private int recorridosSinCerrar;

    public HomeData(String username, String selectedCompany) {
        this.username = username;
        this.selectedCompany = selectedCompany;
        // Valores de prueba para demostración
        this.novedadesPendientes = 10;
        this.imagenesPendientes = 10;
        this.recorridosSinAceptar = 2;
        this.recorridosSinCerrar = 1;
    }

    // Getters
    public String getUsername() { return username; }
    public String getSelectedCompany() { return selectedCompany; }
    public int getNovedadesPendientes() { return novedadesPendientes; }
    public int getImagenesPendientes() { return imagenesPendientes; }
    public int getRecorridosSinAceptar() { return recorridosSinAceptar; }
    public int getRecorridosSinCerrar() { return recorridosSinCerrar; }

    // Método para verificar si es empresa FLASH
    public boolean isFlashCompany() {
        return TestLoginData.COMPANY_FLASH.equals(selectedCompany);
    }

    // Método para verificar si es empresa MIS ENVIOS
    public boolean isMisenviosCompany() {
        return TestLoginData.COMPANY_MISENVIOS.equals(selectedCompany);
    }
}
