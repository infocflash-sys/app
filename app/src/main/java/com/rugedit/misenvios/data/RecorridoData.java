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
        piezas.add(new PiezaItem("147698625", "CANTO LUCAS FRANCI", "B250 VIVIENDAS MZA L 400", "EL CHAÑAR", "SAN MIGUEL DE TUCUMAN", ESTADO_1));
        piezas.add(new PiezaItem("20952", "Pieza 2", "Piedras 1284", "bernabe araos 456", "San miguel de tucuman",ESTADO_2));
        piezas.add(new PiezaItem("147698626", "GONZALEZ MARIA", "RIVADAVIA 1234", "CORDOBA", "cordoba",ESTADO_3));
        piezas.add(new PiezaItem("147698627", "LOPEZ JUAN", "MITRE 567", "BUENOS AIRES", "SAN MIGUEL DE TUCUMAN",ESTADO_4));
        piezas.add(new PiezaItem("147698628", "RODRIGUEZ ANA", "SAN MARTIN 890", "MENDOZA", "SAN MIGUEL DE TUCUMAN",ESTADO_5));
    }
    
    private void generarDatosRecorrido854123() {
        piezas.add(new PiezaItem("854123-001", "MARTINEZ CARLOS", "BELGRANO 234", "ROSARIO", "SAN MIGUEL DE TUCUMAN",ESTADO_1));
        piezas.add(new PiezaItem("854123-002", "FERNANDEZ LUCIA", "SARMIENTO 456", "LA PLATA", "SAN MIGUEL DE TUCUMAN",ESTADO_2));
        piezas.add(new PiezaItem("854123-003", "GARCIA PEDRO", "URQUIZA 789", "TUCUMAN", "SAN MIGUEL DE TUCUMAN", ESTADO_3));
        piezas.add(new PiezaItem("854123-004", "TORRES SOFIA", "MORENO 321", "SALTA", "SAN MIGUEL DE TUCUMAN", ESTADO_4));
        piezas.add(new PiezaItem("854123-005", "RAMIREZ DIEGO", "LOPEZ 654", "JUJUY", "SAN MIGUEL DE TUCUMAN", ESTADO_5));
        piezas.add(new PiezaItem("854123-006", "SILVA CAMILA", "PEREZ 987", "SANTIAGO DEL ESTERO", "SAN MIGUEL DE TUCUMAN", ESTADO_1));
    }
    
    private void generarDatosRecorrido853215() {
        piezas.add(new PiezaItem("853215-001", "HERRERA MATEO", "GOMEZ 147", "CHACO", "SAN MIGUEL DE TUCUMAN", ESTADO_2));
        piezas.add(new PiezaItem("853215-002", "RUIZ VALENTINA", "DIAZ 258", "FORMOSA", "SAN MIGUEL DE TUCUMAN", ESTADO_3));
        piezas.add(new PiezaItem("853215-003", "CASTRO AGUSTIN", "ROMERO 369", "MISIONES", "SAN MIGUEL DE TUCUMAN", ESTADO_4));
        piezas.add(new PiezaItem("853215-004", "MORALES FLORENCIA", "TORRES 741", "ENTRE RIOS", "SAN MIGUEL DE TUCUMAN", ESTADO_5));
        piezas.add(new PiezaItem("853215-005", "LOPEZ MIGUEL", "SAN JUAN 123", "SAN JUAN", "SAN MIGUEL DE TUCUMAN", ESTADO_1));
    }
    
    private void generarDatosRecorrido457869() {
        piezas.add(new PiezaItem("457869-001", "GONZALEZ ANA", "LA RIOJA 456", "LA RIOJA", "SAN MIGUEL DE TUCUMAN", ESTADO_3));
        piezas.add(new PiezaItem("457869-002", "RODRIGUEZ PABLO", "NEUQUEN 789", "NEUQUEN", "SAN MIGUEL DE TUCUMAN", ESTADO_4));
        piezas.add(new PiezaItem("457869-003", "MARTINEZ SOFIA", "CHUBUT 321", "CHUBUT", "SAN MIGUEL DE TUCUMAN", ESTADO_5));
        piezas.add(new PiezaItem("457869-004", "FERNANDEZ DIEGO", "SANTA CRUZ 654", "SANTA CRUZ", "SAN MIGUEL DE TUCUMAN", ESTADO_1));
    }
    
    private void generarDatosRecorrido207869() {
        piezas.add(new PiezaItem("207869-001", "GARCIA LUCIA", "TIERRA DEL FUEGO 987", "TIERRA DEL FUEGO", "SAN MIGUEL DE TUCUMAN", ESTADO_2));
        piezas.add(new PiezaItem("207869-002", "TORRES MATEO", "RIO NEGRO 147", "RIO NEGRO", "SAN MIGUEL DE TUCUMAN", ESTADO_3));
        piezas.add(new PiezaItem("207869-003", "RAMIREZ VALENTINA", "CHACO 258", "CHACO", "SAN MIGUEL DE TUCUMAN", ESTADO_4));
    }
    
    private void generarDatosRecorrido123456() {
        piezas.add(new PiezaItem("123456-001", "SILVA AGUSTIN", "FORMOSA 369", "FORMOSA", "SAN MIGUEL DE TUCUMAN", ESTADO_5));
        piezas.add(new PiezaItem("123456-002", "HERRERA FLORENCIA", "MISIONES 741", "MISIONES", "SAN MIGUEL DE TUCUMAN", ESTADO_1));
        piezas.add(new PiezaItem("123456-003", "RUIZ MIGUEL", "ENTRE RIOS 123", "ENTRE RIOS", "SAN MIGUEL DE TUCUMAN", ESTADO_2));
        piezas.add(new PiezaItem("123456-004", "CASTRO ANA", "SANTA FE 456", "SANTA FE", "SAN MIGUEL DE TUCUMAN", ESTADO_3));
        piezas.add(new PiezaItem("123456-005", "MORALES PABLO", "CORDOBA 789", "CORDOBA", "SAN MIGUEL DE TUCUMAN", ESTADO_4));
        piezas.add(new PiezaItem("123456-006", "LOPEZ SOFIA", "BUENOS AIRES 321", "BUENOS AIRES", "SAN MIGUEL DE TUCUMAN", ESTADO_5));
    }
    
    private void generarDatosRecorrido789012() {
        piezas.add(new PiezaItem("789012-001", "GONZALEZ DIEGO", "MENDOZA 654", "MENDOZA", "SAN MIGUEL DE TUCUMAN", ESTADO_1));
        piezas.add(new PiezaItem("789012-002", "RODRIGUEZ LUCIA", "SAN JUAN 987", "SAN JUAN", "SAN MIGUEL DE TUCUMAN", ESTADO_2));
        piezas.add(new PiezaItem("789012-003", "MARTINEZ MATEO", "LA RIOJA 147", "LA RIOJA", "SAN MIGUEL DE TUCUMAN", ESTADO_3));
        piezas.add(new PiezaItem("789012-004", "FERNANDEZ VALENTINA", "CATAMARCA 258", "CATAMARCA", "SAN MIGUEL DE TUCUMAN", ESTADO_4));
    }
    
    private void generarDatosRecorrido345678() {
        piezas.add(new PiezaItem("345678-001", "GARCIA AGUSTIN", "TUCUMAN 369", "TUCUMAN", "SAN MIGUEL DE TUCUMAN", ESTADO_5));
        piezas.add(new PiezaItem("345678-002", "TORRES FLORENCIA", "SALTA 741", "SALTA", "SAN MIGUEL DE TUCUMAN", ESTADO_1));
        piezas.add(new PiezaItem("345678-003", "RAMIREZ MIGUEL", "JUJUY 123", "JUJUY", "SAN MIGUEL DE TUCUMAN", ESTADO_2));
        piezas.add(new PiezaItem("345678-004", "SILVA ANA", "SANTIAGO DEL ESTERO 456", "SANTIAGO DEL ESTERO", "SAN MIGUEL DE TUCUMAN", ESTADO_3));
        piezas.add(new PiezaItem("345678-005", "HERRERA PABLO", "CHACO 789", "CHACO", "SAN MIGUEL DE TUCUMAN", ESTADO_4));
    }
    
    private void generarDatosRecorrido901234() {
        piezas.add(new PiezaItem("901234-001", "RUIZ SOFIA JULIETA MARIA TERESA DE CALCUTA TERCERA DE FERNANDEZ", "FORMOSA 321", "FORMOSA", "SAN MIGUEL DE TUCUMAN", ESTADO_5));
        piezas.add(new PiezaItem("901234-002", "CASTRO DIEGO", "MISIONES 654", "MISIONES", "SAN MIGUEL DE TUCUMAN", ESTADO_1));
        piezas.add(new PiezaItem("901234-003", "MORALES LUCIA", "ENTRE RIOS 987", "ENTRE RIOS", "SAN MIGUEL DE TUCUMAN", ESTADO_2));
        piezas.add(new PiezaItem("901234-004", "LOPEZ MATEO", "SANTA FE 147", "SANTA FE", "SAN MIGUEL DE TUCUMAN", ESTADO_3));
    }
    
    private void generarDatosRecorrido567890() {
        piezas.add(new PiezaItem("567890-001", "GONZALEZ VALENTINA", "CORDOBA 258", "CORDOBA", "SAN MIGUEL DE TUCUMAN", ESTADO_4));
        piezas.add(new PiezaItem("567890-002", "RODRIGUEZ AGUSTIN", "BUENOS AIRES 369", "BUENOS AIRES", "SAN MIGUEL DE TUCUMAN", ESTADO_5));
        piezas.add(new PiezaItem("567890-003", "MARTINEZ FLORENCIA", "MENDOZA 741", "MENDOZA", "SAN MIGUEL DE TUCUMAN", ESTADO_1));
        piezas.add(new PiezaItem("567890-004", "FERNANDEZ MIGUEL", "SAN JUAN 123", "SAN JUAN", "SAN MIGUEL DE TUCUMAN", ESTADO_2));
        piezas.add(new PiezaItem("567890-005", "GARCIA ANA", "LA RIOJA 456", "LA RIOJA", "SAN MIGUEL DE TUCUMAN", ESTADO_3));
        piezas.add(new PiezaItem("567890-006", "TORRES PABLO", "CATAMARCA 789", "CATAMARCA", "SAN MIGUEL DE TUCUMAN", ESTADO_4));
        piezas.add(new PiezaItem("567890-007", "RAMIREZ SOFIA", "TUCUMAN 321", "TUCUMAN", "SAN MIGUEL DE TUCUMAN", ESTADO_5));
    }
    
    private void generarDatosRecorridoDefault() {
        piezas.add(new PiezaItem("DEFAULT-001", "USUARIO DEFAULT", "DIRECCION DEFAULT", "CIUDAD DEFAULT", "SAN MIGUEL DE TUCUMAN", ESTADO_1));
        piezas.add(new PiezaItem("DEFAULT-002", "USUARIO DEFAULT 2", "DIRECCION DEFAULT 2", "CIUDAD DEFAULT 2", "SAN MIGUEL DE TUCUMAN", ESTADO_2));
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
                pieza.getOrigen().toLowerCase().contains(searchQuery) ||
                pieza.getDestino().toLowerCase().contains(searchQuery) ||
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
        private String numeroPieza;
        private String destinatario;
        private String origen;
        private String destino;
        private String localidad;
        private int estado;
        
        public PiezaItem(String numeroPieza, String destinatario, String origen, String destino, String localidad, int estado) {
            this.numeroPieza = numeroPieza;
            this.destinatario = destinatario;
            this.origen = origen;
            this.destino = destino;
            this.localidad = localidad;
            this.estado = estado;
        }
        
        // Constructor alternativo para piezas con solo 4 campos
        public PiezaItem(String numeroPieza, String destinatario, String origen, String destino, int estado) {
            this.numeroPieza = numeroPieza;
            this.destinatario = destinatario;
            this.origen = origen;
            this.destino = destino;
            this.localidad = "";
            this.estado = estado;
        }
        
        public String getNumeroPieza() {
            return numeroPieza;
        }
        
        public String getDestinatario() {
            return destinatario;
        }
        
        public String getOrigen() {
            return origen;
        }
        
        public String getDestino() {
            return destino;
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
