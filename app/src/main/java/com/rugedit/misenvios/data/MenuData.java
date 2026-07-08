package com.rugedit.misenvios.data;

import java.util.ArrayList;
import java.util.List;

/**
 * Clase de datos para el menú principal
 * Contiene información de recorridos y estados
 */
public class MenuData {
    
    public static final String ESTADO_ACEPTADO = "aceptado";
    public static final String ESTADO_PENDIENTE = "pendiente";
    
    private List<RecorridoItem> recorridos;
    
    public MenuData() {
        this.recorridos = new ArrayList<>();
        generarDatosFicticios();
    }
    
    /**
     * Genera datos ficticios para demostración
     */
    private void generarDatosFicticios() {
        recorridos.add(new RecorridoItem("451223", 15, 15, "15hs 45m", ESTADO_PENDIENTE));
        recorridos.add(new RecorridoItem("854123", 40, 40, "12hs 20m", ESTADO_PENDIENTE));
        recorridos.add(new RecorridoItem("853215", 43, 43, "40hs 52m", ESTADO_ACEPTADO));
        recorridos.add(new RecorridoItem("457869", 15, 15, "15hs 45m", ESTADO_PENDIENTE));
        recorridos.add(new RecorridoItem("207869", 8, 8, "40hs 20m", ESTADO_ACEPTADO));
        recorridos.add(new RecorridoItem("123456", 25, 25, "8hs 30m", ESTADO_PENDIENTE));
        recorridos.add(new RecorridoItem("789012", 12, 12, "22hs 15m", ESTADO_ACEPTADO));
        recorridos.add(new RecorridoItem("345678", 30, 30, "5hs 10m", ESTADO_PENDIENTE));
        recorridos.add(new RecorridoItem("901234", 18, 18, "18hs 25m", ESTADO_ACEPTADO));
        recorridos.add(new RecorridoItem("567890", 22, 22, "11hs 40m", ESTADO_PENDIENTE));
        recorridos.add(new RecorridoItem("451223", 15, 15, "15hs 45m", ESTADO_PENDIENTE));
        recorridos.add(new RecorridoItem("854123", 40, 40, "12hs 20m", ESTADO_PENDIENTE));
        recorridos.add(new RecorridoItem("853215", 43, 43, "40hs 52m", ESTADO_ACEPTADO));
        recorridos.add(new RecorridoItem("457869", 15, 15, "15hs 45m", ESTADO_PENDIENTE));
        recorridos.add(new RecorridoItem("207869", 8, 8, "40hs 20m", ESTADO_ACEPTADO));
        recorridos.add(new RecorridoItem("123456", 25, 25, "8hs 30m", ESTADO_PENDIENTE));
        recorridos.add(new RecorridoItem("789012", 12, 12, "22hs 15m", ESTADO_ACEPTADO));
        recorridos.add(new RecorridoItem("345678", 30, 30, "5hs 10m", ESTADO_PENDIENTE));
        recorridos.add(new RecorridoItem("901234", 18, 18, "18hs 25m", ESTADO_ACEPTADO));
        recorridos.add(new RecorridoItem("567890", 22, 22, "11hs 40m", ESTADO_PENDIENTE));
    }
    
    public List<RecorridoItem> getRecorridos() {
        return recorridos;
    }
    
    /**
     * Clase interna para representar un item de recorrido
     */
    public static class RecorridoItem {
        private String codigo;
        private int pendientes;
        private int totales;
        private String vencimiento;
        private String estado;
        
        public RecorridoItem(String codigo, int totales, int pendientes, String vencimiento, String estado) {
            this.codigo = codigo;
            this.pendientes = pendientes;
            this.totales = totales;
            this.vencimiento = vencimiento;
            this.estado = estado;

        }
        
        public String getCodigo() {
            return codigo;
        }

        public int getPendientes() {
            return pendientes;
        }
        public int getTotales() {
            return totales;
        }
        
        public String getVencimiento() {
            return vencimiento;
        }
        
        public String getEstado() {
            return estado;
        }
        
        public boolean isAceptado() {
            return ESTADO_ACEPTADO.equals(estado);
        }
        
        public boolean isPendiente() {
            return ESTADO_PENDIENTE.equals(estado);
        }
    }
}
