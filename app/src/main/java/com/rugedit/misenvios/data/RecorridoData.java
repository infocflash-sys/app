package com.rugedit.misenvios.data;

import java.util.ArrayList;
import java.util.List;

/**
 * Clase de datos para la activity de recorridos
 * Contiene información de piezas y estados
 */
public class RecorridoData {
    
    public static final int ESTADO_1 = 1; // Color blanco
    public static final int ESTADO_2 = 2; // Color azul
    public static final int ESTADO_3 = 3; // Color naranja
    public static final int ESTADO_4 = 4; // Color gris
    public static final int ESTADO_5 = 5; // Color gris con exclamación
    
    private List<PiezaItem> piezas;
    
    public RecorridoData() {
        this.piezas = new ArrayList<>();
        generarDatosFicticios("default");
    }
    
    public RecorridoData(String recorridoId) {
        this.piezas = new ArrayList<>();
        generarDatosFicticios(recorridoId);
    }
    
    /**
     * Genera datos ficticios para demostración según el recorrido
     */
    private void generarDatosFicticios(String recorridoId) {
        switch (recorridoId) {
            case "451223":
                generarDatosRecorrido451223();
                break;
            case "854123":
                generarDatosRecorrido854123();
                break;
            case "853215":
                generarDatosRecorrido853215();
                break;
            case "457869":
                generarDatosRecorrido457869();
                break;
            case "207869":
                generarDatosRecorrido207869();
                break;
            case "123456":
                generarDatosRecorrido123456();
                break;
            case "789012":
                generarDatosRecorrido789012();
                break;
            case "345678":
                generarDatosRecorrido345678();
                break;
            case "901234":
                generarDatosRecorrido901234();
                break;
            case "567890":
                generarDatosRecorrido567890();
                break;
            default:
                generarDatosRecorridoDefault();
                break;
        }
    }
    
    private void generarDatosRecorrido451223() {
        piezas.add(new PiezaItem(1, "78451-001", "gomez", "mendoza 3445", "tafi viejo", ESTADO_1));
        piezas.add(new PiezaItem(2, "78451-002", "rodriguez", "san martin 1234", "tafi viejo", ESTADO_2));
        piezas.add(new PiezaItem(1, "78451-003", "lopez", "belgrano 567", "tafi viejo", ESTADO_3));
        piezas.add(new PiezaItem(3, "78451-004", "martinez", "mitre 890", "tafi viejo", ESTADO_4));
        piezas.add(new PiezaItem(2, "78451-005", "fernandez", "rivadavia 234", "tafi viejo", ESTADO_5));
    }
    
    private void generarDatosRecorrido854123() {
        piezas.add(new PiezaItem(1, "854123-001", "martinez", "belgrano 234", "san miguel de tucuman", ESTADO_1));
        piezas.add(new PiezaItem(1, "854123-002", "fernandez", "sarmiento 456", "san miguel de tucuman", ESTADO_2));
        piezas.add(new PiezaItem(2, "854123-003", "garcia", "urquiza 789", "san miguel de tucuman", ESTADO_3));
        piezas.add(new PiezaItem(3, "854123-004", "torres", "moreno 321", "san miguel de tucuman", ESTADO_4));
        piezas.add(new PiezaItem(2, "854123-005", "ramirez", "lopez 654", "san miguel de tucuman", ESTADO_5));
        piezas.add(new PiezaItem(1, "854123-006", "silva", "perez 987", "san miguel de tucuman", ESTADO_1));
    }
    
    private void generarDatosRecorrido853215() {
        piezas.add(new PiezaItem(1, "853215-001", "herrera", "gomez 147", "san miguel de tucuman", ESTADO_2));
        piezas.add(new PiezaItem(2, "853215-002", "ruiz", "diaz 258", "san miguel de tucuman", ESTADO_3));
        piezas.add(new PiezaItem(1, "853215-003", "castro", "romero 369", "san miguel de tucuman", ESTADO_4));
        piezas.add(new PiezaItem(3, "853215-004", "morales", "torres 741", "san miguel de tucuman", ESTADO_5));
        piezas.add(new PiezaItem(2, "853215-005", "lopez", "san juan 123", "san miguel de tucuman", ESTADO_1));
    }
    
