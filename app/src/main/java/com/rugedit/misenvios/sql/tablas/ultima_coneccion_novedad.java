package com.rugedit.misenvios.sql.tablas;

public class ultima_coneccion_novedad {
    public static final String TABLE_NAME = "ultima_coneccion_novedad";
    public static final String id="id";
    public static final String fecha_local= "fecha_local";
    public static final String CREATE_TABLE ="CREATE TABLE "+TABLE_NAME +" ( "+
            id+" INTEGER PRIMARY KEY AUTOINCREMENT, " +
            fecha_local+" TEXT NOT NULL " +
            ""+
            ");";
    public static final String DROP_TABLE ="DROP TABLE IF EXISTS "+TABLE_NAME;
}
