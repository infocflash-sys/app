package com.rugedit.misenvios.sql.tablas;

public class empresas {
    private static final String DATABASE_NAME = "Spp";
    public static final String TABLE_NAME = "empresas";
    private static final String id="id";
    public static final String empresa_id="empresa_id";
    public static final String nombre= "nombre";
    public static final String fecha_local= "fecha_local";
    public static final String CREATE_TABLE ="CREATE TABLE "+TABLE_NAME +" ( "+
            id+" INTEGER PRIMARY KEY AUTOINCREMENT, " +
            empresa_id+" REAL," +
            nombre+" TEXT NOT NULL, " +
            fecha_local+" TEXT NOT NULL " +
            ""+
            ");";
    public static final String DROP_TABLE ="DROP TABLE IF EXISTS "+TABLE_NAME;
}