    private void generarDatosRecorrido457869() {
        piezas.add(new PiezaItem(1, "457869-001", "gonzalez", "la rioja 456", "san miguel de tucuman", ESTADO_3));
        piezas.add(new PiezaItem(2, "457869-002", "rodriguez", "neuquen 789", "san miguel de tucuman", ESTADO_4));
        piezas.add(new PiezaItem(1, "457869-003", "martinez", "chubut 321", "san miguel de tucuman", ESTADO_5));
        piezas.add(new PiezaItem(3, "457869-004", "fernandez", "santa cruz 654", "san miguel de tucuman", ESTADO_1));
    }
    
    private void generarDatosRecorrido207869() {
        piezas.add(new PiezaItem(1, "207869-001", "garcia", "tierra del fuego 987", "san miguel de tucuman", ESTADO_2));
        piezas.add(new PiezaItem(2, "207869-002", "torres", "rio negro 147", "san miguel de tucuman", ESTADO_3));
        piezas.add(new PiezaItem(1, "207869-003", "ramirez", "chaco 258", "san miguel de tucuman", ESTADO_4));
    }
    
    private void generarDatosRecorrido123456() {
        piezas.add(new PiezaItem(1, "123456-001", "silva", "formosa 369", "san miguel de tucuman", ESTADO_5));
        piezas.add(new PiezaItem(2, "123456-002", "herrera", "misiones 741", "san miguel de tucuman", ESTADO_1));
        piezas.add(new PiezaItem(1, "123456-003", "ruiz", "entre rios 123", "san miguel de tucuman", ESTADO_2));
        piezas.add(new PiezaItem(3, "123456-004", "castro", "santa fe 456", "san miguel de tucuman", ESTADO_3));
        piezas.add(new PiezaItem(2, "123456-005", "morales", "cordoba 789", "san miguel de tucuman", ESTADO_4));
        piezas.add(new PiezaItem(1, "123456-006", "lopez", "buenos aires 321", "san miguel de tucuman", ESTADO_5));
    }
    
    private void generarDatosRecorrido789012() {
        piezas.add(new PiezaItem(1, "789012-001", "gonzalez", "mendoza 654", "san miguel de tucuman", ESTADO_1));
        piezas.add(new PiezaItem(2, "789012-002", "rodriguez", "san juan 987", "san miguel de tucuman", ESTADO_2));
        piezas.add(new PiezaItem(1, "789012-003", "martinez", "la rioja 147", "san miguel de tucuman", ESTADO_3));
        piezas.add(new PiezaItem(3, "789012-004", "fernandez", "catamarca 258", "san miguel de tucuman", ESTADO_4));
    }
    
    private void generarDatosRecorrido345678() {
        piezas.add(new PiezaItem(1, "345678-001", "garcia", "tucuman 369", "san miguel de tucuman", ESTADO_5));
        piezas.add(new PiezaItem(2, "345678-002", "torres", "salta 741", "san miguel de tucuman", ESTADO_1));
        piezas.add(new PiezaItem(1, "345678-003", "ramirez", "jujuy 123", "san miguel de tucuman", ESTADO_2));
        piezas.add(new PiezaItem(3, "345678-004", "silva", "santiago del estero 456", "san miguel de tucuman", ESTADO_3));
        piezas.add(new PiezaItem(2, "345678-005", "herrera", "chaco 789", "san miguel de tucuman", ESTADO_4));
    }
    
