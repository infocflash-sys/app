package com.rugedit.misenvios.sql.tablas;

public class recorridos {
    //private static final String DATABASE_NAME = "Spp";
    public static final String TABLE_NAME = "recorridos";
    public static final String id="id";


    public static final String empresa_id= "empresa_id";
    public static final String ruta_id="ruta_id";
    public static final String aceptada= "aceptada";
    public static final String ejecuta_hoy= "ejecuta_hoy";
    public static final String piezas_totales= "piezas_totales";
    public static final String piezas_pendientes= "piezas_pendientes";
    public static final String vencimiento= "vencimiento";
    public static final String fecha_local= "fecha_local";



    public static final String CREATE_TABLE ="CREATE TABLE "+TABLE_NAME +" ( "+
            id+" INTEGER PRIMARY KEY AUTOINCREMENT, " +
            empresa_id+" INTEGER NOT NULL, " +
            ruta_id+" INTEGER," +
            aceptada+" INTEGER," +
            ejecuta_hoy+" INTEGER, " +
            piezas_totales+" REAL, " +
            piezas_pendientes+" REAL, " +
            vencimiento+" TEXT, " +
            fecha_local+" TEXT " +
            ""+
            ");";
    public static final String DROP_TABLE ="DROP TABLE IF EXISTS "+TABLE_NAME;
}
