package com.rugedit.misenvios.data;

/**
 * Clase que maneja datos de prueba para el login
 * Solo para uso de pruebas - NO usar en producción
 */
public class TestLoginData {
    
    // Usuarios de prueba válidos
    public static final String[] VALID_USERNAMES = {
        "admin",
        "usuario1",
        "test",
        "demo"
    };
    
    public static final String[] VALID_PASSWORDS = {
        "admin123",
        "password1",
        "test123",
        "demo123"
    };
    
    // Empresas disponibles
    public static final String COMPANY_FLASH = "FLASH";
    public static final String COMPANY_MISENVIOS = "MISENVIOS";
    
    /**
     * Verifica si las credenciales son válidas
     * @param username Nombre de usuario
     * @param password Contraseña
     * @return true si las credenciales son válidas
     */
    public static boolean isValidCredentials(String username, String password) {
        if (username == null || password == null || 
            username.trim().isEmpty() || password.trim().isEmpty()) {
            return false;
        }
        
        String trimmedUsername = username.trim();
        String trimmedPassword = password.trim();
        
        for (int i = 0; i < VALID_USERNAMES.length; i++) {
            if (VALID_USERNAMES[i].equals(trimmedUsername) && 
                VALID_PASSWORDS[i].equals(trimmedPassword)) {
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * Verifica si la empresa seleccionada es válida
     * @param company Empresa seleccionada
     * @return true si la empresa es válida
     */
    public static boolean isValidCompany(String company) {
        return COMPANY_FLASH.equals(company) || COMPANY_MISENVIOS.equals(company);
    }
    
    /**
     * Verifica si el login es válido completo
     * @param username Nombre de usuario
     * @param password Contraseña
     * @param company Empresa seleccionada
     * @return true si el login es válido
     */
    public static boolean isValidLogin(String username, String password, String company) {
        // Primero verificar que las credenciales sean válidas
        if (!isValidCredentials(username, password)) {
            return false;
        }
        
        // Luego verificar que la empresa sea válida
        if (!isValidCompany(company)) {
            return false;
        }
        
        // Para usuarios específicos, verificar que estén asociados a la empresa correcta
        String trimmedUsername = username.trim();
        
        // Usuario 'admin' solo puede acceder a FLASH
        if ("admin".equals(trimmedUsername)) {
            return COMPANY_FLASH.equals(company);
        }
        
        // Usuario 'usuario1' solo puede acceder a MIS ENVIOS
        if ("usuario1".equals(trimmedUsername)) {
            return COMPANY_MISENVIOS.equals(company);
        }
        
        // Usuarios 'test' y 'demo' pueden acceder a cualquier empresa
        if ("test".equals(trimmedUsername) || "demo".equals(trimmedUsername)) {
            return true;
        }
        
        return false;
    }
    
    /**
     * Obtiene un mensaje de error genérico y seguro
     * @param username Nombre de usuario
     * @param password Contraseña
     * @param company Empresa seleccionada
     * @return Mensaje de error o null si no hay error
     */
    public static String getErrorMessage(String username, String password, String company) {
        // Validaciones básicas
        if (username == null || username.trim().isEmpty() ||
            password == null || password.trim().isEmpty() ||
            company == null || company.trim().isEmpty()) {
            return "Nombre de usuario, contraseña o empresa incorrectos";
        }
        
        // Si las credenciales o empresa no son válidas, mostrar mensaje genérico
        if (!isValidLogin(username, password, company)) {
            return "Nombre de usuario, contraseña o empresa incorrectos";
        }
        
        return null; // No hay error
    }
}