    private void generarDatosRecorrido901234() {
        piezas.add(new PiezaItem(1, "901234-001", "ruiz", "formosa 321", "san miguel de tucuman", ESTADO_5));
        piezas.add(new PiezaItem(2, "901234-002", "castro", "misiones 654", "san miguel de tucuman", ESTADO_1));
        piezas.add(new PiezaItem(1, "901234-003", "morales", "entre rios 987", "san miguel de tucuman", ESTADO_2));
        piezas.add(new PiezaItem(3, "901234-004", "lopez", "santa fe 147", "san miguel de tucuman", ESTADO_3));
    }
    
    private void generarDatosRecorrido567890() {
        piezas.add(new PiezaItem(1, "567890-001", "gonzalez", "cordoba 258", "san miguel de tucuman", ESTADO_4));
        piezas.add(new PiezaItem(2, "567890-002", "rodriguez", "buenos aires 369", "san miguel de tucuman", ESTADO_5));
        piezas.add(new PiezaItem(1, "567890-003", "martinez", "mendoza 741", "san miguel de tucuman", ESTADO_1));
        piezas.add(new PiezaItem(3, "567890-004", "fernandez", "san juan 123", "san miguel de tucuman", ESTADO_2));
        piezas.add(new PiezaItem(2, "567890-005", "garcia", "la rioja 456", "san miguel de tucuman", ESTADO_3));
        piezas.add(new PiezaItem(1, "567890-006", "torres", "catamarca 789", "san miguel de tucuman", ESTADO_4));
        piezas.add(new PiezaItem(2, "567890-007", "ramirez", "tucuman 321", "san miguel de tucuman", ESTADO_5));
    }
    
    private void generarDatosRecorridoDefault() {
        piezas.add(new PiezaItem(1, "DEFAULT-001", "usuario default", "direccion default", "san miguel de tucuman", ESTADO_1));
        piezas.add(new PiezaItem(2, "DEFAULT-002", "usuario default 2", "direccion default 2", "san miguel de tucuman", ESTADO_2));
    }
    
    public List<PiezaItem> getPiezas() {
        return piezas;
    }
    
    public List<PiezaItem> buscarPiezas(String query) {
        if (query == null || query.trim().isEmpty()) {
            return piezas;
        }
        
        String searchQuery = query.toLowerCase().trim();
        List<PiezaItem> resultados = new ArrayList<>();
        
        for (PiezaItem pieza : piezas) {
            if (pieza.getNumeroPieza().toLowerCase().contains(searchQuery) ||
                pieza.getDestinatario().toLowerCase().contains(searchQuery) ||
                pieza.getDomicilio().toLowerCase().contains(searchQuery) ||
                pieza.getLocalidad().toLowerCase().contains(searchQuery)) {
                resultados.add(pieza);
            }
        }
        
        return resultados;
    }
    
    /**
     * Clase interna para representar un item de pieza
     */
    public static class PiezaItem {
        private int numeroSecuencial;
        private String numeroPieza;
        private String destinatario;
        private String domicilio;
        private String localidad;
        private int estado;
        
        public PiezaItem(int numeroSecuencial, String numeroPieza, String destinatario, String domicilio, String localidad, int estado) {
            this.numeroSecuencial = numeroSecuencial;
            this.numeroPieza = numeroPieza;
            this.destinatario = destinatario;
            this.domicilio = domicilio;
            this.localidad = localidad;
            this.estado = estado;
        }
        
        public int getNumeroSecuencial() {
            return numeroSecuencial;
        }
        
        public String getNumeroPieza() {
            return numeroPieza;
        }
        
        public String getDestinatario() {
            return destinatario;
        }
        
        public String getDomicilio() {
            return domicilio;
        }
        
        public String getLocalidad() {
            return localidad;
        }
        
        public int getEstado() {
            return estado;
        }
        
        public boolean isEstado1() {
            return estado == ESTADO_1;
        }
        
        public boolean isEstado2() {
            return estado == ESTADO_2;
        }
        
        public boolean isEstado3() {
            return estado == ESTADO_3;
        }
        
        public boolean isEstado4() {
            return estado == ESTADO_4;
        }
        
        public boolean isEstado5() {
            return estado == ESTADO_5;
        }
    }
}
