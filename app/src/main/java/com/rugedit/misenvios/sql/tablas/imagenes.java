package com.rugedit.misenvios.sql.tablas;

public class imagenes {
    public static final String id="id";
    public static final String TABLE_NAME = "imagenes";
    public static final String file = "file";
    public static final String empresa_id= "empresa_id";
    public static final String fecha_local= "fecha_local";

    public static final String CREATE_TABLE ="CREATE TABLE "+TABLE_NAME +" ( "+
            id+" INTEGER PRIMARY KEY AUTOINCREMENT, " +
            file+" TEXT, " +
            empresa_id+" INTEGER NOT NULL, " +
            fecha_local+" TEXT NOT NULL " +
            ""+
            ");";
    public static final String DROP_TABLE ="DROP TABLE IF EXISTS "+TABLE_NAME;
}
