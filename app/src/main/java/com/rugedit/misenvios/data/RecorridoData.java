package com.rugedit.misenvios.data;

import android.util.Log;

import java.util.ArrayList;
import java.util.List;

/**
 * Clase de datos para la activity de recorridos
 * Contiene información de piezas y estados
 */
public class RecorridoData {
    String TAG = "RecorridoData";
    public static final int ESTADO_1 = 1; // Color blanco
    public static final int ESTADO_2 = 2; // Color azul
    public static final int ESTADO_3 = 3; // Color naranja
    public static final int ESTADO_4 = 4; // Color gris
    public static final int ESTADO_5 = 5; // Color gris con exclamación
    public static final int ESTADO_6 = 6; // Color gris con exclamación
    
    private List<PiezaItem> piezas;
    
    public RecorridoData() {
        this.piezas = new ArrayList<>();
    }
    
    public RecorridoData(String recorridoId) {
        this.piezas = new ArrayList<>();
    }
    public static List<PiezaItem> piezasList = new ArrayList<>();


    public List<PiezaItem> getPiezas() {
        return piezas;
    }


    public List<PiezaItem> buscarPiezas(String query) {
        //Log.e(TAG, "query: "+ query);
        //Log.e(TAG, "piezasList: "+ piezasList.toString());
        if (query == null || query.trim().isEmpty()) {
            return piezasList;
        }
        
        String searchQuery = query.toLowerCase().trim();
        List<PiezaItem> resultados = new ArrayList<>();
        
        for (PiezaItem pieza : piezasList) {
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
        private int estado_entrega;
        private String estado_entrega_nombre;

        @Override
        public String toString() {
            return "PiezaItem{" +
                    "numeroPieza='" + numeroPieza + '\'' +
                    ", destinatario='" + destinatario + '\'' +
                    ", domicilio='" + domicilio + '\'' +
                    ", estado=" + estado +
                    '}';
        }
        public PiezaItem(int numeroSecuencial, String numeroPieza, String destinatario, String domicilio, String localidad, int estado,int estado_entrega, String estado_entrega_nombre) {
            this.numeroSecuencial = numeroSecuencial;
            this.numeroPieza = numeroPieza;
            this.destinatario = destinatario;
            this.domicilio = domicilio;
            this.localidad = localidad;
            this.estado = estado;
            this.estado_entrega = estado_entrega;
            this.estado_entrega_nombre = estado_entrega_nombre;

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

        public int getEstadoEntrega() {
            return estado_entrega;
        }
        public String getEstadoEntregaNombre() {return estado_entrega_nombre;}
        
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
        public boolean isEstado6() {
            return estado == ESTADO_6;
        }
    }
}
